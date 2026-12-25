/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.playback.audio

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt

/**
 * On-device spatial audio virtualization for stereo (16-bit PCM) playback.
 *
 * Hybrid spatial strategy:
 *  - This processor widens the stereo image and adds a short interaural
 *    crossfeed so headphones perceive a larger, forward soundstage.
 *  - It never claims Dolby Atmos. Real Atmos passthrough is decided
 *    separately from the actual stream/codec and connected output; when that
 *    is not available this virtualization is what "Spatial Audio" means.
 *
 * Non-16-bit or non-stereo formats pass through bit-exact.
 */
@UnstableApi
class SpatialAudioProcessor : AudioProcessor {

    @Volatile
    var enabled: Boolean = false

    /** 0..1 strength of widening/crossfeed. */
    @Volatile
    var strength: Float = DEFAULT_STRENGTH

    private var sampleRate = 0
    private var channelCount = 0
    private var appliedStrength = 0f
    private var renderBuffer: ByteBuffer = EMPTY_BUFFER
    private var inputEnded = false
    private var crossfeedBuffer: FloatArray = FloatArray(0)
    private var crossfeedCapacity = 0
    private var crossfeedWrite = 0
    private var crossfeedDelaySamples = 0

    override fun configure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        val usable = inputAudioFormat.encoding == C.ENCODING_PCM_16BIT &&
            inputAudioFormat.channelCount == CHANNELS_STEREO &&
            inputAudioFormat.sampleRate > 0
        if (!usable) {
            sampleRate = 0
            channelCount = 0
            crossfeedBuffer = FloatArray(0)
            return inputAudioFormat
        }
        sampleRate = inputAudioFormat.sampleRate
        channelCount = inputAudioFormat.channelCount
        // ~0.4 ms interaural delay: enough to widen without smearing transients.
        crossfeedDelaySamples = ((sampleRate * 0.0004f).roundToInt()).coerceAtLeast(1)
        crossfeedCapacity = crossfeedDelaySamples + 1
        crossfeedBuffer = FloatArray(crossfeedCapacity * 2)
        crossfeedWrite = 0
        appliedStrength = 0f
        return inputAudioFormat
    }

    override fun isActive(): Boolean = sampleRate != 0 && channelCount == CHANNELS_STEREO

    override fun queueInput(inputBuffer: ByteBuffer) {
        if (!inputBuffer.hasRemaining()) {
            renderBuffer = EMPTY_BUFFER
            return
        }
        inputBuffer.order(ByteOrder.LITTLE_ENDIAN)
        val out = replaceOutputBuffer(inputBuffer.remaining())
        out.order(ByteOrder.LITTLE_ENDIAN)

        val target = if (enabled) strength.coerceIn(0f, 1f) else 0f
        if (target == 0f && appliedStrength == 0f) {
            out.put(inputBuffer)
            out.flip()
            return
        }

        val frames = inputBuffer.remaining() / 4
        val rampFactor = 1f / (sampleRate * 0.02f).coerceAtLeast(1f)

        repeat(frames) {
            appliedStrength += (target - appliedStrength) * 0.001f
            val l = inputBuffer.short.toFloat() / 32768f
            val r = inputBuffer.short.toFloat() / 32768f

            val mid = (l + r) * 0.5f
            val side = (l - r) * 0.5f
            val widenedSide = side * (1f + appliedStrength * 0.7f)

            val prevL = crossfeedBuffer[crossfeedWrite * 2]
            val prevR = crossfeedBuffer[crossfeedWrite * 2 + 1]
            crossfeedBuffer[crossfeedWrite * 2] = l
            crossfeedBuffer[crossfeedWrite * 2 + 1] = r
            crossfeedWrite = (crossfeedWrite + 1) % crossfeedCapacity

            // Crossfeed the delayed opposite channel slightly (-6 dB scaled by strength).
            val cf = appliedStrength * 0.24f
            val outL = (mid + widenedSide) * (1f - appliedStrength * 0.08f) + prevR * cf
            val outR = (mid - widenedSide) * (1f - appliedStrength * 0.08f) + prevL * cf

            out.putShort(clamp16(outL * 32768f))
            out.putShort(clamp16(outR * 32768f))
        }
        out.flip()
    }

    private fun clamp16(v: Float): Short = v.roundToInt().coerceIn(-32768, 32767).toShort()

    private fun replaceOutputBuffer(size: Int): ByteBuffer {
        if (renderBuffer.capacity() < size) {
            renderBuffer = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder())
        } else {
            renderBuffer.clear()
        }
        return renderBuffer
    }

    override fun queueEndOfStream() {
        renderBuffer = if (renderBuffer.hasRemaining()) {
            renderBuffer.flip()
            renderBuffer
        } else EMPTY_BUFFER
        inputEnded = true
    }

    override fun getOutput(): ByteBuffer {
        val out = renderBuffer
        renderBuffer = EMPTY_BUFFER
        return out
    }

    override fun isEnded(): Boolean = inputEnded && renderBuffer === EMPTY_BUFFER

    override fun flush() {
        renderBuffer = EMPTY_BUFFER
        inputEnded = false
        crossfeedBuffer.fill(0f)
        crossfeedWrite = 0
        appliedStrength = 0f
    }

    override fun reset() {
        flush()
        crossfeedBuffer = FloatArray(0)
        crossfeedCapacity = 0
        sampleRate = 0
        channelCount = 0
    }

    companion object {
        const val DEFAULT_STRENGTH = 0.45f
        private const val CHANNELS_STEREO = 2
        private val EMPTY_BUFFER: ByteBuffer = ByteBuffer.allocateDirect(0).order(ByteOrder.nativeOrder())
    }
}
