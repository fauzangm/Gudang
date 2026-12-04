package id.nocturne.offlinefirst.core.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import id.nocturne.offlinefirst.core.constant.AppConstant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val workManager get() = WorkManager.getInstance(context)

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    private fun oneTimeRequest() = OneTimeWorkRequestBuilder<SyncWorker>()
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_SECONDS, TimeUnit.SECONDS)
        .build()

    /** Dipanggil setiap ada perubahan data. Antri di belakang sync yang sedang berjalan. */
    fun enqueue() {
        workManager.enqueueUniqueWork(
            AppConstant.SYNC_WORK_NAME,
            ExistingWorkPolicy.APPEND_OR_REPLACE,
            oneTimeRequest(),
        )
    }

    /** Paksa sync sekarang (mis. server baru online), membatalkan antrian backoff. */
    fun syncNow() {
        workManager.enqueueUniqueWork(
            AppConstant.SYNC_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            oneTimeRequest(),
        )
    }

    /** Jaring pengaman bila enqueue terlewat. */
    fun schedulePeriodic() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(PERIODIC_MINUTES, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniquePeriodicWork(
            AppConstant.SYNC_PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    fun observeRunning(): Flow<Boolean> =
        workManager.getWorkInfosForUniqueWorkFlow(AppConstant.SYNC_WORK_NAME)
            .map { infos -> infos.any { it.state == WorkInfo.State.RUNNING } }

    private companion object {
        const val BACKOFF_SECONDS = 10L
        const val PERIODIC_MINUTES = 15L
    }
}
