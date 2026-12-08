package com.example.xposed

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.SharedPreferences
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle

/**
 * Lightweight exported ContentProvider allowing hooked system processes
 * (com.android.settings, com.android.systemui, android) to read live Prism Settings
 * LSPosed redirection toggles with sub-millisecond latency.
 */
class HookConfigProvider : ContentProvider() {

    private val prefs: SharedPreferences?
        get() = context?.getSharedPreferences(HookStatusBridge.PREFS_NAME, Context.MODE_PRIVATE)

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val sp = prefs
        val cols = arrayOf(
            HookStatusBridge.KEY_INTERCEPT_ACTION_SETTINGS,
            HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR,
            HookStatusBridge.KEY_REDIRECT_SEC_SETTINGS,
            HookStatusBridge.KEY_FORWARD_SUB_SETTINGS
        )
        val cursor = MatrixCursor(cols)
        val intercept = if (sp?.getBoolean(HookStatusBridge.KEY_INTERCEPT_ACTION_SETTINGS, true) != false) 1 else 0
        val hijackQs = if (sp?.getBoolean(HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR, true) != false) 1 else 0
        val redirectSec = if (sp?.getBoolean(HookStatusBridge.KEY_REDIRECT_SEC_SETTINGS, true) != false) 1 else 0
        val forwardSub = if (sp?.getBoolean(HookStatusBridge.KEY_FORWARD_SUB_SETTINGS, true) != false) 1 else 0
        cursor.addRow(arrayOf(intercept, hijackQs, redirectSec, forwardSub))
        return cursor
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val sp = prefs
        return Bundle().apply {
            putBoolean(
                HookStatusBridge.KEY_INTERCEPT_ACTION_SETTINGS,
                sp?.getBoolean(HookStatusBridge.KEY_INTERCEPT_ACTION_SETTINGS, true) != false
            )
            putBoolean(
                HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR,
                sp?.getBoolean(HookStatusBridge.KEY_HIJACK_SYSTEMUI_GEAR, true) != false
            )
            putBoolean(
                HookStatusBridge.KEY_REDIRECT_SEC_SETTINGS,
                sp?.getBoolean(HookStatusBridge.KEY_REDIRECT_SEC_SETTINGS, true) != false
            )
            putBoolean(
                HookStatusBridge.KEY_FORWARD_SUB_SETTINGS,
                sp?.getBoolean(HookStatusBridge.KEY_FORWARD_SUB_SETTINGS, true) != false
            )
        }
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.item/vnd.${HookStatusBridge.CONFIG_AUTHORITY}"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    companion object {
        fun setFlag(context: Context, key: String, value: Boolean) {
            context.getSharedPreferences(HookStatusBridge.PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(key, value)
                .apply()
        }

        fun getFlag(context: Context, key: String, default: Boolean = true): Boolean {
            return context.getSharedPreferences(HookStatusBridge.PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(key, default)
        }
    }
}
