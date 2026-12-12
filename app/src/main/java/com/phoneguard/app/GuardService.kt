package com.phoneguard.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Location
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*

class GuardService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null
    private var requesterNumber: String = ""

    companion object {
        const val CHANNEL_ID = "guard_service_channel"
        const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        requesterNumber = intent?.getStringExtra("requester_number") ?: ""

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Phone Guard सक्रिय")
            .setContentText("सुरक्षा मोड चलिरहेको छ")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        PrefsHelper.setLostModeActive(this, true)
        startAlarm()
        startLocationUpdates()
        launchLostModeScreen()

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Phone Guard Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun startAlarm() {
        try {
            val alarmUri = android.net.Uri.parse("android.resource://$packageName/raw/alarm_sound")
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, alarmUri)
                isLooping = true
                setVolume(1.0f, 1.0f)
                prepare()
                start()
            }
            boostVolumeRepeatedly()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun boostVolumeRepeatedly() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        val maxVolume = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_ALARM)
        val handler = android.os.Handler(mainLooper)
        val runnable = object : Runnable {
            override fun run() {
                if (mediaPlayer?.isPlaying == true) {
                    audioManager.setStreamVolume(
                        android.media.AudioManager.STREAM_ALARM,
                        maxVolume,
                        0
                    )
                    handler.postDelayed(this, 2000)
                }
            }
        }
        handler.post(runnable)
    }
