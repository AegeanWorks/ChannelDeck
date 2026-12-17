package com.m3u.smartphone

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SecurityConfigStaticTest {

    @Test
    fun `player activity is not exported and keeps single top launch mode`() {
        val manifest = moduleFile("src/main/AndroidManifest.xml").readText()
        val playerActivity = Regex(
            """<activity\s+android:name="\.ui\.business\.channel\.PlayerActivity"[\s\S]*?/>"""
        ).find(manifest)?.value
        assertTrue(playerActivity != null, "PlayerActivity declaration is missing")
        assertTrue(playerActivity.contains("android:exported=\"false\""))
        assertTrue(playerActivity.contains("android:launchMode=\"singleTop\""))
    }

    @Test
    fun `shared playlist import entry point is explicit and not a launcher`() {
        val manifest = moduleFile("src/main/AndroidManifest.xml").readText()
        val activity = Regex(
            """<activity\s+android:name="\.SharedPlaylistImportActivity"[\s\S]*?</activity>"""
        ).find(manifest)?.value
        assertTrue(activity != null, "SharedPlaylistImportActivity declaration is missing")
        assertTrue(activity.contains("android:exported=\"true\""))
        assertTrue(activity.contains("android.intent.action.VIEW"))
        assertTrue(activity.contains("android.intent.action.SEND"))
        assertFalse(activity.contains("android.intent.category.LAUNCHER"))
    }

    @Test
    fun `manifest keeps explicit network security config and removes debug hooks`() {
        val manifest = moduleFile("src/main/AndroidManifest.xml").readText()
        assertTrue(manifest.contains("android:networkSecurityConfig=\"@xml/network_security_config\""))
        assertTrue(manifest.contains("android:dataExtractionRules=\"@xml/data_extraction_rules\""))
        assertTrue(manifest.contains("android:fullBackupContent=\"@xml/backup_rules\""))
        assertFalse(manifest.contains("profileable"))
        assertFalse(manifest.contains("requestLegacyExternalStorage"))
        assertFalse(manifest.contains("android:usesCleartextTraffic"))
    }

    @Test
    fun `network security config trusts only system anchors and documents cleartext`() {
        val config = moduleFile("src/main/res/xml/network_security_config.xml").readText()
        assertTrue(config.contains("cleartextTrafficPermitted=\"true\""))
        assertTrue(config.contains("<certificates src=\"system\" />"))
        assertFalse(Regex("""<certificates[^>]*src="user""").containsMatchIn(config))
        assertFalse(Regex("""<pin-set""").containsMatchIn(config))
    }

    @Test
    fun `backup rules include only non-secret preferences`() {
        val backupRules = moduleFile("src/main/res/xml/backup_rules.xml").readText()
        val extractionRules = moduleFile("src/main/res/xml/data_extraction_rules.xml").readText()
        for (rules in listOf(backupRules, extractionRules)) {
            assertTrue(rules.contains("<include domain=\"file\" path=\"datastore/settings.preferences_pb\" />"))
            assertTrue(rules.contains("<exclude domain=\"sharedpref\" path=\".\" />"))
            assertTrue(rules.contains("<exclude domain=\"database\" path=\".\" />"))
            assertFalse(Regex("""<include\s+domain="(database|sharedpref)""").containsMatchIn(rules))
        }
    }

    @Test
    fun `file provider only shares the debug cache directory`() {
        val filepaths = moduleFile("src/main/res/xml/filepaths.xml").readText()
        assertTrue(filepaths.contains("<cache-path"))
        assertTrue(filepaths.contains("path=\"debug-default-library\""))
        assertFalse(filepaths.contains("root-path"))
        assertFalse(filepaths.contains("files-path"))
        assertFalse(filepaths.contains("external-path"))
        assertFalse(filepaths.contains("external-files-path"))
        assertFalse(filepaths.contains("external-cache-path"))
        assertFalse(filepaths.contains("path=\".\""))
    }

    @Test
    fun `signing material is git ignored`() {
        val gitignore = moduleFile("../../.gitignore").readText().lines()
            .map(String::trim)
        assertTrue("keystore.properties" in gitignore)
        assertTrue("*.keystore" in gitignore)
        assertTrue("*.jks" in gitignore)
    }

    private fun moduleFile(relativePath: String): File {
        val file = File(relativePath)
        assertTrue(file.isFile, "Missing expected file: ${file.absolutePath}")
        return file
    }
}
