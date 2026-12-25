package com.example.media

import android.content.Context
import android.net.Uri
import com.example.data.MediaRepository
import com.example.data.local.DownloadEntity
import com.example.data.local.MediaKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Downloads direct HTTP/HTTPS video or audio links into app-private storage so users can
 * play them offline inside NovaPlay's Downloads folder without broad storage permissions.
 */
object MediaDownloader {
    suspend fun downloadToAppStorage(
        context: Context,
        repo: MediaRepository,
        title: String,
        rawUrl: String,
    ): Result<File> = withContext(Dispatchers.IO) {
        val url = rawUrl.trim()
        require(url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true)) {
            "Enter a valid HTTP or HTTPS direct media URL."
        }
        val id = "dl_${UUID.randomUUID().toString().take(8)}"
        val ext = guessExtension(url)
        val safeTitle = title.trim().ifBlank {
            url.substringAfterLast('/').substringBefore('?').substringBeforeLast('.').ifBlank { "NovaPlay Video" }
        }
        val fileSafe = safeTitle.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36).ifBlank { "media" }
        val dir = File(context.filesDir, "novaplay_downloads").apply { mkdirs() }
        val outFile = File(dir, "${fileSafe}_${System.currentTimeMillis()}.$ext")

        repo.upsertDownload(
            DownloadEntity(
                id = id,
                title = safeTitle,
                sourceUrl = url,
                mimeType = if (ext == "mp3" || ext == "m4a") "audio/$ext" else "video/$ext",
                status = "DOWNLOADING",
            ),
        )

        var connection: HttpURLConnection? = null
        try {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 25_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "NovaPlay/1.0 (Android)")
            }
            connection = conn
            val code = conn.responseCode
            check(code in 200..299) { "Server returned HTTP $code" }

            val total = conn.contentLengthLong.coerceAtLeast(0L)
            var downloaded = 0L
            var lastReportAt = 0L
            conn.inputStream.use { input ->
                FileOutputStream(outFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastReportAt > 250L) {
                            lastReportAt = now
                            repo.updateDownloadProgress(id, downloaded, total, "DOWNLOADING", outFile.absolutePath, null)
                        }
                    }
                }
            }
            repo.updateDownloadProgress(id, downloaded, maxOf(total, downloaded), "COMPLETED", outFile.absolutePath, null)
            val kind = if (ext in listOf("mp3", "m4a", "wav", "ogg")) MediaKind.AUDIO else MediaKind.VIDEO
            repo.importMediaUri(Uri.fromFile(outFile), kind, folderLabel = "Downloads")
            Result.success(outFile)
        } catch (err: Exception) {
            runCatching { outFile.delete() }
            repo.updateDownloadProgress(id, 0L, 0L, "FAILED", "", err.localizedMessage ?: "Download failed")
            Result.failure(err)
        } finally {
            runCatching { connection?.disconnect() }
        }
    }

    private fun guessExtension(url: String): String {
        val clean = url.substringBefore('?').lowercase()
        return when {
            clean.endsWith(".mp3") -> "mp3"
            clean.endsWith(".m4a") -> "m4a"
            clean.endsWith(".webm") -> "webm"
            clean.endsWith(".mkv") -> "mkv"
            clean.endsWith(".mov") -> "mov"
            else -> "mp4"
        }
    }
}
