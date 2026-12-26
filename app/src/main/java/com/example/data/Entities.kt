package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val folder: String = "General",
    val modeId: String = BrowserMode.EDGE.id,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val visitCount: Int = 1,
    val lastVisitedAt: Long = System.currentTimeMillis(),
    val modeId: String = BrowserMode.EDGE.id
)

@Entity(tableName = "shortcuts")
data class ShortcutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val iconLetter: String,
    val colorHex: Long,
    val position: Int = 0,
    val modeId: String = "all"
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val downloadManagerId: Long = -1L,
    val fileName: String,
    val url: String,
    val mimeType: String = "application/octet-stream",
    val totalBytes: Long = -1L,
    val downloadedBytes: Long = 0L,
    val status: String = DownloadStatus.QUEUED.name,
    val localUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class DownloadStatus(val label: String) {
    QUEUED("Queued"),
    RUNNING("Downloading"),
    PAUSED("Paused"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    CANCELLED("Cancelled")
}

@Entity(tableName = "closed_tabs")
data class ClosedTabEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val url: String,
    val modeId: String,
    val closedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_credentials")
data class SavedCredentialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val domain: String,
    val username: String,
    val encryptedPasswordBase64: String,
    val ivBase64: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "research_notes")
data class ResearchNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceUrl: String,
    val content: String,
    val category: String = "Summary",
    val createdAt: Long = System.currentTimeMillis()
)
