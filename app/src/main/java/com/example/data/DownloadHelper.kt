package com.example.data

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import android.webkit.URLUtil
import androidx.core.content.FileProvider
import java.io.File
import java.util.Locale

data class DownloadSnapshot(
    val status: DownloadStatus,
    val downloadedBytes: Long,
    val totalBytes: Long,
    val localUri: String?
)

object DownloadHelper {
    fun inferFileName(url: String, contentDisposition: String?, mimeType: String?): String {
        val guessed = URLUtil.guessFileName(url, contentDisposition, mimeType)
        val cleaned = guessed.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return cleaned.ifBlank { "download_${System.currentTimeMillis()}" }
    }

    fun inferMimeType(url: String, providedMime: String?): String {
        if (!providedMime.isNullOrBlank() && providedMime != "application/octet-stream") {
            return providedMime
        }
        val ext = MimeTypeMap.getFileExtensionFromUrl(url)
        return if (!ext.isNullOrBlank()) {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.lowercase(Locale.ROOT))
                ?: "application/octet-stream"
        } else {
            "application/octet-stream"
        }
    }

    fun isHttpOrHttpsUrl(url: String?): Boolean {
        val trimmed = url?.trim().orEmpty()
        return trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
    }

    fun isPotentiallyRiskyFile(fileName: String): Boolean {
        val lower = fileName.lowercase(Locale.ROOT)
        return listOf(".apk", ".dex", ".sh", ".bat", ".exe", ".msi").any { lower.endsWith(it) }
    }

    fun enqueueDownload(
        context: Context,
        url: String,
        fileName: String,
        mimeType: String,
        userAgent: String? = null
    ): Long {
        require(isHttpOrHttpsUrl(url)) { "Only HTTP and HTTPS downloads are supported." }
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val request = DownloadManager.Request(Uri.parse(url.trim())).apply {
            setTitle(fileName)
            setDescription("Downloading via OmniBrowser")
            setMimeType(mimeType)
            if (!userAgent.isNullOrBlank()) {
                addRequestHeader("User-Agent", userAgent)
            }
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalFilesDir(context, Environment.DIRECTORY_DOWNLOADS, fileName)
            setAllowedOverMetered(true)
            setAllowedOverRoaming(false)
        }
        return dm.enqueue(request)
    }

    fun queryStatus(context: Context, downloadManagerId: Long): DownloadSnapshot? {
        if (downloadManagerId <= 0L) return null
        return try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val query = DownloadManager.Query().setFilterById(downloadManagerId)
            dm.query(query)?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val statusCode = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                val downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                val uri = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI))
                val status = when (statusCode) {
                    DownloadManager.STATUS_PENDING -> DownloadStatus.QUEUED
                    DownloadManager.STATUS_RUNNING -> DownloadStatus.RUNNING
                    DownloadManager.STATUS_PAUSED -> DownloadStatus.PAUSED
                    DownloadManager.STATUS_SUCCESSFUL -> DownloadStatus.COMPLETED
                    DownloadManager.STATUS_FAILED -> DownloadStatus.FAILED
                    else -> DownloadStatus.QUEUED
                }
                DownloadSnapshot(status, downloaded, total, uri)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun cancelDownload(context: Context, downloadManagerId: Long) {
        if (downloadManagerId <= 0L) return
        try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.remove(downloadManagerId)
        } catch (_: Exception) {
            // Download entry may already have been removed by the system.
        }
    }

    fun openDownloadedFile(context: Context, localUri: String, mimeType: String): Boolean {
        return try {
            val parsed = Uri.parse(localUri)
            val contentUri = if (parsed.scheme.equals("file", ignoreCase = true) && !parsed.path.isNullOrBlank()) {
                val file = File(parsed.path!!)
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } else {
                parsed
            }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun fileCategoryLabel(mimeType: String, fileName: String): String {
        val lower = fileName.lowercase(Locale.ROOT)
        return when {
            mimeType.startsWith("image/") || lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp") -> "Image"
            mimeType.startsWith("video/") || lower.endsWith(".mp4") || lower.endsWith(".webm") -> "Video"
            mimeType.startsWith("audio/") || lower.endsWith(".mp3") || lower.endsWith(".wav") -> "Audio"
            mimeType == "application/pdf" || lower.endsWith(".pdf") -> "PDF"
            lower.endsWith(".zip") || lower.endsWith(".tar") || lower.endsWith(".gz") -> "Archive"
            lower.endsWith(".apk") -> "APK"
            mimeType.startsWith("text/") || lower.endsWith(".txt") || lower.endsWith(".csv") -> "Document"
            else -> "File"
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "Unknown size"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
            else -> "$bytes B"
        }
    }
}
