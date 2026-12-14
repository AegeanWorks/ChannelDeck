package com.m3u.smartphone

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.m3u.data.worker.ExtensionPluginBootstrapWorker
import com.m3u.data.worker.PersistedUriPermissionCleanupWorker
import com.m3u.data.worker.ProviderCredentialRecoveryWorker
import com.m3u.data.worker.ProviderSessionCleanupWorker
import com.m3u.data.worker.initializePersistedUriPermissionLeases
import com.m3u.smartphone.startup.ApplicationStartupTask
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import timber.log.Timber
import timber.log.Timber.DebugTree

@HiltAndroidApp
class M3UApplication : Application(), Configuration.Provider, ImageLoaderFactory {
    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var startupTasks: Set<@JvmSuppressWildcards ApplicationStartupTask>

    override fun newImageLoader(): ImageLoader = AppImageLoader.build(this)

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(DebugTree())
        }
        initializePersistedUriPermissionLeases(this)
        val workManager = WorkManager.getInstance(this)
        PersistedUriPermissionCleanupWorker.enqueueRecovery(workManager)
        ProviderCredentialRecoveryWorker.enqueue(workManager)
        ProviderSessionCleanupWorker.enqueue(workManager)
        ExtensionPluginBootstrapWorker.enqueue(workManager)
        startupTasks.forEach { task -> task.enqueue(workManager) }
    }

    override val workManagerConfiguration: Configuration by lazy {
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
    }
}
