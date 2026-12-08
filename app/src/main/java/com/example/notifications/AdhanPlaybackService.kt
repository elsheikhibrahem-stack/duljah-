package com.example.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.prayer.PrayerSoundCatalog

class AdhanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlaybackAndSelf()
                return START_NOT_STICKY
            }
            else -> {
                val soundId = intent?.getStringExtra(EXTRA_SOUND_ID)
                    ?: PrayerSoundCatalog.DEFAULT_GENERAL_ADHAN_ID
                val title = intent?.getStringExtra(EXTRA_TITLE) ?: "حان وقت الصلاة"
                val body = intent?.getStringExtra(EXTRA_BODY) ?: "حيّ على الصلاة"
                val isShortAlert = intent?.getBooleanExtra(EXTRA_IS_SHORT_ALERT, false) ?: false

                val notification = buildOngoingNotification(title, body, isShortAlert)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }

                startMediaPlayback(soundId, isShortAlert)
                return START_NOT_STICKY
            }
        }
    }

    private fun startMediaPlayback(soundId: String, isShortAlert: Boolean) {
        releasePlaybackResources()

        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "duljah:adhan_playback")?.apply {
            setReferenceCounted(false)
            acquire(if (isShortAlert) 30_000L else 5 * 60_000L)
        }

        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        audioManager = am
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(if (isShortAlert) AudioAttributes.USAGE_NOTIFICATION_EVENT else AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        if (am != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(audioAttrs)
                    .setOnAudioFocusChangeListener { change ->
                        if (change == AudioManager.AUDIOFOCUS_LOSS) {
                            stopPlaybackAndSelf()
                        }
                    }
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    null,
                    AudioManager.STREAM_ALARM,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK,
                )
            }
        }

        val resId = PrayerSoundCatalog.resolveRawResId(soundId)
        try {
            val afd = resources.openRawResourceFd(resId)
            val player = MediaPlayer().apply {
                setAudioAttributes(audioAttrs)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    stopPlaybackAndSelf()
                }
                setOnErrorListener { _, _, _ ->
                    stopPlaybackAndSelf()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
        } catch (_: Throwable) {
            stopPlaybackAndSelf()
        }
    }

    private fun buildOngoingNotification(
        title: String,
        body: String,
        isShortAlert: Boolean,
    ): Notification {
        ensurePlaybackChannel(this)

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            NOTIFICATION_ID + 1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val largeLogo = runCatching {
            BitmapFactory.decodeResource(resources, R.drawable.ic_duljah_logo)
        }.getOrNull()

        return NotificationCompat.Builder(this, PLAYBACK_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_duljah)
            .apply {
                if (largeLogo != null) {
                    setLargeIcon(largeLogo)
                }
            }
            .setColor(0xFFC8A45D.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(!isShortAlert)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(
                0,
                if (isShortAlert) "إيقاف التنبيه" else "إيقاف الأذان",
                stopPendingIntent,
            )
            .build()
    }

    private fun stopPlaybackAndSelf() {
        releasePlaybackResources()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    private fun releasePlaybackResources() {
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null

        val am = audioManager
        if (am != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
        audioFocusRequest = null

        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    override fun onDestroy() {
        releasePlaybackResources()
        super.onDestroy()
    }

    companion object {
        const val PLAYBACK_CHANNEL_ID = "duljah_adhan_playback"
        const val NOTIFICATION_ID = 3001
        const val ACTION_PLAY = "com.example.notifications.ACTION_PLAY_ADHAN"
        const val ACTION_STOP = "com.example.notifications.ACTION_STOP_ADHAN"
        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_IS_SHORT_ALERT = "extra_is_short_alert"

        fun ensurePlaybackChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (manager.getNotificationChannel(PLAYBACK_CHANNEL_ID) == null) {
                    val channel = NotificationChannel(
                        PLAYBACK_CHANNEL_ID,
                        context.getString(R.string.adhan_channel_name),
                        NotificationManager.IMPORTANCE_HIGH,
                    ).apply {
                        description = context.getString(R.string.adhan_channel_desc)
                        setSound(null, null)
                        enableVibration(true)
                    }
                    manager.createNotificationChannel(channel)
                }
            }
        }

        fun startPlayback(
            context: Context,
            soundId: String,
            title: String,
            body: String,
            isShortAlert: Boolean,
        ): Boolean {
            ensurePlaybackChannel(context)
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_SOUND_ID, soundId)
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_BODY, body)
                putExtra(EXTRA_IS_SHORT_ALERT, isShortAlert)
            }
            return try {
                ContextCompat.startForegroundService(context, intent)
                true
            } catch (_: Throwable) {
                false
            }
        }

        fun stopPlayback(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
