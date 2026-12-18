package com.m3u.smartphone

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import com.m3u.i18n.R.string
import com.m3u.smartphone.ui.common.internal.SharedPlaylistImport
import com.m3u.smartphone.ui.common.internal.SharedPlaylistImportStore
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class SharedPlaylistImportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val resolved = runCatching { resolveImport(intent) }.getOrNull()
        if (resolved == null) {
            Toast.makeText(
                this,
                string.feat_setting_playlist_share_invalid,
                Toast.LENGTH_LONG,
            ).show()
            finish()
            return
        }
        SharedPlaylistImportStore.publish(
            SharedPlaylistImport(
                title = resolved.title,
                url = resolved.url,
                localUri = resolved.localUri,
            )
        )
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
        }
        startActivity(launchIntent)
        finish()
    }

    private fun resolveImport(source: Intent?): ResolvedSharedImport? {
        if (source == null) return null
        when (source.action) {
            Intent.ACTION_VIEW -> {
                val data = source.data ?: return null
                return resolveUri(data)
            }

            Intent.ACTION_SEND -> {
                val stream = source.sharedStreamOrNull()
                if (stream != null) return resolveUri(stream)
                val text = source.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()?.trim()
                val url = text?.let(::extractUrl)
                if (url != null && isSupportedHttpUrl(url)) {
                    return ResolvedSharedImport(
                        title = deriveUrlTitle(url),
                        url = url,
                    )
                }
            }
        }
        return null
    }

    private fun resolveUri(uri: Uri): ResolvedSharedImport? {
        val scheme = uri.scheme?.lowercase() ?: return null
        return when (scheme) {
            "http", "https" -> {
                val url = uri.toString().trim()
                if (!isSupportedHttpUrl(url)) null
                else ResolvedSharedImport(
                    title = deriveUrlTitle(url),
                    url = url,
                )
            }

            "content", "file" -> {
                val localUri = copyBoundedM3u(uri) ?: return null
                ResolvedSharedImport(
                    title = deriveUriTitle(uri),
                    localUri = localUri,
                )
            }

            else -> null
        }
    }

    private fun copyBoundedM3u(uri: Uri): String? {
        val directory = File(filesDir, SHARED_IMPORT_DIRECTORY)
        if (!directory.exists() && !directory.mkdirs()) return null
        val pruneBefore = System.currentTimeMillis() - SHARED_IMPORT_RETENTION_MILLIS
        directory.listFiles()
            ?.filter { file ->
                file.isFile &&
                    file.name.startsWith("shared-") &&
                    file.name.endsWith(".m3u") &&
                    file.lastModified() < pruneBefore
            }
            ?.forEach(File::delete)
        val outputFile = File(
            directory,
            "shared-${System.currentTimeMillis()}-${System.nanoTime()}.m3u"
        )
        return try {
            val input = contentResolver.openInputStream(uri) ?: return null
            input.use { stream ->
                FileOutputStream(outputFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        total += read
                        if (total > MAX_SHARED_PLAYLIST_BYTES) {
                            throw IOException("Shared playlist is too large")
                        }
                        output.write(buffer, 0, read)
                    }
                }
            }
            if (!looksLikeM3u(outputFile)) {
                outputFile.delete()
                return null
            }
            Uri.fromFile(outputFile).toString()
        } catch (_: Exception) {
            outputFile.delete()
            null
        }
    }

    private fun looksLikeM3u(file: File): Boolean {
        if (!file.isFile || file.length() == 0L) return false
        val bytes = ByteArray(minOf(file.length(), M3U_HEADER_CHECK_BYTES).toInt())
        file.inputStream().use { input ->
            var readTotal = 0
            while (readTotal < bytes.size) {
                val read = input.read(bytes, readTotal, bytes.size - readTotal)
                if (read < 0) break
                readTotal += read
            }
        }
        val header = String(bytes, Charsets.UTF_8).removePrefix("\uFEFF")
        return header.contains("#EXTM3U", ignoreCase = true) ||
            header.contains("#EXTINF", ignoreCase = true)
    }

    private fun deriveUriTitle(uri: Uri): String {
        val displayName = runCatching {
            if (uri.scheme == "content") {
                contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null,
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (index >= 0) cursor.getString(index) else null
                    } else {
                        null
                    }
                }
            } else {
                null
            }
        }.getOrNull()
        val rawName = displayName ?: uri.lastPathSegment
        return sanitizeTitle(rawName)
    }

    private fun deriveUrlTitle(url: String): String {
        val path = runCatching { Uri.parse(url).path }.getOrNull()
        val segment = path?.substringAfterLast('/', missingDelimiterValue = "")
        return sanitizeTitle(segment)
    }

    private fun sanitizeTitle(raw: String?): String {
        val fallback = getString(string.ui_destination_playlist)
        val removedExtension = raw.orEmpty()
            .substringAfterLast('/')
            .removeSuffix(".m3u8")
            .removeSuffix(".M3U8")
            .removeSuffix(".m3u")
            .removeSuffix(".M3U")
        val cleaned = removedExtension
            .replace(Regex("[\\p{Cntrl}\\u202A-\\u202E\\u2066-\\u2069]"), "")
            .trim()
            .take(64)
        return cleaned.ifEmpty { fallback }
    }

    private fun extractUrl(text: String): String? {
        val match = URL_PATTERN.find(text)?.value ?: return null
        return match.trimEnd('.', ',', ';', ')', ']', '>', '"', '\'')
    }

    private fun isSupportedHttpUrl(raw: String): Boolean {
        if (raw.isEmpty() || raw.length > MAX_SHARED_URL_LENGTH) return false
        if (raw.any { it.isWhitespace() || it.isISOControl() }) return false
        val uri = runCatching { Uri.parse(raw) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return false
        val host = uri.host?.trim().orEmpty()
        if (host.isEmpty()) return false
        if (host.any { it == '?' || it == '#' || it == '@' || it == '\\' }) return false
        return true
    }

    private fun Intent.sharedStreamOrNull(): Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
    } else {
        @Suppress("DEPRECATION")
        getParcelableExtra(Intent.EXTRA_STREAM)
    }

    private data class ResolvedSharedImport(
        val title: String,
        val url: String? = null,
        val localUri: String? = null,
    )

    private companion object {
        const val SHARED_IMPORT_DIRECTORY = "shared-imports"
        const val MAX_SHARED_PLAYLIST_BYTES = 2L * 1024L * 1024L
        const val M3U_HEADER_CHECK_BYTES = 32L * 1024L
        const val MAX_SHARED_URL_LENGTH = 4096
        const val SHARED_IMPORT_RETENTION_MILLIS = 24L * 60L * 60L * 1000L
        val URL_PATTERN = Regex("""https?://\S+""", RegexOption.IGNORE_CASE)
    }
}
