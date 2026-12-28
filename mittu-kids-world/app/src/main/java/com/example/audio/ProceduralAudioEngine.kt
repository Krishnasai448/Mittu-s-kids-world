package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class MelodyTrack(val id: String, val bpm: Int, val notes: List<Pair<Int, Float>>) {
    // Pair(MIDI note or 0 for rest, beats). All original gentle kids compositions except marked public-domain rhymes.
    WELCOME(
        "welcome", 132,
        listOf(60 to 0.5f, 64 to 0.5f, 67 to 0.5f, 72 to 1f, 71 to 0.5f, 72 to 0.5f, 76 to 1.5f)
    ),
    HOME_THEME(
        "home_theme", 108,
        listOf(
            60 to 1f, 64 to 1f, 67 to 1f, 64 to 1f,
            65 to 1f, 69 to 1f, 67 to 2f,
            64 to 1f, 67 to 1f, 72 to 1f, 69 to 1f,
            67 to 1f, 65 to 1f, 64 to 2f, 0 to 1f
        )
    ),
    ABC_SONG(
        "abc_song", 116,
        listOf(
            60 to 1f, 60 to 1f, 67 to 1f, 67 to 1f, 69 to 1f, 69 to 1f, 67 to 2f,
            65 to 1f, 65 to 1f, 64 to 1f, 64 to 1f, 62 to 0.5f, 62 to 0.5f, 62 to 0.5f, 62 to 0.5f, 60 to 2f,
            67 to 1f, 67 to 1f, 65 to 2f, 64 to 1f, 64 to 1f, 62 to 2f,
            67 to 1f, 67 to 1f, 65 to 2f, 64 to 1f, 64 to 1f, 62 to 2f,
            60 to 1f, 60 to 1f, 67 to 1f, 67 to 1f, 69 to 1f, 69 to 1f, 67 to 2f,
            65 to 1f, 65 to 1f, 64 to 1f, 64 to 1f, 62 to 1f, 62 to 1f, 60 to 2f
        )
    ),
    COUNTING_SONG(
        "counting_song", 124,
        listOf(
            60 to 0.5f, 62 to 0.5f, 64 to 1f, 60 to 1f,
            62 to 0.5f, 64 to 0.5f, 65 to 1f, 62 to 1f,
            64 to 0.5f, 65 to 0.5f, 67 to 1f, 69 to 1f,
            72 to 1f, 67 to 1f, 64 to 1f, 60 to 2f
        )
    ),
    ANIMAL_SAFARI(
        "animal_safari", 126,
        listOf(
            67 to 0.5f, 67 to 0.5f, 69 to 1f, 67 to 1f,
            64 to 0.5f, 64 to 0.5f, 67 to 1f, 64 to 1f,
            60 to 0.5f, 64 to 0.5f, 67 to 1f, 72 to 1f,
            69 to 0.5f, 67 to 0.5f, 64 to 1f, 60 to 2f
        )
    ),
    SHAPES_COLOURS(
        "shapes_colours", 118,
        listOf(
            64 to 1f, 67 to 0.5f, 69 to 0.5f, 72 to 1.5f, 69 to 0.5f,
            67 to 1f, 64 to 1f, 62 to 2f,
            65 to 1f, 69 to 0.5f, 71 to 0.5f, 72 to 1.5f, 67 to 0.5f,
            64 to 1f, 62 to 1f, 60 to 2f
        )
    ),
    GOOD_HABITS(
        "good_habits", 122,
        listOf(
            60 to 0.5f, 64 to 0.5f, 67 to 1f, 67 to 0.5f, 69 to 0.5f, 67 to 1f,
            65 to 0.5f, 64 to 0.5f, 62 to 1f, 64 to 1f, 60 to 1f,
            67 to 0.5f, 69 to 0.5f, 72 to 1f, 69 to 1f, 67 to 1f,
            64 to 0.5f, 62 to 0.5f, 60 to 2f
        )
    ),
    STORY_HARP(
        "story_harp", 86,
        listOf(
            60 to 1f, 64 to 1f, 67 to 1f, 72 to 2f,
            69 to 1f, 65 to 1f, 64 to 1f, 67 to 2f,
            62 to 1f, 65 to 1f, 69 to 1f, 71 to 2f,
            67 to 1f, 64 to 1f, 62 to 1f, 60 to 2f, 0 to 1f
        )
    ),
    CELEBRATION(
        "celebration", 142,
        listOf(60 to 0.5f, 64 to 0.5f, 67 to 0.5f, 72 to 0.5f, 76 to 1f, 72 to 0.5f, 76 to 1.5f)
    ),
    GOODBYE(
        "goodbye", 96,
        listOf(72 to 1f, 69 to 1f, 67 to 1f, 64 to 1f, 65 to 1f, 64 to 1f, 62 to 1f, 60 to 2f)
    ),
    // Traditional public-domain melody: Twinkle Twinkle Little Star
    TWINKLE(
        "twinkle", 104,
        listOf(
            60 to 1f, 60 to 1f, 67 to 1f, 67 to 1f, 69 to 1f, 69 to 1f, 67 to 2f,
            65 to 1f, 65 to 1f, 64 to 1f, 64 to 1f, 62 to 1f, 62 to 1f, 60 to 2f,
            67 to 1f, 67 to 1f, 65 to 1f, 65 to 1f, 64 to 1f, 64 to 1f, 62 to 2f,
            67 to 1f, 67 to 1f, 65 to 1f, 65 to 1f, 64 to 1f, 64 to 1f, 62 to 2f,
            60 to 1f, 60 to 1f, 67 to 1f, 67 to 1f, 69 to 1f, 69 to 1f, 67 to 2f,
            65 to 1f, 65 to 1f, 64 to 1f, 64 to 1f, 62 to 1f, 62 to 1f, 60 to 2f
        )
    ),
    // Gentle moon-rhyme lullaby arrangements for Telugu/Tamil/Hindi traditional verses (original music-box arrangement)
    MOON_LULLABY(
        "moon_lullaby", 98,
        listOf(
            62 to 1f, 65 to 1f, 69 to 1.5f, 67 to 0.5f,
            65 to 1f, 64 to 1f, 62 to 2f,
            64 to 1f, 67 to 1f, 70 to 1.5f, 69 to 0.5f,
            67 to 1f, 65 to 1f, 64 to 2f,
            62 to 1f, 65 to 1f, 69 to 1f, 72 to 1f,
            69 to 1f, 67 to 1f, 62 to 2f
        )
    ),
    ROW_BOAT(
        "row_boat", 112,
        listOf(
            60 to 1.5f, 60 to 1.5f, 60 to 1f, 62 to 0.5f, 64 to 1.5f,
            64 to 1f, 62 to 0.5f, 64 to 1f, 65 to 0.5f, 67 to 2.5f,
            72 to 0.5f, 72 to 0.5f, 72 to 0.5f, 67 to 0.5f, 67 to 0.5f, 67 to 0.5f,
            64 to 0.5f, 64 to 0.5f, 64 to 0.5f, 60 to 0.5f, 60 to 0.5f, 60 to 0.5f,
            67 to 1f, 65 to 0.5f, 64 to 1f, 62 to 0.5f, 60 to 2.5f
        )
    )
}

enum class SoundEffect {
    TAP, CORRECT, WRONG, STAR, UNLOCK, WATER, RAIN, BIRD, DUCK, CAT, DOG, COW, ELEPHANT, LION, FROG, BEE
}

class ProceduralAudioEngine(private val context: Context) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    @Volatile
    var musicVolume: Float = 0.5f
    @Volatile
    var sfxVolume: Float = 0.7f
    @Volatile
    var isPausedByLifecycle: Boolean = false

    private var musicJob: Job? = null
    private var activeMusicTrack: AudioTrack? = null
    private var currentMelodyId: String? = null
    private var onMelodyBeat: ((Int, Int) -> Unit)? = null
    private var onMelodyEnded: (() -> Unit)? = null
    private var focusRequest: AudioFocusRequest? = null

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> stopMusic()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                activeMusicTrack?.setVolume((musicVolume * 0.25f).coerceIn(0f, 1f))
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                activeMusicTrack?.setVolume(musicVolume.coerceIn(0f, 1f))
            }
        }
    }

    private fun requestFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(focusListener)
                .build().also { focusRequest = it }
            audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusListener)
        }
    }

    fun playMelody(
        track: MelodyTrack,
        repeatCount: Int = 1,
        onProgress: ((noteIndex: Int, totalNotes: Int) -> Unit)? = null,
        onFinished: (() -> Unit)? = null
    ) {
        stopMusic()
        if (musicVolume <= 0.01f || isPausedByLifecycle) {
            onFinished?.invoke()
            return
        }
        requestFocus()
        currentMelodyId = track.id
        onMelodyBeat = onProgress
        onMelodyEnded = onFinished

        musicJob = scope.launch {
            val samples = synthesizeMelody(track, musicVolume.coerceIn(0f, 1f))
            val beatMs = 60000L / track.bpm
            val totalBeats = track.notes.sumOf { it.second.toDouble() }.toFloat()

            repeat(repeatCount.coerceAtMost(3)) { // Safe cap: never endless loops
                if (!isActive || isPausedByLifecycle || musicVolume <= 0.01f) return@launch
                playPcmBuffer(samples, isMusic = true)
                var elapsedBeats = 0f
                track.notes.forEachIndexed { idx, (_, beats) ->
                    if (!isActive) return@launch
                    onMelodyBeat?.invoke(idx, track.notes.size)
                    elapsedBeats += beats
                    if (elapsedBeats <= totalBeats) {
                        kotlinx.coroutines.delay((beats * beatMs).toLong().coerceAtLeast(80L))
                    }
                }
            }
            if (isActive) {
                currentMelodyId = null
                onMelodyEnded?.invoke()
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        currentMelodyId = null
        runCatching {
            activeMusicTrack?.stop()
            activeMusicTrack?.release()
        }
        activeMusicTrack = null
        abandonFocus()
    }

    fun updateLiveMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        if (musicVolume <= 0.01f) {
            stopMusic()
        } else {
            runCatching { activeMusicTrack?.setVolume(musicVolume) }
        }
    }

    fun playSfx(effect: SoundEffect) {
        val vol = sfxVolume.coerceIn(0f, 1f)
        if (vol <= 0.01f || isPausedByLifecycle) return
        scope.launch {
            val pcm = synthesizeSfx(effect, vol)
            playPcmBuffer(pcm, isMusic = false)
        }
    }

    private fun playPcmBuffer(samples: ShortArray, isMusic: Boolean) {
        if (samples.isEmpty()) return
        val byteSize = samples.size * 2
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (isMusic) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_GAME)
                        .setContentType(if (isMusic) AudioAttributes.CONTENT_TYPE_MUSIC else AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize.coerceAtLeast(AudioTrack.getMinBufferSize(
                    sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
                )))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        if (isMusic) {
            activeMusicTrack = track
        }
        runCatching {
            track.write(samples, 0, samples.size)
            track.play()
        }
        if (!isMusic) {
            scope.launch {
                val durationMs = (samples.size * 1000L / sampleRate) + 120L
                kotlinx.coroutines.delay(durationMs)
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun midiToFreq(midi: Int): Double = 440.0 * Math.pow(2.0, (midi - 69) / 12.0)

    private fun synthesizeMelody(track: MelodyTrack, volume: Float): ShortArray {
        val beatSeconds = 60.0 / track.bpm
        val chunks = track.notes.map { (midi, beats) ->
            val len = (beats * beatSeconds * sampleRate).toInt().coerceAtLeast(1)
            val buf = ShortArray(len)
            if (midi > 0) {
                val freq = midiToFreq(midi)
                for (i in 0 until len) {
                    val t = i.toDouble() / sampleRate
                    val attack = (i / (sampleRate * 0.015)).coerceAtMost(1.0)
                    val decay = exp(-2.4 * t / (beats * beatSeconds).coerceAtLeast(0.15))
                    val fundamental = sin(2.0 * PI * freq * t)
                    val harmonic = 0.28 * sin(2.0 * PI * (freq * 2.0) * t)
                    val sample = (fundamental + harmonic) * attack * decay * volume * 0.48
                    buf[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            buf
        }
        val total = chunks.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(result, offset)
            offset += chunk.size
        }
        return result
    }

    private fun synthesizeSfx(effect: SoundEffect, volume: Float): ShortArray {
        return when (effect) {
            SoundEffect.TAP -> toneSweep(520.0, 740.0, 0.075, volume * 0.35f)
            SoundEffect.CORRECT -> join(
                tone(523.25, 0.11, volume * 0.45f),
                tone(659.25, 0.11, volume * 0.45f),
                tone(783.99, 0.22, volume * 0.50f)
            )
            SoundEffect.WRONG -> join(
                toneSweep(300.0, 220.0, 0.16, volume * 0.35f),
                toneSweep(220.0, 180.0, 0.18, volume * 0.30f)
            )
            SoundEffect.STAR -> join(
                tone(784.0, 0.08, volume * 0.45f),
                tone(987.7, 0.08, volume * 0.45f),
                tone(1174.6, 0.09, volume * 0.45f),
                tone(1568.0, 0.24, volume * 0.48f)
            )
            SoundEffect.UNLOCK -> join(
                tone(523.25, 0.10, volume * 0.5f),
                tone(659.25, 0.10, volume * 0.5f),
                tone(783.99, 0.10, volume * 0.5f),
                tone(1046.5, 0.30, volume * 0.55f)
            )
            SoundEffect.WATER -> join(
                toneSweep(400.0, 920.0, 0.09, volume * 0.35f),
                toneSweep(550.0, 1100.0, 0.09, volume * 0.35f),
                toneSweep(650.0, 1280.0, 0.11, volume * 0.35f)
            )
            SoundEffect.RAIN -> softNoise(0.55, volume * 0.22f)
            SoundEffect.BIRD -> join(
                toneSweep(1800.0, 2850.0, 0.09, volume * 0.40f),
                toneSweep(2600.0, 1900.0, 0.07, volume * 0.35f),
                toneSweep(1900.0, 3100.0, 0.11, volume * 0.40f)
            )
            SoundEffect.DUCK -> join(
                toneSweep(620.0, 380.0, 0.14, volume * 0.42f, buzzy = true),
                silence(0.05),
                toneSweep(590.0, 360.0, 0.16, volume * 0.42f, buzzy = true)
            )
            SoundEffect.CAT -> toneSweep(760.0, 480.0, 0.42, volume * 0.40f)
            SoundEffect.DOG -> join(
                toneSweep(340.0, 200.0, 0.14, volume * 0.48f, buzzy = true),
                silence(0.07),
                toneSweep(360.0, 190.0, 0.14, volume * 0.48f, buzzy = true)
            )
            SoundEffect.COW -> toneSweep(190.0, 145.0, 0.65, volume * 0.46f, buzzy = true)
            SoundEffect.ELEPHANT -> join(
                toneSweep(320.0, 740.0, 0.28, volume * 0.45f, buzzy = true),
                toneSweep(740.0, 410.0, 0.35, volume * 0.42f, buzzy = true)
            )
            SoundEffect.LION -> toneSweep(220.0, 105.0, 0.65, volume * 0.48f, buzzy = true)
            SoundEffect.FROG -> join(
                toneSweep(240.0, 175.0, 0.15, volume * 0.42f, buzzy = true),
                silence(0.08),
                toneSweep(260.0, 180.0, 0.17, volume * 0.42f, buzzy = true)
            )
            SoundEffect.BEE -> tone(235.0, 0.50, volume * 0.30f, buzzy = true)
        }
    }

    private fun tone(freq: Double, durationSec: Double, volume: Float, buzzy: Boolean = false): ShortArray =
        toneSweep(freq, freq, durationSec, volume, buzzy)

    private fun toneSweep(
        startFreq: Double,
        endFreq: Double,
        durationSec: Double,
        volume: Float,
        buzzy: Boolean = false
    ): ShortArray {
        val len = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = ShortArray(len)
        var phase = 0.0
        for (i in 0 until len) {
            val progress = i.toDouble() / len
            val freq = startFreq + (endFreq - startFreq) * progress
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * progress).coerceAtLeast(0.0)
            val wave = if (buzzy) {
                (sin(phase) + 0.45 * sin(2 * phase) + 0.25 * sin(3 * phase)) * 0.65
            } else {
                sin(phase) + 0.18 * sin(2 * phase)
            }
            val sample = wave * env * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun softNoise(durationSec: Double, volume: Float): ShortArray {
        val len = (durationSec * sampleRate).toInt().coerceAtLeast(1)
        val out = ShortArray(len)
        var prev = 0.0
        for (i in 0 until len) {
            val white = Random.nextDouble(-1.0, 1.0)
            prev = prev * 0.85 + white * 0.15
            val env = sin(PI * i / len).coerceAtLeast(0.0)
            out[i] = (prev * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun silence(durationSec: Double): ShortArray =
        ShortArray((durationSec * sampleRate).toInt().coerceAtLeast(1))

    private fun join(vararg arrays: ShortArray): ShortArray {
        val total = arrays.sumOf { it.size }
        val result = ShortArray(total)
        var offset = 0
        for (arr in arrays) {
            arr.copyInto(result, offset)
            offset += arr.size
        }
        return result
    }

    fun release() {
        stopMusic()
    }
}
