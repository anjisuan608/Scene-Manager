package org.anjisuan608.scene

import org.anjisuan608.scene.data.AppPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppPreferencesTest {
    @Test
    fun packageNameValidation_acceptsValidNames() {
        assertTrue(AppPreferences.isValidPackageName("com.omarea.vtools"))
        assertTrue(AppPreferences.isValidPackageName("org.anjisuan608.scene_test"))
    }

    @Test
    fun packageNameValidation_rejectsInvalidOrInjectionNames() {
        assertFalse(AppPreferences.isValidPackageName(""))
        assertFalse(AppPreferences.isValidPackageName("singleword"))
        assertFalse(AppPreferences.isValidPackageName("com.omarea.vtools; rm -rf /"))
        assertFalse(AppPreferences.isValidPackageName("com.omarea/vtools"))
        assertFalse(AppPreferences.isValidPackageName("123.invalid.pkg"))
    }

    @Test
    fun buildUpScriptPath_formatsExpectedPath() {
        assertEquals(
            "/storage/emulated/0/Android/data/com.omarea.vtools/up.sh",
            AppPreferences.buildUpScriptPath("com.omarea.vtools")
        )
    }
}
