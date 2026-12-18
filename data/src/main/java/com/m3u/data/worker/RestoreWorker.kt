package com.m3u.data.worker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.m3u.data.R
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.i18n.R.string
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.IOException
import kotlinx.coroutines.CancellationException
import timber.log.Timber

@HiltWorker
class RestoreWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val playlistRepository: PlaylistRepository,
    private val notificationManager: NotificationManager,
) : CoroutineWorker(context, params) {
    private val uri = inputData.getString(INPUT_URI)?.let { Uri.parse(it) }

    override suspend fun doWork(): Result {
        createChannel()
        val inputUri = uri ?: run {
            Timber.tag(TAG).w("Restore work is missing its input uri")
            return Result.failure()
        }
        try {
            playlistRepository.restoreOrThrow(inputUri)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: IOException) {
            Timber.tag(TAG).w(error, "Restore failed with an IO error")
            return if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
        } catch (error: Exception) {
            Timber.tag(TAG).w(error, "Restore failed")
            return Result.failure()
        }
        return Result.success()
    }

    override suspend fun getForegroundInfo(): ForegroundInfo {
        return ForegroundInfo(NOTIFICATION_ID, createNotification())
    }

    private fun createNotification(): Notification {
        return Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.round_file_download_24)
            .setContentTitle(context.getString(string.data_worker_restore_notification_title))
            .build()
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(string.data_worker_restore_notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        channel.description =
            context.getString(string.data_worker_restore_notification_channel_description)
        notificationManager.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "subscribe_channel"
        private const val NOTIFICATION_ID = 1226
        const val TAG = "restore"
        const val UNIQUE_WORK_NAME = "playlist-restore"
        const val INPUT_URI = "uri"
        private const val MAX_RETRIES = 2
    }
}
