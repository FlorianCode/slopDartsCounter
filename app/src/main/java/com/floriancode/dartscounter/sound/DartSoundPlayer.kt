package com.floriancode.dartscounter.sound

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.floriancode.dartscounter.R

class DartSoundPlayer(context: Context) {
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    @Volatile
    private var loadedSoundId: Int? = null

    private var soundId: Int? = null

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0 && sampleId == soundId) {
                loadedSoundId = sampleId
            }
        }
        soundId = soundPool.load(context.applicationContext, R.raw.dart_hit, 1)
    }

    fun play() {
        val id = loadedSoundId ?: return
        soundPool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        loadedSoundId = null
        soundPool.release()
    }
}
