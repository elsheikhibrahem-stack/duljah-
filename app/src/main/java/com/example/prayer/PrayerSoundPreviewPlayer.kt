package com.example.prayer

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PrayerSoundPreviewPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val _playingSoundId = MutableStateFlow<String?>(null)
    val playingSoundId: StateFlow<String?> = _playingSoundId.asStateFlow()

    fun togglePreview(soundId: String) {
        if (_playingSoundId.value == soundId) {
            stop()
            return
        }
        play(soundId)
    }

    fun play(soundId: String) {
        stop()
        val resId = PrayerSoundCatalog.resolveRawResId(soundId)
        try {
            val afd = context.resources.openRawResourceFd(resId)
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    _playingSoundId.value = null
                    releaseInternal()
                }
                setOnErrorListener { _, _, _ ->
                    _playingSoundId.value = null
                    releaseInternal()
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = player
            _playingSoundId.value = soundId
        } catch (_: Throwable) {
            _playingSoundId.value = null
            releaseInternal()
        }
    }

    fun stop() {
        _playingSoundId.value = null
        releaseInternal()
    }

    private fun releaseInternal() {
        runCatching {
            mediaPlayer?.let {
                if (it.isPlaying) it.stop()
                it.release()
            }
        }
        mediaPlayer = null
    }
}
