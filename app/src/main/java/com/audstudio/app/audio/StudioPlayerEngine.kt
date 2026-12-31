package com.audstudio.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.provider.OpenableColumns
import com.audstudio.app.dsp.AudStudioDspEngine
import com.audstudio.app.dsp.DemoTrackGenerator
import com.audstudio.app.model.DspSettings
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * Built-in high-precision Studio PCM Audio Player.
 * Decodes local audio files (MP3, FLAC, WAV, AAC, M4A, OGG) via MediaCodec
 * OR renders the built-in Studio Reference Demo Track, routing every sample
 * through AudStudioDspEngine so users hear the full micro-detail & surround
 * DSP pipeline identically on every Android device.
 */
class StudioPlayerEngine(
    private val context: Context,
    val dspEngine: AudStudioDspEngine = AudStudioDspEngine(48000f),
    private val onStateChanged: () -> Unit = {}
) {
    private val demoGenerator = DemoTrackGenerator(48000, 16)
    @Volatile private var settings = DspSettings()

    @Volatile var isPlaying: Boolean = false; private set
    @Volatile var isDemoTrack: Boolean = true; private set
    @Volatile var trackTitle: String = "Studio Reference Track"; private set
    @Volatile var trackSubtitle: String = "Built-in PCM · Layered Micro-Detail Demo"; private set
    @Volatile var durationMs: Long = demoGenerator.durationMs(); private set
    @Volatile var sampleRateHz: Int = 48000; private set
    @Volatile var errorMessage: String? = null; private set

    private val positionMsAtomic = AtomicLong(0L)
    private val seekTargetMs = AtomicLong(-1L)
    private val shouldRun = AtomicBoolean(false)
    private var selectedUri: Uri? = null
    private var playbackThread: Thread? = null

    fun currentPositionMs(): Long = positionMsAtomic.get()

    fun updateSettings(newSettings: DspSettings) {
        settings = newSettings
        dspEngine.reconfigure(sampleRateHz.toFloat(), newSettings)
    }

    fun playDemo() {
        stopPlaybackThread()
        isDemoTrack = true
        selectedUri = null
        sampleRateHz = demoGenerator.sampleRate
        trackTitle = "Studio Reference Track"
        trackSubtitle = "Built-in PCM · Layered Micro-Detail Demo"
        durationMs = demoGenerator.durationMs()
        positionMsAtomic.set(0L)
        demoGenerator.seekToMs(0L)
        errorMessage = null
        dspEngine.resetState()
        dspEngine.reconfigure(sampleRateHz.toFloat(), settings)
        startPlaybackThread()
    }

    fun loadAndPlayUri(uri: Uri) {
        stopPlaybackThread()
        selectedUri = uri
        isDemoTrack = false
        errorMessage = null

        val name = queryDisplayName(uri) ?: "Local Audio Track"
        trackTitle = name.substringBeforeLast('.')
        trackSubtitle = "Local File · Real-time Float DSP"
        positionMsAtomic.set(0L)
        dspEngine.resetState()
        startPlaybackThread()
    }

    fun togglePlayPause() {
        if (isPlaying) {
            pause()
        } else {
            resume()
        }
    }

    fun pause() {
        isPlaying = false
        shouldRun.set(false)
        playbackThread?.interrupt()
        onStateChanged()
    }

    fun resume() {
        if (isPlaying) return
        startPlaybackThread()
    }

    fun seekTo(ms: Long) {
        val clamped = ms.coerceIn(0L, durationMs.coerceAtLeast(1L))
        seekTargetMs.set(clamped)
        positionMsAtomic.set(clamped)
        if (isDemoTrack) {
            demoGenerator.seekToMs(clamped)
        }
        onStateChanged()
    }

    fun release() {
        stopPlaybackThread()
    }

    private fun startPlaybackThread() {
        stopPlaybackThread()
        shouldRun.set(true)
        isPlaying = true
        onStateChanged()

        playbackThread = Thread({
            if (isDemoTrack || selectedUri == null) {
                runDemoLoop()
            } else {
                runFileDecodeLoop(selectedUri!!)
            }
            isPlaying = false
            onStateChanged()
        }, "AudStudio-DSP-Thread").apply {
            priority = Thread.MAX_PRIORITY - 1
            start()
        }
    }

    private fun stopPlaybackThread() {
        shouldRun.set(false)
        isPlaying = false
        playbackThread?.interrupt()
        try {
            playbackThread?.join(250)
        } catch (_: InterruptedException) {
        }
        playbackThread = null
    }

    private fun createAudioTrack(sampleRate: Int): AudioTrack {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_STEREO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val fmt = AudioFormat.Builder()
            .setSampleRate(sampleRate)
            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .build()

        return AudioTrack(
            attrs,
            fmt,
            minBuf * 2,
            AudioTrack.MODE_STREAM,
            android.media.AudioManager.AUDIO_SESSION_ID_GENERATE
        )
    }

    private fun runDemoLoop() {
        val sr = demoGenerator.sampleRate
        sampleRateHz = sr
        dspEngine.reconfigure(sr.toFloat(), settings)

        val track = try {
            createAudioTrack(sr)
        } catch (t: Throwable) {
            errorMessage = "AudioTrack init failed: ${t.message}"
            return
        }

        val chunkSamples = 2048 // 1024 stereo frames (~21ms @ 48kHz)
        val pcm = ShortArray(chunkSamples)

        try {
            track.play()
            while (shouldRun.get()) {
                val pendingSeek = seekTargetMs.getAndSet(-1L)
                if (pendingSeek >= 0L) {
                    demoGenerator.seekToMs(pendingSeek)
                }
                demoGenerator.render(pcm, chunkSamples)
                dspEngine.processBuffer(pcm, chunkSamples)
                track.write(pcm, 0, chunkSamples)
                positionMsAtomic.set(demoGenerator.positionMs())
            }
        } catch (_: Throwable) {
            // Interrupted or released cleanly
        } finally {
            runCatching { track.pause() }
            runCatching { track.flush() }
            runCatching { track.release() }
        }
    }

    private fun runFileDecodeLoop(uri: Uri) {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var track: AudioTrack? = null

        try {
            extractor.setDataSource(context, uri, null)
            var audioTrackIdx = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIdx = i
                    format = f
                    break
                }
            }

            if (audioTrackIdx < 0 || format == null) {
                errorMessage = "No supported audio track found in file."
                return
            }

            extractor.selectTrack(audioTrackIdx)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return
            var sr = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            } else 44100
            var channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            } else 2

            if (format.containsKey(MediaFormat.KEY_DURATION)) {
                durationMs = format.getLong(MediaFormat.KEY_DURATION) / 1000L
            }

            sampleRateHz = sr
            dspEngine.reconfigure(sr.toFloat(), settings)
            track = createAudioTrack(sr)
            track.play()

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val resumePos = positionMsAtomic.get()
            if (resumePos > 0L) {
                extractor.seekTo(resumePos * 1000L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
            }

            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var stereoBuf = ShortArray(4096)

            while (shouldRun.get() && !outputDone) {
                val pendingSeek = seekTargetMs.getAndSet(-1L)
                if (pendingSeek >= 0L) {
                    extractor.seekTo(pendingSeek * 1000L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                    codec.flush()
                    inputDone = false
                }

                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(8000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val size = extractor.readSampleData(inBuf, 0)
                            if (size < 0) {
                                codec.queueInputBuffer(
                                    inIdx, 0, 0, 0,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 8000)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            val newSr = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            if (newSr != sr) {
                                sr = newSr
                                sampleRateHz = sr
                                dspEngine.reconfigure(sr.toFloat(), settings)
                                runCatching { track?.release() }
                                track = createAudioTrack(sr).also { it.play() }
                            }
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                            val totalShorts = shortBuf.remaining()

                            val stereoCount = if (channels == 1) totalShorts * 2 else (totalShorts / channels) * 2
                            if (stereoBuf.size < stereoCount) {
                                stereoBuf = ShortArray(stereoCount)
                            }

                            if (channels == 1) {
                                for (i in 0 until totalShorts) {
                                    val s = shortBuf.get()
                                    stereoBuf[i * 2] = s
                                    stereoBuf[i * 2 + 1] = s
                                }
                            } else {
                                val frames = totalShorts / channels
                                for (f in 0 until frames) {
                                    stereoBuf[f * 2] = shortBuf.get()
                                    stereoBuf[f * 2 + 1] = shortBuf.get()
                                    for (c in 2 until channels) shortBuf.get()
                                }
                            }

                            dspEngine.processBuffer(stereoBuf, stereoCount)
                            track?.write(stereoBuf, 0, stereoCount)
                            positionMsAtomic.set((info.presentationTimeUs / 1000L).coerceAtLeast(0L))
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                            positionMsAtomic.set(0L)
                        }
                    }
                }
            }
        } catch (t: Throwable) {
            errorMessage = "Playback error: ${t.message ?: "Unsupported format"}"
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
            runCatching { track?.pause() }
            runCatching { track?.flush() }
            runCatching { track?.release() }
        }
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
}
