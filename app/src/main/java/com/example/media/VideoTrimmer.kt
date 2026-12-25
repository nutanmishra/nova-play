package com.example.media

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer

data class TrimResult(
    val outputFile: File,
    val audioOnly: Boolean,
    val durationMs: Long,
)

/**
 * Lossless on-device MP4 video clipper and audio extractor powered by Android's
 * MediaExtractor + MediaMuxer. Runs completely off the main thread.
 */
object VideoTrimmer {
    suspend fun trimToFile(
        context: Context,
        sourceUri: Uri,
        startMs: Long,
        endMs: Long,
        audioOnly: Boolean,
        outputName: String,
    ): Result<TrimResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(endMs > startMs) { "End time must be after start time." }
            val ext = if (audioOnly) "m4a" else "mp4"
            val clipsDir = File(context.filesDir, "novaplay_clips").apply { mkdirs() }
            val safeName = outputName.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32).ifBlank { "clip" }
            val outFile = File(clipsDir, "${safeName}_${System.currentTimeMillis()}.$ext")

            val extractor = MediaExtractor()
            var muxer: MediaMuxer? = null
            try {
                extractor.setDataSource(context, sourceUri, null)
                muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

                val trackIndexMap = mutableMapOf<Int, Int>()
                var maxBufferSize = 1024 * 1024
                for (i in 0 until extractor.trackCount) {
                    val format = extractor.getTrackFormat(i)
                    val mime = format.getString(MediaFormat.KEY_MIME).orEmpty()
                    val keep = if (audioOnly) mime.startsWith("audio/") else mime.startsWith("video/") || mime.startsWith("audio/")
                    if (keep) {
                        extractor.selectTrack(i)
                        val dstTrack = muxer.addTrack(format)
                        trackIndexMap[i] = dstTrack
                        if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                            maxBufferSize = maxOf(maxBufferSize, format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE))
                        }
                    }
                }
                check(trackIndexMap.isNotEmpty()) {
                    if (audioOnly) "No audio track found in selected media." else "No compatible tracks found."
                }

                muxer.start()
                val startUs = startMs * 1000L
                val endUs = endMs * 1000L
                extractor.seekTo(startUs, MediaExtractor.SEEK_TO_CLOSEST_SYNC)

                val buffer = ByteBuffer.allocate(maxBufferSize)
                val bufferInfo = MediaCodec.BufferInfo()
                var baseTimeUs = -1L

                while (true) {
                    bufferInfo.offset = 0
                    bufferInfo.size = extractor.readSampleData(buffer, 0)
                    if (bufferInfo.size < 0) break
                    val sampleTimeUs = extractor.sampleTime
                    if (sampleTimeUs > endUs) break

                    if (sampleTimeUs >= startUs) {
                        if (baseTimeUs < 0L) baseTimeUs = sampleTimeUs
                        bufferInfo.presentationTimeUs = (sampleTimeUs - baseTimeUs).coerceAtLeast(0L)
                        val sampleFlags = extractor.sampleFlags
                        var codecFlags = 0
                        if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
                            codecFlags = codecFlags or MediaCodec.BUFFER_FLAG_KEY_FRAME
                        }
                        if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0) {
                            codecFlags = codecFlags or MediaCodec.BUFFER_FLAG_PARTIAL_FRAME
                        }
                        bufferInfo.flags = codecFlags
                        val dstTrack = trackIndexMap[extractor.sampleTrackIndex]
                        if (dstTrack != null) {
                            muxer.writeSampleData(dstTrack, buffer, bufferInfo)
                        }
                    }
                    extractor.advance()
                }
                TrimResult(outFile, audioOnly, endMs - startMs)
            } finally {
                runCatching { muxer?.stop() }
                runCatching { muxer?.release() }
                runCatching { extractor.release() }
            }
        }
    }
}
