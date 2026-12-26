package com.example.data

import kotlinx.coroutines.flow.Flow

class BrowserRepository(private val db: OmniDatabase) {
    val bookmarks: Flow<List<BookmarkEntity>> = db.bookmarkDao().observeAll()
    val recentHistory: Flow<List<HistoryEntity>> = db.historyDao().observeRecent()
    val frequentSites: Flow<List<HistoryEntity>> = db.historyDao().observeFrequent()
    val shortcuts: Flow<List<ShortcutEntity>> = db.shortcutDao().observeAll()
    val downloads: Flow<List<DownloadEntity>> = db.downloadDao().observeAll()
    val closedTabs: Flow<List<ClosedTabEntity>> = db.closedTabDao().observeRecent()
    val credentials: Flow<List<SavedCredentialEntity>> = db.credentialDao().observeAll()
    val researchNotes: Flow<List<ResearchNoteEntity>> = db.researchNoteDao().observeAll()

    suspend fun ensureDefaultShortcuts() {
        if (db.shortcutDao().count() == 0) {
            db.shortcutDao().insertAll(
                listOf(
                    ShortcutEntity(
                        title = "Wikipedia",
                        url = "https://en.wikipedia.org",
                        iconLetter = "W",
                        colorHex = 0xFF334155,
                        position = 0
                    ),
                    ShortcutEntity(
                        title = "DuckDuckGo",
                        url = "https://duckduckgo.com",
                        iconLetter = "D",
                        colorHex = 0xFFB45309,
                        position = 1
                    ),
                    ShortcutEntity(
                        title = "GitHub",
                        url = "https://github.com",
                        iconLetter = "G",
                        colorHex = 0xFF1F2937,
                        position = 2
                    ),
                    ShortcutEntity(
                        title = "MDN Docs",
                        url = "https://developer.mozilla.org",
                        iconLetter = "M",
                        colorHex = 0xFF0F766E,
                        position = 3
                    ),
                    ShortcutEntity(
                        title = "Android Dev",
                        url = "https://developer.android.com",
                        iconLetter = "A",
                        colorHex = 0xFF15803D,
                        position = 4
                    ),
                    ShortcutEntity(
                        title = "Hacker News",
                        url = "https://news.ycombinator.com",
                        iconLetter = "Y",
                        colorHex = 0xFFC2410C,
                        position = 5
                    )
                )
            )
        }
    }

    suspend fun toggleBookmark(title: String, url: String, modeId: String, folder: String = "General"): Boolean {
        val existing = db.bookmarkDao().findByUrl(url)
        return if (existing != null) {
            db.bookmarkDao().delete(existing)
            false
        } else {
            db.bookmarkDao().insert(
                BookmarkEntity(
                    title = title.ifBlank { url },
                    url = url,
                    folder = folder,
                    modeId = modeId
                )
            )
            true
        }
    }

    suspend fun addBookmark(title: String, url: String, folder: String, modeId: String) {
        db.bookmarkDao().insert(
            BookmarkEntity(title = title.ifBlank { url }, url = url, folder = folder, modeId = modeId)
        )
    }

    suspend fun deleteBookmark(bookmark: BookmarkEntity) {
        db.bookmarkDao().delete(bookmark)
    }

    suspend fun recordHistory(title: String, url: String, modeId: String) {
        if (url.isBlank() || url.startsWith("omni://") || url.startsWith("about:")) return
        val existing = db.historyDao().findByUrl(url)
        if (existing != null) {
            db.historyDao().update(
                existing.copy(
                    title = title.ifBlank { existing.title },
                    visitCount = existing.visitCount + 1,
                    lastVisitedAt = System.currentTimeMillis(),
                    modeId = modeId
                )
            )
        } else {
            db.historyDao().insert(
                HistoryEntity(
                    title = title.ifBlank { url },
                    url = url,
                    visitCount = 1,
                    lastVisitedAt = System.currentTimeMillis(),
                    modeId = modeId
                )
            )
        }
    }

    suspend fun deleteHistoryItem(id: Long) = db.historyDao().deleteById(id)

    suspend fun clearHistory() = db.historyDao().clearAll()

    suspend fun addShortcut(title: String, url: String, colorHex: Long) {
        val letter = title.trim().firstOrNull()?.uppercase() ?: "W"
        db.shortcutDao().insert(
            ShortcutEntity(
                title = title.trim(),
                url = url.trim(),
                iconLetter = letter,
                colorHex = colorHex,
                position = 99
            )
        )
    }

    suspend fun deleteShortcut(id: Long) = db.shortcutDao().deleteById(id)

    suspend fun recordClosedTab(title: String, url: String, modeId: String) {
        if (url.isBlank() || url.startsWith("omni://") || url.startsWith("about:")) return
        db.closedTabDao().insert(
            ClosedTabEntity(title = title.ifBlank { url }, url = url, modeId = modeId)
        )
    }

    suspend fun removeClosedTab(id: Long) = db.closedTabDao().deleteById(id)

    suspend fun clearClosedTabs() = db.closedTabDao().clearAll()

    suspend fun insertDownload(entity: DownloadEntity): Long = db.downloadDao().insert(entity)

    suspend fun updateDownload(entity: DownloadEntity) = db.downloadDao().update(entity)

    suspend fun getActiveDownloads(): List<DownloadEntity> = db.downloadDao().getActive()

    suspend fun deleteDownload(id: Long) = db.downloadDao().deleteById(id)

    suspend fun clearDownloads() = db.downloadDao().clearAll()

    suspend fun saveCredential(entity: SavedCredentialEntity) = db.credentialDao().insert(entity)

    suspend fun deleteCredential(id: Long) = db.credentialDao().deleteById(id)

    suspend fun clearCredentials() = db.credentialDao().clearAll()

    suspend fun saveResearchNote(note: ResearchNoteEntity) = db.researchNoteDao().insert(note)

    suspend fun deleteResearchNote(id: Long) = db.researchNoteDao().deleteById(id)

    suspend fun clearResearchNotes() = db.researchNoteDao().clearAll()
}
