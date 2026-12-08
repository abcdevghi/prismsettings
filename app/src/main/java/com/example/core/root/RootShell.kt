package com.example.core.root

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

data class ShellResult(
    val command: String,
    val exitCode: Int,
    val stdout: String,
    val stderr: String,
    val durationMs: Long,
    val usedRoot: Boolean
) {
    val isSuccess: Boolean get() = exitCode == 0
}

data class ShellLogEntry(
    val id: Long,
    val timestampMs: Long,
    val command: String,
    val exitCode: Int,
    val outputPreview: String,
    val usedRoot: Boolean,
    val durationMs: Long
)

/**
 * Dual-mode command runner supporting privileged `su` execution (ReSukiSU/SukiSU/KernelSU/Magisk/APatch)
 * with clean fallback to unprivileged `sh` for public reads and zero-crash behavior in unrooted environments.
 */
object RootShell {
    private val mutex = Mutex()
    private var logCounter = 0L

    private val _isRooted = MutableStateFlow(false)
    val isRooted: StateFlow<Boolean> = _isRooted.asStateFlow()

    private val _logs = MutableStateFlow<List<ShellLogEntry>>(emptyList())
    val logs: StateFlow<List<ShellLogEntry>> = _logs.asStateFlow()

    suspend fun probeRoot(): Boolean = withContext(Dispatchers.IO) {
        val result = runProcess(listOf("su", "-c", "id"), timeoutSec = 4L)
        val granted = result.exitCode == 0 && result.stdout.contains("uid=0")
        _isRooted.value = granted
        appendLog("su -c id", result.exitCode, result.stdout.ifBlank { result.stderr }, true, result.durationMs)
        granted
    }

    suspend fun execRoot(command: String, recordLog: Boolean = true): ShellResult = withContext(Dispatchers.IO) {
        mutex.withLock {
            val useSu = _isRooted.value
            val cmdList = if (useSu) listOf("su", "-c", command) else listOf("sh", "-c", command)
            val res = runProcess(cmdList, timeoutSec = 8L)
            val result = ShellResult(
                command = command,
                exitCode = res.exitCode,
                stdout = res.stdout.trim(),
                stderr = res.stderr.trim(),
                durationMs = res.durationMs,
                usedRoot = useSu
            )
            if (recordLog) {
                val preview = (result.stdout.ifBlank { result.stderr }).ifBlank { "(exit ${result.exitCode})" }
                appendLog(command, result.exitCode, preview.take(240), useSu, result.durationMs)
            }
            result
        }
    }

    suspend fun execReadOnly(command: String): ShellResult = withContext(Dispatchers.IO) {
        val useSu = _isRooted.value
        val cmdList = if (useSu) listOf("su", "-c", command) else listOf("sh", "-c", command)
        val res = runProcess(cmdList, timeoutSec = 5L)
        ShellResult(
            command = command,
            exitCode = res.exitCode,
            stdout = res.stdout.trim(),
            stderr = res.stderr.trim(),
            durationMs = res.durationMs,
            usedRoot = useSu
        )
    }

    suspend fun readSysfs(path: String): String? {
        val res = execReadOnly("cat $path 2>/dev/null")
        return if (res.isSuccess && res.stdout.isNotBlank()) res.stdout else null
    }

    suspend fun writeSysfs(path: String, value: String): ShellResult {
        val safeVal = value.replace("'", "")
        return execRoot("printf '%s' '$safeVal' > $path")
    }

    suspend fun getSetting(namespace: String, key: String): String? {
        val res = execReadOnly("settings get $namespace $key")
        val out = res.stdout.trim()
        return if (res.isSuccess && out.isNotEmpty() && out != "null") out else null
    }

    suspend fun putSetting(namespace: String, key: String, value: String): ShellResult {
        val safeVal = value.replace("'", "")
        return execRoot("settings put $namespace $key '$safeVal'")
    }

    suspend fun getProp(key: String): String {
        val res = execReadOnly("getprop $key")
        return if (res.isSuccess) res.stdout else ""
    }

    suspend fun setOrResetProp(key: String, value: String): ShellResult {
        val safeKey = key.replace("'", "")
        val safeVal = value.replace("'", "")
        val hasResetprop = execReadOnly("which resetprop || test -x /data/adb/ksu/bin/resetprop || test -x /data/adb/magisk/resetprop").isSuccess
        return if (hasResetprop) {
            execRoot("(resetprop '$safeKey' '$safeVal' || /data/adb/ksu/bin/resetprop '$safeKey' '$safeVal' || /data/adb/magisk/resetprop '$safeKey' '$safeVal')")
        } else {
            execRoot("setprop '$safeKey' '$safeVal'")
        }
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    private fun appendLog(cmd: String, code: Int, preview: String, usedRoot: Boolean, durationMs: Long) {
        val entry = ShellLogEntry(
            id = ++logCounter,
            timestampMs = System.currentTimeMillis(),
            command = cmd,
            exitCode = code,
            outputPreview = preview,
            usedRoot = usedRoot,
            durationMs = durationMs
        )
        _logs.value = (listOf(entry) + _logs.value).take(80)
    }

    private data class RawProcessResult(
        val exitCode: Int,
        val stdout: String,
        val stderr: String,
        val durationMs: Long
    )

    private fun runProcess(command: List<String>, timeoutSec: Long): RawProcessResult {
        val start = System.currentTimeMillis()
        return try {
            val process = ProcessBuilder(command).start()
            val stdout = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            val stderr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
            val finished = process.waitFor(timeoutSec, TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                RawProcessResult(-1, stdout, "Command timed out after ${timeoutSec}s", System.currentTimeMillis() - start)
            } else {
                RawProcessResult(process.exitValue(), stdout, stderr, System.currentTimeMillis() - start)
            }
        } catch (t: Throwable) {
            RawProcessResult(-1, "", t.message ?: "Execution error", System.currentTimeMillis() - start)
        }
    }
}
