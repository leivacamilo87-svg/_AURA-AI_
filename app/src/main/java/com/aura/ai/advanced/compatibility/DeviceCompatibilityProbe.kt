package com.aura.ai.advanced.compatibility

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import java.util.Locale

/** Read-only device capability snapshot. It does not collect identifiers or transmit data. */
data class DeviceCompatibilityReport(
    val manufacturer: String,
    val model: String,
    val hardware: String,
    val socModel: String?,
    val androidRelease: String,
    val apiLevel: Int,
    val supportedAbis: List<String>,
    val totalRamMb: Long?,
    val availableRamMb: Long?,
    val lowRamDevice: Boolean,
    val currentMemoryPressure: Boolean,
    val freeInternalStorageMb: Long,
    val hasCamera: Boolean,
    val hasMicrophone: Boolean,
    val biometricFrameworkAvailable: Boolean,
    val hasBluetooth: Boolean,
    val hasLocation: Boolean,
    val isAtLeastAndroid13: Boolean,
    val notes: List<String>
)

object DeviceCompatibilityProbe {
    fun collect(context: Context): DeviceCompatibilityReport {
        val app = context.applicationContext
        val activityManager = app.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memory = ActivityManager.MemoryInfo().also(activityManager::getMemoryInfo)
        val stat = StatFs(Environment.getDataDirectory().absolutePath)
        val pm = app.packageManager
        val totalMb = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) memory.totalMem / MIB else null
        val availableMb = memory.availMem / MIB
        val notes = mutableListOf<String>()
        if (Build.VERSION.SDK_INT < 26) notes += "Android anterior a 8.0: revisar compatibilidad mínima del proyecto."
        if (memory.lowMemory || activityManager.isLowRamDevice) notes += "El sistema informa presión de memoria o dispositivo de RAM baja."
        if (stat.availableBytes < 2L * 1024L * MIB) notes += "Menos de 2 GB de almacenamiento interno libre."
        if (Build.VERSION.SDK_INT < 33) notes += "Android inferior a 13; revisar permisos de notificaciones y cambios de plataforma."
        return DeviceCompatibilityReport(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            model = Build.MODEL.orEmpty(),
            hardware = Build.HARDWARE.orEmpty(),
            socModel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) Build.SOC_MODEL else null,
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            apiLevel = Build.VERSION.SDK_INT,
            supportedAbis = Build.SUPPORTED_ABIS.toList(),
            totalRamMb = totalMb,
            availableRamMb = availableMb,
            lowRamDevice = activityManager.isLowRamDevice,
            currentMemoryPressure = memory.lowMemory,
            freeInternalStorageMb = stat.availableBytes / MIB,
            hasCamera = pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY),
            hasMicrophone = pm.hasSystemFeature(PackageManager.FEATURE_MICROPHONE),
            biometricFrameworkAvailable = Build.VERSION.SDK_INT >= 23,
            hasBluetooth = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH),
            hasLocation = pm.hasSystemFeature(PackageManager.FEATURE_LOCATION),
            isAtLeastAndroid13 = Build.VERSION.SDK_INT >= 33,
            notes = notes
        )
    }

    fun asPlainText(report: DeviceCompatibilityReport): String = buildString {
        appendLine("AURA AI - DEVICE COMPATIBILITY")
        appendLine("Manufacturer: ${report.manufacturer}")
        appendLine("Model: ${report.model}")
        appendLine("Hardware: ${report.hardware}")
        appendLine("SoC model: ${report.socModel ?: "not exposed by this Android version"}")
        appendLine("Android: ${report.androidRelease} (API ${report.apiLevel})")
        appendLine("ABIs: ${report.supportedAbis.joinToString()}")
        appendLine("RAM total/free MB: ${report.totalRamMb ?: "unknown"}/${report.availableRamMb ?: "unknown"}")
        appendLine("Low RAM device: ${report.lowRamDevice}")
        appendLine("Current memory pressure: ${report.currentMemoryPressure}")
        appendLine("Internal storage free MB: ${report.freeInternalStorageMb}")
        appendLine("Camera/microphone: ${report.hasCamera}/${report.hasMicrophone}")
        appendLine("Biometric framework available: ${report.biometricFrameworkAvailable} (does not prove enrolled hardware works)")
        appendLine("Bluetooth/location: ${report.hasBluetooth}/${report.hasLocation}")
        appendLine("Android 13+: ${report.isAtLeastAndroid13}")
        if (report.notes.isNotEmpty()) appendLine("Notes: ${report.notes.joinToString(" | ")}")
    }

    private const val MIB = 1024L * 1024L
}
