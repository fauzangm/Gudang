package id.nocturne.offlinefirst.core.device

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import id.nocturne.offlinefirst.BuildConfig
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Identitas device + sumber waktu untuk deteksi manipulasi jam. */
@Singleton
class DeviceInfo @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val prefs = context.getSharedPreferences("device_info", Context.MODE_PRIVATE)

    val deviceId: String by lazy {
        prefs.getString(KEY_DEVICE_ID, null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString(KEY_DEVICE_ID, it).apply()
        }
    }

    val appVersion: String = BuildConfig.VERSION_NAME

    fun deviceTime(): Long = System.currentTimeMillis()

    fun elapsedRealtime(): Long = SystemClock.elapsedRealtime()

    fun bootCount(): Int =
        Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, 0)

    private companion object {
        const val KEY_DEVICE_ID = "device_id"
    }
}
