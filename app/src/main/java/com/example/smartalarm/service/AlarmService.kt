package com.example.smartalarm.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.*
import androidx.core.app.NotificationCompat
import com.example.smartalarm.ui.alarm.AlarmRingActivity
import kotlinx.coroutines.*

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var gradualVolumeJob: Job? = null
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var audioManager: AudioManager? = null
    private var shakeDetector: ShakeDetector? = null

    private var currentAlarmId: Long = -1
    private var shakeToStop: Boolean = false
    private var shakeIntensity: Int = 3

    companion object {
        const val CHANNEL_ID = "alarm_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP_ALARM = "STOP_ALARM"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALARM -> {
                stopAlarm()
                return START_NOT_STICKY
            }
        }

        currentAlarmId = intent?.getLongExtra("ALARM_ID", -1) ?: -1
        val label = intent?.getStringExtra("ALARM_LABEL") ?: "Alarm"
        shakeToStop = intent?.getBooleanExtra("SHAKE_TO_STOP", false) ?: false
        shakeIntensity = intent?.getIntExtra("SHAKE_INTENSITY", 3) ?: 3
        val gradualMode = intent?.getBooleanExtra("GRADUAL_MODE", false) ?: false
        val vibrate = intent?.getBooleanExtra("VIBRATE", true) ?: true
        val ringtoneUri = intent?.getStringExtra("RINGTONE_URI")

        startForeground(NOTIFICATION_ID, createNotification(label))

        // Set audio to max volume for alarm
        setAlarmVolume()

        // Play ringtone
        playAlarm(ringtoneUri, gradualMode)

        // Vibrate if enabled
        if (vibrate) {
            startVibration()
        }

        // Start shake detector if enabled
        if (shakeToStop) {
            startShakeDetector()
        }

        // Start alarm ring activity
        if (intent != null) {
            val activityIntent = Intent(this, AlarmRingActivity::class.java).apply {
                this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtras(intent)
            }
            startActivity(activityIntent)
        }

        return START_STICKY
    }

    private fun startShakeDetector() {
        shakeDetector = ShakeDetector(this) { shakeCount, intensity ->
            // Check if shake pattern is valid
            if (shakeCount >= shakeIntensity && intensity >= shakeIntensity * 2f) {
                // Broadcast to activity to update UI
                val broadcastIntent = Intent("ALARM_SHAKE_DETECTED").apply {
                    putExtra("SHAKE_COUNT", shakeCount)
                    putExtra("SHAKE_INTENSITY", intensity)
                }
                sendBroadcast(broadcastIntent)

                // Stop alarm
                stopAlarmByShake()
            } else {
                // Update progress
                val progressIntent = Intent("ALARM_SHAKE_PROGRESS").apply {
                    putExtra("SHAKE_COUNT", shakeCount)
                    putExtra("REQUIRED_INTENSITY", shakeIntensity)
                }
                sendBroadcast(progressIntent)
            }
        }
        shakeDetector?.start()
    }

    private fun stopAlarmByShake() {
        // Broadcast to activity that alarm stopped by shake
        val intent = Intent("ALARM_STOPPED_BY_SHAKE")
        sendBroadcast(intent)

        stopAlarm()
    }

    private fun setAlarmVolume() {
        try {
            audioManager?.let { am ->
                // Save current volume
                val currentVolume = am.getStreamVolume(AudioManager.STREAM_ALARM)
                val maxVolume = am.getStreamMaxVolume(AudioManager.STREAM_ALARM)

                // Set alarm volume to at least 70%
                val targetVolume = (maxVolume * 0.7).toInt()
                if (currentVolume < targetVolume) {
                    am.setStreamVolume(
                        AudioManager.STREAM_ALARM,
                        targetVolume,
                        0
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playAlarm(ringtoneUriString: String?, gradual: Boolean) {
        try {
            // Stop existing player if any
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null

            val uri = if (!ringtoneUriString.isNullOrEmpty()) {
                Uri.parse(ringtoneUriString)
            } else {
                // Try alarm first, then ringtone, then notification
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }

            mediaPlayer = MediaPlayer().apply {
                // Reset before setting data source
                reset()

                setDataSource(applicationContext, uri)

                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setLegacyStreamType(AudioManager.STREAM_ALARM)
                        .build()
                )

                isLooping = true

                // Prepare first
                prepare()

                // Set volume after prepare
                if (gradual) {
                    setVolume(0.1f, 0.1f)
                } else {
                    setVolume(1.0f, 1.0f)
                }

                // Start playing
                start()

                // Start gradual increase if enabled
                if (gradual) {
                    startGradualVolumeIncrease()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to system ringtone
            try {
                val defaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

                mediaPlayer = MediaPlayer().apply {
                    reset()
                    setDataSource(applicationContext, defaultUri)
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .setLegacyStreamType(AudioManager.STREAM_ALARM)
                            .build()
                    )
                    isLooping = true
                    prepare()
                    setVolume(1.0f, 1.0f)
                    start()
                }
            } catch (fallbackException: Exception) {
                fallbackException.printStackTrace()
            }
        }
    }

    private fun startGradualVolumeIncrease() {
        gradualVolumeJob = serviceScope.launch {
            var volume = 0.1f
            while (volume < 1.0f && isActive) {
                delay(5000) // increase every 5 seconds
                volume += 0.15f
                if (volume > 1.0f) volume = 1.0f

                try {
                    mediaPlayer?.setVolume(volume, volume)
                } catch (e: Exception) {
                    e.printStackTrace()
                    break
                }
            }
        }
    }

    private fun startVibration() {
        val pattern = longArrayOf(0, 1000, 1000) // vibrate 1s, pause 1s
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator?.vibrate(
                VibrationEffect.createWaveform(pattern, 0),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .build()
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator?.vibrate(pattern, 0)
        }
    }

    fun stopAlarm() {
        gradualVolumeJob?.cancel()
        shakeDetector?.stop()
        shakeDetector = null

        try {
            mediaPlayer?.stop()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotification(label: String): Notification {
        val intent = Intent(this, AlarmRingActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_STOP_ALARM
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 1, stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Alarm Ringing")
            .setContentText(label)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(pendingIntent, true)
            .setOngoing(true)
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Stop",
                stopPendingIntent
            )
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alarm notifications"
                setSound(null, null)
                enableVibration(true)
                setBypassDnd(true)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
        serviceScope.cancel()
    }
}