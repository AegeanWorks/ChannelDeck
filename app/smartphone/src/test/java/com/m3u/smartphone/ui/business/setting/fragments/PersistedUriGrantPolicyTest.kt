package com.m3u.smartphone.ui.business.setting.fragments

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PersistedUriGrantPolicyTest {
    @Test
    fun `only content uris require a persistable uri grant`() {
        assertTrue(requiresPersistableUriGrant("content"))
        assertTrue(requiresPersistableUriGrant("CONTENT"))
        assertFalse(requiresPersistableUriGrant("file"))
        assertFalse(requiresPersistableUriGrant("https"))
        assertFalse(requiresPersistableUriGrant(null))
    }
}
