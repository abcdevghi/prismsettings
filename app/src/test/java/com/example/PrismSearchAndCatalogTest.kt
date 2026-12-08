package com.example

import com.example.core.settings.OneUiSettingsCatalog
import com.example.core.settings.SearchResultItem
import com.example.core.settings.SettingsSearchEngine
import com.example.core.system.AppEntry
import com.example.core.system.SystemPropertyItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrismSearchAndCatalogTest {

    @Test
    fun `catalog contains all 16 One UI categories with unique ids`() {
        val cats = OneUiSettingsCatalog.categories
        assertEquals(16, cats.size)
        assertEquals(cats.size, cats.map { it.id }.toSet().size)
        val controls = OneUiSettingsCatalog.allControls
        assertEquals(controls.size, controls.map { it.id }.toSet().size)
    }

    @Test
    fun `search ranks 120hz and ram plus and resukisu accurately`() {
        val props = listOf(SystemPropertyItem("ro.csc.sales_code", "XAA", true))
        val apps = listOf(AppEntry("com.samsung.android.bixby.agent", "Bixby Voice", "3.0", true, true, true, 1000))

        val hzResults = SettingsSearchEngine.search("120hz", props, apps)
        assertTrue(hzResults.any { it is SearchResultItem.ControlMatch && it.control.id == "disp_refresh_mode" })

        val ramPlusResults = SettingsSearchEngine.search("ram plus", props, apps)
        assertTrue(ramPlusResults.any { it is SearchResultItem.ControlMatch && it.control.id == "bat_ram_plus" })

        val rootResults = SettingsSearchEngine.search("resukisu", props, apps)
        assertTrue(rootResults.any { it is SearchResultItem.PowerFeatureMatch && it.id == "resukisu_hook" })

        val propResults = SettingsSearchEngine.search("sales_code", props, apps)
        assertTrue(propResults.any { it is SearchResultItem.PropMatch && it.prop.key == "ro.csc.sales_code" })

        val appResults = SettingsSearchEngine.search("bixby", props, apps)
        assertTrue(appResults.any { it is SearchResultItem.AppMatch && it.app.packageName == "com.samsung.android.bixby.agent" })
    }

    @Test
    fun `categories are ordered by real-world significance rather than Samsung bloat order`() {
        val ids = OneUiSettingsCatalog.categories.map { it.id }
        assertEquals(listOf("connections", "display", "sounds", "battery_care"), ids.take(4))
        assertTrue(ids.indexOf("galaxy_ai") > ids.indexOf("security_privacy"))
        assertTrue(ids.indexOf("modes_routines") > ids.indexOf("apps_overview"))
    }
}
