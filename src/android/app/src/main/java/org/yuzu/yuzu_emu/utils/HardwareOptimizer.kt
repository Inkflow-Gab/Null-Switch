// SPDX-FileCopyrightText: 2026 STORM TEAM
// SPDX-License-Identifier: GPL-3.0-or-later

package org.yuzu.yuzu_emu.utils

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.fragment.app.FragmentActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import org.yuzu.yuzu_emu.R
import java.io.File
import java.util.Locale

/**
 * Detects the device's RAM, CPU and GPU and applies the best settings
 * profile for high FPS with no frame drops.
 */
object HardwareOptimizer {

    data class DeviceSpecs(
        val ramGb: Double,
        val cpuCores: Int,
        val bigCores: Int,
        val deviceName: String
    )

    enum class Tier(val labelRes: Int) {
        LOW(R.string.auto_optimize_tier_low),
        MEDIUM(R.string.auto_optimize_tier_medium),
        HIGH(R.string.auto_optimize_tier_high),
        ULTRA(R.string.auto_optimize_tier_ultra)
    }

    fun detectSpecs(context: Context): DeviceSpecs {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager?.getMemoryInfo(memInfo)
        val ramGb = memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)

        val cores = Runtime.getRuntime().availableProcessors()
        val big = detectBigCores(cores)
        val name = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

        return DeviceSpecs(ramGb, cores, big, name)
    }

    /**
     * Counts "big" cores by comparing each core's max frequency against the
     * fastest core. Falls back to the total core count when sysfs is
     * unavailable.
     */
    private fun detectBigCores(totalCores: Int): Int {
        return try {
            val freqs = (0 until totalCores).mapNotNull { i ->
                File("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
                    .takeIf { it.exists() }
                    ?.readText()?.trim()?.toLongOrNull()
            }
            if (freqs.isEmpty()) {
                totalCores
            } else {
                val max = freqs.max()
                freqs.count { it >= (max * 0.9).toLong() }
            }
        } catch (_: Exception) {
            totalCores
        }
    }

    fun determineTier(specs: DeviceSpecs): Tier = when {
        specs.ramGb >= 12.0 && specs.cpuCores >= 8 -> Tier.ULTRA
        specs.ramGb >= 8.0 -> Tier.HIGH
        specs.ramGb >= 6.0 -> Tier.MEDIUM
        else -> Tier.LOW
    }

    /**
     * Applies the settings bundle for the given tier and saves the global
     * config. Every tier gets the anti-stutter baseline (async shaders,
     * async presentation, async GPU emulation, disk shader cache).
     */
    fun applyOptimalSettings(tier: Tier) {
        NativeConfig.setBoolean("use_asynchronous_shaders", true)
        NativeConfig.setBoolean("async_presentation", true)
        NativeConfig.setBoolean("use_asynchronous_gpu_emulation", true)
        NativeConfig.setBoolean("use_disk_shader_cache", true)
        NativeConfig.setBoolean("use_reactive_flushing", false)

        when (tier) {
            Tier.LOW -> {
                NativeConfig.setInt("resolution_setup", 2) // 0.75x
                NativeConfig.setInt("gpu_accuracy", 0) // Low
                NativeConfig.setInt("anti_aliasing", 0) // None
                NativeConfig.setBoolean("enable_frame_skipping", true)
                NativeConfig.setBoolean("dynamic_performance_scaler", true)
                NativeConfig.setBoolean("use_fast_gpu_time", true)
                NativeConfig.setBoolean("storm_lowend_turbo", true)
                NativeConfig.setInt("memory_layout_mode", 0) // 4 GiB
            }
            Tier.MEDIUM -> {
                NativeConfig.setInt("resolution_setup", 3) // 1x
                NativeConfig.setInt("gpu_accuracy", 1) // Normal
                NativeConfig.setInt("anti_aliasing", 1) // FXAA
                NativeConfig.setInt("scaling_filter", 6) // FSR
                NativeConfig.setBoolean("enable_frame_skipping", true)
                NativeConfig.setBoolean("dynamic_performance_scaler", true)
                NativeConfig.setBoolean("use_fast_gpu_time", true)
                NativeConfig.setBoolean("storm_lowend_turbo", false)
                NativeConfig.setInt("memory_layout_mode", 1) // 6 GiB
            }
            Tier.HIGH -> {
                NativeConfig.setInt("resolution_setup", 5) // 1.5x
                NativeConfig.setInt("gpu_accuracy", 1) // Normal
                NativeConfig.setInt("anti_aliasing", 1) // FXAA
                NativeConfig.setInt("scaling_filter", 6) // FSR
                NativeConfig.setBoolean("enable_frame_skipping", false)
                NativeConfig.setBoolean("dynamic_performance_scaler", true)
                NativeConfig.setBoolean("use_fast_gpu_time", false)
                NativeConfig.setBoolean("storm_lowend_turbo", false)
                NativeConfig.setInt("memory_layout_mode", 2) // 8 GiB
            }
            Tier.ULTRA -> {
                NativeConfig.setInt("resolution_setup", 6) // 2x
                NativeConfig.setInt("gpu_accuracy", 2) // High
                NativeConfig.setInt("anti_aliasing", 2) // SMAA
                NativeConfig.setInt("scaling_filter", 6) // FSR
                NativeConfig.setBoolean("enable_frame_skipping", false)
                NativeConfig.setBoolean("dynamic_performance_scaler", false)
                NativeConfig.setBoolean("use_fast_gpu_time", false)
                NativeConfig.setBoolean("storm_lowend_turbo", false)
                NativeConfig.setInt("memory_layout_mode", 2) // 8 GiB
            }
        }
        NativeConfig.saveGlobalConfig()
    }

    /**
     * Shows a dialog with the detected specs and the recommended profile.
     * Applies the profile when the user confirms.
     */
    fun showOptimizeDialog(activity: FragmentActivity, onApplied: () -> Unit) {
        val specs = detectSpecs(activity)
        val tier = determineTier(specs)
        val ramText = String.format(Locale.US, "%.1f", specs.ramGb)
        val message = activity.getString(
            R.string.auto_optimize_dialog_message,
            specs.deviceName,
            ramText,
            specs.cpuCores,
            specs.bigCores,
            activity.getString(tier.labelRes)
        )
        MaterialAlertDialogBuilder(activity)
            .setTitle(R.string.auto_optimize)
            .setMessage(message)
            .setPositiveButton(R.string.apply_driver_positive) { _, _ ->
                applyOptimalSettings(tier)
                onApplied()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }
}
