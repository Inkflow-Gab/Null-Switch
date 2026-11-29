// SPDX-FileCopyrightText: 2026 STORM TEAM
// SPDX-License-Identifier: GPL-3.0-or-later

package org.yuzu.yuzu_emu.utils

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.app.ActivityManager
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.progressindicator.LinearProgressIndicator
import org.yuzu.yuzu_emu.R
import java.io.File
import java.util.Locale

/**
 * Detects the device's RAM, CPU and GPU and applies the best settings
 * profile for high FPS with no frame drops.
 *
 * Shows a cool animated popup: a live "detecting" sequence with spec cards
 * popping in one by one, then — on Apply — a step-by-step checklist with a
 * progress bar while each group of settings is written, finishing with a
 * success state and the recommended tier badge.
 */
object HardwareOptimizer {

    data class DeviceSpecs(
        val ramGb: Double,
        val cpuCores: Int,
        val bigCores: Int,
        val deviceName: String,
        val gpuName: String,
        val socName: String
    )

    enum class Tier(val labelRes: Int) {
        LOW(R.string.auto_optimize_tier_low),
        MEDIUM(R.string.auto_optimize_tier_medium),
        HIGH(R.string.auto_optimize_tier_high),
        ULTRA(R.string.auto_optimize_tier_ultra)
    }

    private const val STEP_DELAY_MS = 350L
    private val DONE_GREEN = Color.rgb(46, 160, 67)

    fun detectSpecs(context: Context): DeviceSpecs {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager?.getMemoryInfo(memInfo)
        val ramGb = memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)

        val cores = Runtime.getRuntime().availableProcessors()
        val big = detectBigCores(cores)
        val name = "${Build.MANUFACTURER} ${Build.MODEL}".trim()

        var gpu = Build.HARDWARE
        var soc = Build.HARDWARE
        try {
            val profile = StormHardwareCalibrator.detectHardware(context)
            if (profile.gpuName.isNotBlank()) gpu = profile.gpuName
            if (profile.socName.isNotBlank()) soc = profile.socName
        } catch (_: Exception) {
            // Fall back to Build.HARDWARE above.
        }

        return DeviceSpecs(ramGb, cores, big, name, gpu, soc)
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

    /** Applies every step of [applyPlan] and saves. Used outside the dialog. */
    fun applyOptimalSettings(tier: Tier) {
        applyPlan(tier).forEach { it.second() }
    }

    /**
     * The actual settings writes, grouped into labelled steps so the dialog
     * can check them off one by one as they are applied. Every tier gets the
     * anti-stutter baseline (async shaders, async presentation, async GPU
     * emulation, disk shader cache).
     */
    private fun applyPlan(tier: Tier): List<Pair<Int, () -> Unit>> {
        val steps = mutableListOf<Pair<Int, () -> Unit>>()

        steps += R.string.hw_opt_apply_async to {
            NativeConfig.setBoolean("use_asynchronous_shaders", true)
            NativeConfig.setBoolean("async_presentation", true)
            NativeConfig.setBoolean("use_asynchronous_gpu_emulation", true)
            NativeConfig.setBoolean("use_disk_shader_cache", true)
            NativeConfig.setBoolean("use_reactive_flushing", false)
        }
        steps += R.string.hw_opt_apply_graphics to {
            when (tier) {
                Tier.LOW -> {
                    NativeConfig.setInt("resolution_setup", 2) // 0.75x
                    NativeConfig.setInt("gpu_accuracy", 0) // Low
                    NativeConfig.setInt("anti_aliasing", 0) // None
                }
                Tier.MEDIUM -> {
                    NativeConfig.setInt("resolution_setup", 3) // 1x
                    NativeConfig.setInt("gpu_accuracy", 1) // Normal
                    NativeConfig.setInt("anti_aliasing", 1) // FXAA
                    NativeConfig.setInt("scaling_filter", 6) // FSR
                }
                Tier.HIGH -> {
                    NativeConfig.setInt("resolution_setup", 5) // 1.5x
                    NativeConfig.setInt("gpu_accuracy", 1) // Normal
                    NativeConfig.setInt("anti_aliasing", 1) // FXAA
                    NativeConfig.setInt("scaling_filter", 6) // FSR
                }
                Tier.ULTRA -> {
                    NativeConfig.setInt("resolution_setup", 6) // 2x
                    NativeConfig.setInt("gpu_accuracy", 2) // High
                    NativeConfig.setInt("anti_aliasing", 2) // SMAA
                    NativeConfig.setInt("scaling_filter", 6) // FSR
                }
            }
        }
        steps += R.string.hw_opt_apply_antistutter to {
            when (tier) {
                Tier.LOW -> {
                    NativeConfig.setBoolean("enable_frame_skipping", true)
                    NativeConfig.setBoolean("dynamic_performance_scaler", true)
                    NativeConfig.setBoolean("use_fast_gpu_time", true)
                    NativeConfig.setBoolean("storm_lowend_turbo", true)
                }
                Tier.MEDIUM -> {
                    NativeConfig.setBoolean("enable_frame_skipping", true)
                    NativeConfig.setBoolean("dynamic_performance_scaler", true)
                    NativeConfig.setBoolean("use_fast_gpu_time", true)
                    NativeConfig.setBoolean("storm_lowend_turbo", false)
                }
                Tier.HIGH -> {
                    NativeConfig.setBoolean("enable_frame_skipping", false)
                    NativeConfig.setBoolean("dynamic_performance_scaler", true)
                    NativeConfig.setBoolean("use_fast_gpu_time", false)
                    NativeConfig.setBoolean("storm_lowend_turbo", false)
                }
                Tier.ULTRA -> {
                    NativeConfig.setBoolean("enable_frame_skipping", false)
                    NativeConfig.setBoolean("dynamic_performance_scaler", false)
                    NativeConfig.setBoolean("use_fast_gpu_time", false)
                    NativeConfig.setBoolean("storm_lowend_turbo", false)
                }
            }
        }
        steps += R.string.hw_opt_apply_memory to {
            when (tier) {
                Tier.LOW -> NativeConfig.setInt("memory_layout_mode", 0) // 4 GiB
                Tier.MEDIUM -> NativeConfig.setInt("memory_layout_mode", 1) // 6 GiB
                Tier.HIGH -> NativeConfig.setInt("memory_layout_mode", 2) // 8 GiB
                Tier.ULTRA -> NativeConfig.setInt("memory_layout_mode", 2) // 8 GiB
            }
        }
        steps += R.string.hw_opt_apply_save to {
            NativeConfig.saveGlobalConfig()
        }
        return steps
    }

    /**
     * Shows the animated Auto-Optimize popup: detecting sequence first,
     * then an Apply button, then a live applying checklist, then success.
     * [onApplied] fires once the settings have been written and saved.
     */
    fun showOptimizeDialog(activity: FragmentActivity, onApplied: () -> Unit) {
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_hardware_optimizer, null)

        val title = view.findViewById<TextView>(R.id.optimizer_title)
        val subtitle = view.findViewById<TextView>(R.id.optimizer_subtitle)
        val headerIcon = view.findViewById<ImageView>(R.id.optimizer_header_icon)
        val deviceValue = view.findViewById<TextView>(R.id.spec_device_value)
        val cardRam = view.findViewById<View>(R.id.card_spec_ram)
        val cardCpu = view.findViewById<View>(R.id.card_spec_cpu)
        val cardGpu = view.findViewById<View>(R.id.card_spec_gpu)
        val ramValue = view.findViewById<TextView>(R.id.spec_ram_value)
        val cpuValue = view.findViewById<TextView>(R.id.spec_cpu_value)
        val gpuValue = view.findViewById<TextView>(R.id.spec_gpu_value)
        val tierBadge = view.findViewById<TextView>(R.id.optimizer_tier_badge)
        val progress = view.findViewById<LinearProgressIndicator>(R.id.optimizer_progress)
        val stepsBox = view.findViewById<LinearLayout>(R.id.optimizer_steps)
        val btnCancel = view.findViewById<MaterialButton>(R.id.btn_optimizer_cancel)
        val btnApply = view.findViewById<MaterialButton>(R.id.btn_optimizer_apply)
        val btnDone = view.findViewById<MaterialButton>(R.id.btn_optimizer_done)

        val dialog = MaterialAlertDialogBuilder(activity)
            .setView(view)
            .setCancelable(false)
            .create()

        val handler = Handler(Looper.getMainLooper())

        // Pulsing lightning bolt while the popup is working.
        val pulse = ObjectAnimator.ofPropertyValuesHolder(
            headerIcon,
            PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.18f),
            PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.18f)
        ).apply {
            duration = 550
            repeatCount = ObjectAnimator.INFINITE
            repeatMode = ObjectAnimator.REVERSE
        }

        fun popIn(target: View) {
            target.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .start()
        }

        fun addStep(label: String): TextView {
            val tv = TextView(activity).apply {
                text = "⏳  $label"
                textSize = 13f
                setTextColor(Color.GRAY)
                alpha = 0f
                setPadding(0, 6, 0, 6)
            }
            stepsBox.addView(tv)
            tv.animate().alpha(1f).setDuration(200).start()
            return tv
        }

        fun completeStep(tv: TextView, label: String, detail: String) {
            tv.text = if (detail.isEmpty()) "✅  $label" else "✅  $label  —  $detail"
            tv.setTextColor(DONE_GREEN)
            tv.animate().scaleX(1.03f).scaleY(1.03f).setDuration(120).withEndAction {
                tv.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
            }.start()
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnDone.setOnClickListener { dialog.dismiss() }
        dialog.setOnDismissListener {
            handler.removeCallbacksAndMessages(null)
            pulse.cancel()
        }

        dialog.show()
        pulse.start()

        // ---------------- Phase 1: detecting ----------------
        title.setText(R.string.hw_opt_title_detecting)
        subtitle.setText(R.string.hw_opt_sub_detecting)
        btnApply.isEnabled = false

        val specs = detectSpecs(activity)
        val tier = determineTier(specs)
        val ramText = String.format(Locale.US, "%.1f GB", specs.ramGb)
        val cpuText = activity.getString(R.string.hw_opt_cpu_fmt, specs.cpuCores, specs.bigCores)

        val detectSteps: List<Pair<Int, () -> Unit>> = listOf(
            R.string.hw_opt_step_ram to {
                ramValue.text = ramText
                popIn(cardRam)
            },
            R.string.hw_opt_step_cpu to {
                cpuValue.text = cpuText
                popIn(cardCpu)
            },
            R.string.hw_opt_step_gpu to {
                gpuValue.text = specs.gpuName
                deviceValue.text = "📱  ${specs.deviceName}"
                popIn(cardGpu)
                popIn(deviceValue)
            },
            R.string.hw_opt_step_tier to {
                tierBadge.text = activity.getString(
                    R.string.hw_opt_tier_fmt,
                    activity.getString(tier.labelRes)
                )
                popIn(tierBadge)
            }
        )

        fun runDetectStep(index: Int) {
            if (!dialog.isShowing) return
            if (index >= detectSteps.size) {
                // Ready state.
                title.setText(R.string.hw_opt_title_ready)
                subtitle.setText(R.string.hw_opt_sub_ready)
                progress.setProgressCompat(100, true)
                pulse.cancel()
                headerIcon.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
                btnApply.isEnabled = true
                return
            }
            val (labelRes, reveal) = detectSteps[index]
            val label = activity.getString(labelRes)
            val row = addStep(label)
            handler.postDelayed({
                if (!dialog.isShowing) return@postDelayed
                reveal()
                val detail = when (index) {
                    0 -> ramText
                    1 -> cpuText
                    2 -> specs.gpuName
                    else -> activity.getString(tier.labelRes)
                }
                completeStep(row, label, detail)
                progress.setProgressCompat((index + 1) * 100 / detectSteps.size, true)
                runDetectStep(index + 1)
            }, STEP_DELAY_MS)
        }

        // ---------------- Phase 2: applying ----------------
        btnApply.setOnClickListener {
            btnApply.isEnabled = false
            btnCancel.isEnabled = false
            btnApply.visibility = View.GONE
            btnCancel.visibility = View.GONE
            title.setText(R.string.hw_opt_title_applying)
            subtitle.setText(R.string.hw_opt_sub_detecting)
            stepsBox.removeAllViews()
            progress.setProgressCompat(0, true)
            pulse.start()

            val plan = applyPlan(tier)

            fun runApplyStep(index: Int) {
                if (!dialog.isShowing) return
                if (index >= plan.size) {
                    // Success state.
                    pulse.cancel()
                    headerIcon.animate().scaleX(1f).scaleY(1f).setDuration(150).start()
                    title.setText(R.string.hw_opt_title_done)
                    subtitle.setText(R.string.hw_opt_sub_done)
                    progress.setProgressCompat(100, true)
                    btnDone.visibility = View.VISIBLE
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                    onApplied()
                    return
                }
                val (labelRes, write) = plan[index]
                val label = activity.getString(labelRes)
                val row = addStep(label)
                handler.postDelayed({
                    if (!dialog.isShowing) return@postDelayed
                    write()
                    completeStep(row, label, "")
                    progress.setProgressCompat((index + 1) * 100 / plan.size, true)
                    runApplyStep(index + 1)
                }, STEP_DELAY_MS)
            }
            runApplyStep(0)
        }

        runDetectStep(0)
    }
}
