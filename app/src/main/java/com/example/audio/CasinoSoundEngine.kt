package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Procedural low-latency casino sound synthesizer using PCM AudioTrack MODE_STATIC buffers.
 * Synthesizes realistic mechanical reel ticks, lock-in thuds, lever pull, tension shimmer,
 * payout chimes, coin cascades, and jackpot fanfares with zero external audio files.
 */
class CasinoSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 44100

    @Volatile
    private var enabled: Boolean = true

    @Volatile
    private var prepared: Boolean = false

    private var leverPcm: ShortArray = ShortArray(0)
    private var tickPcm: ShortArray = ShortArray(0)
    private var uiClickPcm: ShortArray = ShortArray(0)
    private var teasePcm: ShortArray = ShortArray(0)
    private var winChimePcm: ShortArray = ShortArray(0)
    private var coinCascadePcm: ShortArray = ShortArray(0)
    private var jackpotFanfarePcm: ShortArray = ShortArray(0)
    private var reelStopPcms: List<ShortArray> = emptyList()

    private val activeTracks = mutableListOf<AudioTrack>()

    init {
        scope.launch {
            runCatching {
                leverPcm = synthesizeLeverPull()
                tickPcm = synthesizeReelTick()
                uiClickPcm = synthesizeUiClick()
                teasePcm = synthesizeTeasePulse()
                winChimePcm = synthesizeWinChime()
                coinCascadePcm = synthesizeCoinCascade()
                jackpotFanfarePcm = synthesizeJackpotFanfare()
                reelStopPcms = (0..4).map { idx -> synthesizeReelStop(idx) }
                prepared = true
            }
        }
    }

    fun setEnabled(isEnabled: Boolean) {
        enabled = isEnabled
    }

    fun playUiClick() {
        if (!enabled || !prepared) return
        playBuffer(uiClickPcm, volume = 0.45f)
    }

    fun playLeverPull() {
        if (!enabled || !prepared) return
        playBuffer(leverPcm, volume = 0.75f)
    }

    fun playReelTick() {
        if (!enabled || !prepared) return
        playBuffer(tickPcm, volume = 0.30f)
    }

    fun playReelStop(reelIndex: Int) {
        if (!enabled || !prepared) return
        val buf = reelStopPcms.getOrNull(reelIndex.coerceIn(0, 4)) ?: return
        playBuffer(buf, volume = 0.80f)
    }

    fun playTeasePulse() {
        if (!enabled || !prepared) return
        playBuffer(teasePcm, volume = 0.65f)
    }

    fun playWinChime() {
        if (!enabled || !prepared) return
        playBuffer(winChimePcm, volume = 0.85f)
    }

    fun playCoinCascade() {
        if (!enabled || !prepared) return
        playBuffer(coinCascadePcm, volume = 0.90f)
    }

    fun playJackpotFanfare() {
        if (!enabled || !prepared) return
        playBuffer(jackpotFanfarePcm, volume = 0.95f)
    }

    private fun playBuffer(pcm: ShortArray, volume: Float) {
        if (pcm.isEmpty()) return
        scope.launch {
            runCatching {
                val byteCount = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteCount)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.setVolume(volume)
                synchronized(activeTracks) {
                    pruneFinishedTracks()
                    activeTracks.add(track)
                }
                track.play()
            }
        }
    }

    private fun pruneFinishedTracks() {
        val iterator = activeTracks.iterator()
        while (iterator.hasNext()) {
            val t = iterator.next()
            if (t.playState != AudioTrack.PLAYSTATE_PLAYING) {
                runCatching { t.release() }
                iterator.remove()
            }
        }
    }

    fun release() {
        synchronized(activeTracks) {
            activeTracks.forEach { runCatching { it.stop(); it.release() } }
            activeTracks.clear()
        }
        scope.cancel()
    }

    private fun synthesizeUiClick(): ShortArray {
        val durSec = 0.035
        val n = (sampleRate * durSec).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 140.0)
            val s = sin(2.0 * PI * 1450.0 * t) * 0.55 + sin(2.0 * PI * 2800.0 * t) * 0.25
            (s * env * 22000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeReelTick(): ShortArray {
        val durSec = 0.028
        val n = (sampleRate * durSec).toInt()
        val rng = Random(42)
        return ShortArray(n) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 190.0)
            val body = sin(2.0 * PI * 620.0 * t) * 0.6 + sin(2.0 * PI * 1280.0 * t) * 0.3
            val noise = (rng.nextDouble() * 2.0 - 1.0) * 0.25
            ((body + noise) * env * 18000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeLeverPull(): ShortArray {
        val durSec = 0.24
        val n = (sampleRate * durSec).toInt()
        val rng = Random(7)
        return ShortArray(n) { i ->
            val t = i.toDouble() / sampleRate
            // Initial latch snap + rising mechanical servo/spring sweep
            val clickEnv = exp(-t * 110.0)
            val click = sin(2.0 * PI * 880.0 * t) * clickEnv * 0.65
            val sweepFreq = 180.0 + t * 1400.0
            val sweepEnv = sin(PI * (t / durSec)).coerceAtLeast(0.0)
            val sweep = (sin(2.0 * PI * sweepFreq * t) * 0.45 + (rng.nextDouble() * 2 - 1) * 0.12) * sweepEnv
            ((click + sweep) * 24000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeReelStop(reelIndex: Int): ShortArray {
        val durSec = 0.14
        val n = (sampleRate * durSec).toInt()
        // Ascending pitch for each reel 1..5 to build casino tension
        val chimeFreq = 392.0 * (1.0 + reelIndex * 0.12)
        val thudStartFreq = 135.0
        return ShortArray(n) { i ->
            val t = i.toDouble() / sampleRate
            val thudEnv = exp(-t * 42.0)
            val thudFreq = thudStartFreq * exp(-t * 12.0)
            val thud = sin(2.0 * PI * thudFreq * t) * thudEnv * 0.80

            val pingEnv = exp(-t * 24.0)
            val ping = (sin(2.0 * PI * chimeFreq * t) + 0.35 * sin(2.0 * PI * chimeFreq * 2.0 * t)) * pingEnv * 0.32

            ((thud + ping) * 26000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeTeasePulse(): ShortArray {
        val durSec = 0.75
        val n = (sampleRate * durSec).toInt()
        return ShortArray(n) { i ->
            val t = i.toDouble() / sampleRate
            val progress = t / durSec
            val freq = 330.0 + progress * 440.0
            val tremolo = 0.55 + 0.45 * sin(2.0 * PI * (6.0 + progress * 10.0) * t)
            val env = sin(PI * progress).coerceAtLeast(0.0)
            val tone = sin(2.0 * PI * freq * t) * 0.6 + sin(2.0 * PI * freq * 1.5 * t) * 0.3
            (tone * tremolo * env * 20000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun synthesizeWinChime(): ShortArray {
        // C5 - E5 - G5 - B5 - D6 sparkling major-9th arpeggio
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1174.66)
        val durSec = 0.75
        val n = (sampleRate * durSec).toInt()
        val out = ShortArray(n)
        val noteSpacing = 0.085
        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            var mix = 0.0
            for (idx in notes.indices) {
                val localT = t - idx * noteSpacing
                if (localT >= 0.0) {
                    val env = exp(-localT * 6.5)
                    val f = notes[idx]
                    mix += (sin(2.0 * PI * f * localT) + 0.35 * sin(2.0 * PI * f * 2.0 * localT)) * env * 0.28
                }
            }
            out[i] = (mix * 25000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthesizeCoinCascade(): ShortArray {
        val durSec = 1.25
        val n = (sampleRate * durSec).toInt()
        val out = ShortArray(n)
        val rng = Random(99)
        // Generate 16 shimmering coin clinks + warm fanfare chord underneath
        val clinkTimes = DoubleArray(16) { it * 0.065 }
        val clinkFreqs = DoubleArray(16) { 2100.0 + rng.nextDouble() * 1400.0 }
        val chord = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)

        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            var mix = 0.0
            for (f in chord) {
                val chordEnv = exp(-t * 2.4)
                mix += sin(2.0 * PI * f * t) * chordEnv * 0.16
            }
            for (c in clinkTimes.indices) {
                val lt = t - clinkTimes[c]
                if (lt >= 0.0) {
                    val env = exp(-lt * 34.0)
                    val cf = clinkFreqs[c]
                    mix += (sin(2.0 * PI * cf * lt) + 0.5 * sin(2.0 * PI * cf * 1.47 * lt)) * env * 0.24
                }
            }
            out[i] = (mix * 26000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }

    private fun synthesizeJackpotFanfare(): ShortArray {
        val durSec = 1.9
        val n = (sampleRate * durSec).toInt()
        val out = ShortArray(n)
        val fanfareNotes = listOf(
            0.00 to 523.25,
            0.12 to 659.25,
            0.24 to 783.99,
            0.36 to 1046.50,
            0.52 to 783.99,
            0.66 to 1046.50,
            0.84 to 1318.51,
            1.02 to 1567.98
        )
        val rng = Random(777)
        val coinTimes = DoubleArray(24) { 0.3 + it * 0.06 }
        val coinFreqs = DoubleArray(24) { 2300.0 + rng.nextDouble() * 1700.0 }

        for (i in 0 until n) {
            val t = i.toDouble() / sampleRate
            var mix = 0.0
            for ((start, freq) in fanfareNotes) {
                val lt = t - start
                if (lt >= 0.0) {
                    val env = exp(-lt * 3.8)
                    mix += (sin(2.0 * PI * freq * lt) * 0.55 +
                        sin(2.0 * PI * freq * 2.0 * lt) * 0.25 +
                        sin(2.0 * PI * freq * 0.5 * lt) * 0.20) * env * 0.24
                }
            }
            for (c in coinTimes.indices) {
                val lt = t - coinTimes[c]
                if (lt >= 0.0) {
                    val env = exp(-lt * 30.0)
                    val cf = coinFreqs[c]
                    mix += (sin(2.0 * PI * cf * lt) + 0.4 * sin(2.0 * PI * cf * 1.53 * lt)) * env * 0.18
                }
            }
            out[i] = (mix * 28000.0).toInt().coerceIn(-32767, 32767).toShort()
        }
        return out
    }
}
