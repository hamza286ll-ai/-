package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.R
import com.example.data.AnimalType
import kotlin.random.Random

class FarmSoundManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("souq_audio", Context.MODE_PRIVATE)

    @Volatile
    var isEnabled: Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        private set

    private val loadedIds = mutableSetOf<Int>()

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
        .apply {
            setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0) {
                    synchronized(loadedIds) { loadedIds.add(sampleId) }
                }
            }
        }

    private val sheepId = soundPool.load(context.applicationContext, R.raw.sfx_sheep, 1)
    private val goatId = soundPool.load(context.applicationContext, R.raw.sfx_goat, 1)
    private val cowId = soundPool.load(context.applicationContext, R.raw.sfx_cow, 1)
    private val camelId = soundPool.load(context.applicationContext, R.raw.sfx_camel, 1)
    private val birdIds = listOf(
        soundPool.load(context.applicationContext, R.raw.sfx_bird_1, 1),
        soundPool.load(context.applicationContext, R.raw.sfx_bird_2, 1)
    )

    fun toggleEnabled(): Boolean {
        isEnabled = !isEnabled
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, isEnabled).apply()
        if (!isEnabled) {
            soundPool.autoPause()
        } else {
            soundPool.autoResume()
        }
        return isEnabled
    }

    fun playAnimal(type: AnimalType, volume: Float = 0.65f) {
        if (!isEnabled) return
        val id = when (type) {
            AnimalType.SHEEP -> sheepId
            AnimalType.GOAT -> goatId
            AnimalType.COW -> cowId
            AnimalType.CAMEL -> camelId
            AnimalType.CHICKEN -> birdIds.first()
            AnimalType.DUCK -> birdIds.last()
            AnimalType.RABBIT -> birdIds.first()
        }
        val basePitch = when (type) {
            AnimalType.CHICKEN -> 1.15f
            AnimalType.DUCK -> 0.88f
            AnimalType.RABBIT -> 1.32f
            else -> 1.0f
        }
        val pitch = basePitch + (Random.nextFloat() * 0.06f - 0.03f)
        playLoaded(id, if (type == AnimalType.RABBIT) volume * 0.45f else volume, pitch)
    }

    fun playBird(volume: Float = 0.30f) {
        if (!isEnabled) return
        val id = birdIds.random()
        val pitch = 0.98f + Random.nextFloat() * 0.04f
        playLoaded(id, volume, pitch)
    }

    private fun playLoaded(id: Int, volume: Float, pitch: Float) {
        val ready = synchronized(loadedIds) { loadedIds.contains(id) }
        if (!ready) return
        val clamped = volume.coerceIn(0f, 1f)
        runCatching {
            soundPool.play(id, clamped, clamped, 1, 0, pitch)
        }
    }

    fun pause() {
        runCatching { soundPool.autoPause() }
    }

    fun resume() {
        if (isEnabled) {
            runCatching { soundPool.autoResume() }
        }
    }

    fun release() {
        runCatching { soundPool.release() }
    }

    companion object {
        private const val KEY_SOUND_ENABLED = "sound_enabled"
    }
}
