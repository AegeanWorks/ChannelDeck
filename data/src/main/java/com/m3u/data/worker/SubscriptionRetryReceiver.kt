package com.m3u.data.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.WorkManager
import com.m3u.data.database.model.DataSource
import timber.log.Timber

class SubscriptionRetryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val dataSource = intent
            .getStringExtra(SubscriptionWorker.INPUT_STRING_DATA_SOURCE_VALUE)
            ?.let(DataSource::ofOrNull)
            ?: return
        val workManager = WorkManager.getInstance(context)
        try {
            when (dataSource) {
                DataSource.M3U -> {
                    val title = intent.getStringExtra(SubscriptionWorker.INPUT_STRING_TITLE)
                        ?: return logDropped("title")
                    val url = decryptOrNull(
                        "url",
                        intent.getStringExtra(SubscriptionWorker.INPUT_STRING_URL)
                    ) ?: return
                    SubscriptionWorker.m3u(
                        workManager = workManager,
                        title = title,
                        url = url,
                        requireExistingPlaylist = intent.getBooleanExtra(
                            SubscriptionWorker.INPUT_BOOLEAN_REQUIRE_EXISTING_PLAYLIST,
                            false,
                        ),
                    )
                }

                DataSource.EPG -> {
                    val playlistUrl = decryptOrNull(
                        "epg playlist url",
                        intent.getStringExtra(SubscriptionWorker.INPUT_STRING_EPG_PLAYLIST_URL)
                    ) ?: return
                    SubscriptionWorker.epg(
                        workManager = workManager,
                        playlistUrl = playlistUrl,
                        ignoreCache = intent.getBooleanExtra(
                            SubscriptionWorker.INPUT_BOOLEAN_EPG_IGNORE_CACHE,
                            false,
                        ),
                    )
                }

                DataSource.Xtream -> {
                    val title = intent.getStringExtra(SubscriptionWorker.INPUT_STRING_TITLE)
                        ?: return logDropped("title")
                    val url = decryptOrNull(
                        "url",
                        intent.getStringExtra(SubscriptionWorker.INPUT_STRING_URL)
                    ) ?: return
                    val basicUrl = decryptOrNull(
                        "basic url",
                        intent.getStringExtra(SubscriptionWorker.INPUT_STRING_BASIC_URL)
                    ) ?: return
                    val username = decryptOrNull(
                        "username",
                        intent.getStringExtra(SubscriptionWorker.INPUT_STRING_USERNAME)
                    ) ?: return
                    val password = decryptOrNull(
                        "password",
                        intent.getStringExtra(SubscriptionWorker.INPUT_STRING_PASSWORD)
                    ) ?: return
                    SubscriptionWorker.xtream(
                        workManager = workManager,
                        title = title,
                        url = url,
                        basicUrl = basicUrl,
                        username = username,
                        password = password,
                        requireExistingPlaylist = intent.getBooleanExtra(
                            SubscriptionWorker.INPUT_BOOLEAN_REQUIRE_EXISTING_PLAYLIST,
                            false,
                        ),
                    )
                }

                else -> Unit
            }
        } catch (error: Exception) {
            Timber.tag(TAG).e(error, "Unable to reschedule subscription retry")
        }
    }

    private fun decryptOrNull(field: String, value: String?): String? {
        val decrypted = WorkerCredentialCipher.decrypt(value)
        if (decrypted == null) logDropped(field)
        return decrypted
    }

    private fun logDropped(field: String) {
        Timber.tag(TAG).w("Dropping subscription retry: missing or undecryptable %s", field)
    }

    private companion object {
        const val TAG = "SubscriptionRetryReceiver"
    }
}
