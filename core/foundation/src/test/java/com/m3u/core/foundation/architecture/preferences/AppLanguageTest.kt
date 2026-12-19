package com.m3u.core.foundation.architecture.preferences

import kotlin.test.Test
import kotlin.test.assertEquals

class AppLanguageTest {
    @Test
    fun `stored language values resolve to supported app languages`() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStorage(null))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStorage(""))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromStorage("en"))
        assertEquals(AppLanguage.TURKISH, AppLanguage.fromStorage("tr-TR"))
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromStorage("de"))
    }

    @Test
    fun `app language storage values round-trip`() {
        AppLanguage.entries.forEach { language ->
            assertEquals(language, AppLanguage.fromStorage(language.storageValue))
        }
        assertEquals("", AppLanguage.SYSTEM.storageValue)
        assertEquals("en", AppLanguage.ENGLISH.storageValue)
        assertEquals("tr-TR", AppLanguage.TURKISH.storageValue)
    }
}
