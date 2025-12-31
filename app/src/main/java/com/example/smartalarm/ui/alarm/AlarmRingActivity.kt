package com.example.smartalarm.ui.alarm

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.smartalarm.databinding.ActivityAlarmRingBinding
import com.example.smartalarm.data.model.Statistics
import com.example.smartalarm.service.AlarmService
import com.example.smartalarm.service.ShakeDetector
import com.example.smartalarm.utils.ShakePatternAnalyzer
import com.example.smartalarm.utils.TimeFormatter
import com.example.smartalarm.viewmodels.StatisticsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AlarmRingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmRingBinding
    private lateinit var statisticsViewModel: StatisticsViewModel
    private var shakeDetector: ShakeDetector? = null

    private var alarmId: Long = -1
    private var shakeToStop = false
    private var shakeIntensity = 3
    private var statisticsId: Long = -1
    private var snoozeCount = 0
    private var triggeredTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show activity even when locked
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        binding = ActivityAlarmRingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statisticsViewModel = ViewModelProvider(this)[StatisticsViewModel::class.java]

        setupFromIntent()
        setupUI()
        setupShakeDetector()
        setupBackPressHandler()
        saveInitialStatistics()
    }

    private fun setupFromIntent() {
        alarmId = intent.getLongExtra("ALARM_ID", -1)
        val label = intent.getStringExtra("ALARM_LABEL") ?: "Alarm"
        shakeToStop = intent.getBooleanExtra("SHAKE_TO_STOP", false)
        shakeIntensity = intent.getIntExtra("SHAKE_INTENSITY", 3)

        binding.tvAlarmLabel.text = label
        binding.tvAlarmTime.text = TimeFormatter.formatTimestamp(System.currentTimeMillis())

        triggeredTime = System.currentTimeMillis()
    }

    private fun setupUI() {
        if (shakeToStop) {
            binding.btnDismiss.text = "Shake to Stop"
            binding.tvShakeInfo.text = "Shake your phone ${shakeIntensity} times"
            binding.tvShakeInfo.visibility = android.view.View.VISIBLE
            binding.shakeProgress.visibility = android.view.View.VISIBLE
            binding.shakeProgress.max = shakeIntensity
        } else {
            binding.btnDismiss.text = "Dismiss"
            binding.tvShakeInfo.visibility = android.view.View.GONE
            binding.shakeProgress.visibility = android.view.View.GONE

            binding.btnDismiss.setOnClickListener {
                stopAlarm("button")
            }
        }

        binding.btnSnooze.setOnClickListener {
            snoozeAlarm()
        }

        // Update clock every second
        lifecycleScope.launch {
            while (true) {
                binding.tvAlarmTime.text = TimeFormatter.formatTimestamp(System.currentTimeMillis())
                delay(1000)
            }
        }
    }

    private fun setupShakeDetector() {
        if (!shakeToStop) return

        shakeDetector = ShakeDetector(this) { shakeCount, intensity ->
            binding.shakeProgress.progress = shakeCount
            binding.tvShakeInfo.text = "Shake ${shakeCount}/${shakeIntensity}"

            if (ShakePatternAnalyzer.isValidPattern(shakeCount, intensity, shakeIntensity)) {
                stopAlarm("shake")
            }
        }
        shakeDetector?.start()
    }

    private fun saveInitialStatistics() {
        val stats = Statistics(
            alarmId = alarmId,
            triggeredAt = triggeredTime,
            stoppedAt = null,
            snoozedCount = 0,
            stopMethod = "unknown"
        )

        lifecycleScope.launch {
            try {
                statisticsId = statisticsViewModel.saveStatistics(stats) as? Long ?: 0L
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun stopAlarm(method: String) {
        val stats = Statistics(
            id = statisticsId,
            alarmId = alarmId,
            triggeredAt = triggeredTime,
            stoppedAt = System.currentTimeMillis(),
            snoozedCount = snoozeCount,
            stopMethod = method
        )

        lifecycleScope.launch {
            try {
                if (statisticsId > 0) {
                    statisticsViewModel.updateStatistics(stats)
                } else {
                    statisticsViewModel.saveStatistics(stats)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        stopService(android.content.Intent(this, AlarmService::class.java))
        finish()
    }

    private fun snoozeAlarm() {
        snoozeCount++

        // Save statistics with snooze count
        val stats = Statistics(
            id = statisticsId,
            alarmId = alarmId,
            triggeredAt = triggeredTime,
            stoppedAt = null, // Not stopped yet, just snoozed
            snoozedCount = snoozeCount,
            stopMethod = "snooze"
        )

        lifecycleScope.launch {
            try {
                if (statisticsId > 0) {
                    statisticsViewModel.updateStatistics(stats)
                } else {
                    statisticsId = statisticsViewModel.saveStatistics(stats) as? Long ?: 0L
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Stop current alarm service
        stopService(android.content.Intent(this, AlarmService::class.java))

        // Schedule snooze alarm for 5 minutes later
        val handler = android.os.Handler(android.os.Looper.getMainLooper())
        handler.postDelayed({
            val snoozeIntent = android.content.Intent(applicationContext, AlarmService::class.java).apply {
                putExtra("ALARM_ID", alarmId)
                putExtra("ALARM_LABEL", intent.getStringExtra("ALARM_LABEL") ?: "Alarm")
                putExtra("SHAKE_TO_STOP", shakeToStop)
                putExtra("SHAKE_INTENSITY", shakeIntensity)
                putExtra("GRADUAL_MODE", intent.getBooleanExtra("GRADUAL_MODE", false))
                putExtra("VIBRATE", intent.getBooleanExtra("VIBRATE", true))
                putExtra("RINGTONE_URI", intent.getStringExtra("RINGTONE_URI"))
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(snoozeIntent)
            } else {
                startService(snoozeIntent)
            }
        }, 5 * 60 * 1000) // 5 minutes

        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        shakeDetector?.stop()
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Prevent back button from dismissing alarm
                // User must use dismiss or snooze button
                // Do nothing - block back press
            }
        })
    }
}