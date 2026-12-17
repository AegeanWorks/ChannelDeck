package com.m3u.data.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.WorkManager
import com.m3u.data.database.model.DataSource

class SubscriptionRetryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val dataSource = intent
            .getStringExtra(SubscriptionWorker.INPUT_STRING_DATA_SOURCE_VALUE)
            ?.let(DataSource::ofOrNull)
            ?: return
        val workManager = WorkManager.getInstance(context)
        when (dataSource) {
            DataSource.M3U -> {
                val title = intent.getStringExtra(SubscriptionWorker.INPUT_STRING_TITLE)
                    ?: return
                val url = WorkerCredentialCipher.decrypt(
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
                val playlistUrl = WorkerCredentialCipher.decrypt(
                    intent.getStringExtra(
                        SubscriptionWorker.INPUT_STRING_EPG_PLAYLIST_URL
                    )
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
                    ?: return
                val url = WorkerCredentialCipher.decrypt(
                    intent.getStringExtra(SubscriptionWorker.INPUT_STRING_URL)
                ) ?: return
                val basicUrl = WorkerCredentialCipher.decrypt(
                    intent.getStringExtra(SubscriptionWorker.INPUT_STRING_BASIC_URL)
                ) ?: return
                val username = WorkerCredentialCipher.decrypt(
                    intent.getStringExtra(SubscriptionWorker.INPUT_STRING_USERNAME)
                ) ?: return
                val password = WorkerCredentialCipher.decrypt(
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
    }
}
