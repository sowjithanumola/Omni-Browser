package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.VerticalSplit
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookmarkEntity
import com.example.data.DownloadEntity
import com.example.data.DownloadHelper
import com.example.data.DownloadStatus
import com.example.engine.WebViewEngineController
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.TabItem

/**
 * Edge-style Favorites flyout popover anchored beneath the toolbar.
 */
@Composable
fun FavoritesFlyoutPanel(
    bookmarks: List<BookmarkEntity>,
    faviconsByHost: Map<String, Bitmap>,
    canBookmarkCurrentPage: Boolean,
    isCurrentBookmarked: Boolean,
    onToggleCurrentBookmark: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onDeleteBookmark: (BookmarkEntity) -> Unit,
    onManageAll: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val edge = LocalEdgeColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(bookmarks, query) {
        if (query.isBlank()) bookmarks
        else {
            val q = query.lowercase()
            bookmarks.filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
        }
    }

    Surface(
        modifier = modifier
            .width(340.dp)
            .heightIn(max = 480.dp)
            .testTag("favorites_flyout"),
        shape = RoundedCornerShape(10.dp),
        color = edge.surfaceElevated,
        shadowElevation = 10.dp,
        border = BorderStroke(0.5.dp, edge.divider)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Favorites", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (canBookmarkCurrentPage) {
                        TextButton(onClick = onToggleCurrentBookmark) {
                            Icon(Icons.Outlined.StarBorder, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isCurrentBookmarked) "Saved" else "Add")
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close favorites", modifier = Modifier.size(18.dp))
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search favorites", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, modifier = Modifier.size(16.dp)) },
                shape = RoundedCornerShape(8.dp),
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )

            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (bookmarks.isEmpty()) "No favorites saved yet" else "No matching favorites",
                        style = MaterialTheme.typography.bodySmall,
                        color = edge.textTertiary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(filtered, key = { it.id }) { bm ->
                        val host = WebViewEngineController.extractDisplayHost(bm.url)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenUrl(bm.url)
                                    onDismiss()
                                }
                                .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FaviconImage(bitmap = faviconsByHost[host], size = 16.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bm.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = edge.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = host,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = edge.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onDeleteBookmark(bm) }) {
                                Icon(Icons.Outlined.DeleteOutline, "Remove favorite", tint = edge.textTertiary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onManageAll()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Manage favorites", style = MaterialTheme.typography.labelLarge, color = edge.accent)
            }
        }
    }
}

/**
 * Edge-style Downloads flyout popover anchored beneath the toolbar.
 */
@Composable
fun DownloadsFlyoutPanel(
    downloads: List<DownloadEntity>,
    onOpenDownload: (DownloadEntity) -> Unit,
    onCancelDownload: (DownloadEntity) -> Unit,
    onManageAll: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val edge = LocalEdgeColors.current

    Surface(
        modifier = modifier
            .width(340.dp)
            .heightIn(max = 460.dp)
            .testTag("downloads_flyout"),
        shape = RoundedCornerShape(10.dp),
        color = edge.surfaceElevated,
        shadowElevation = 10.dp,
        border = BorderStroke(0.5.dp, edge.divider)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Downloads", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close downloads", modifier = Modifier.size(18.dp))
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)

            if (downloads.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Files you download appear here",
                        style = MaterialTheme.typography.bodySmall,
                        color = edge.textTertiary
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(downloads.take(6), key = { it.id }) { item ->
                        val status = runCatching { DownloadStatus.valueOf(item.status) }
                            .getOrDefault(DownloadStatus.QUEUED)
                        val progress = if (item.totalBytes > 0L) {
                            (item.downloadedBytes.toFloat() / item.totalBytes.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = edge.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.fileName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = edge.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${status.label} - ${DownloadHelper.formatBytes(item.totalBytes)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = edge.textTertiary
                                    )
                                }
                                if (status == DownloadStatus.COMPLETED) {
                                    IconButton(onClick = { onOpenDownload(item) }) {
                                        Icon(Icons.Outlined.OpenInNew, "Open file", tint = edge.accent, modifier = Modifier.size(16.dp))
                                    }
                                } else if (status == DownloadStatus.RUNNING || status == DownloadStatus.QUEUED) {
                                    IconButton(onClick = { onCancelDownload(item) }) {
                                        Icon(Icons.Outlined.Close, "Cancel download", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            if (status == DownloadStatus.RUNNING || status == DownloadStatus.QUEUED) {
                                Spacer(modifier = Modifier.height(6.dp))
                                if (item.totalBytes > 0L) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(3.dp),
                                        color = edge.accent,
                                        trackColor = edge.divider
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        modifier = Modifier.fillMaxWidth().height(3.dp),
                                        color = edge.accent,
                                        trackColor = edge.divider
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onDismiss()
                        onManageAll()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("See all downloads", style = MaterialTheme.typography.labelLarge, color = edge.accent)
            }
        }
    }
}

/**
 * Clean Edge-style Tab Preview Grid showing real captured WebView thumbnails.
 */
@Composable
fun TabPreviewOverview(
    tabs: List<TabItem>,
    activeTabId: String,
    faviconsByTab: Map<String, Bitmap>,
    tabPreviews: Map<String, Bitmap>,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onPinTab: (String) -> Unit,
    onOpenInSplit: (String) -> Unit,
    onNewTab: () -> Unit,
    onNewPrivateTab: () -> Unit,
    onDismiss: () -> Unit
) {
    val edge = LocalEdgeColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(tabs, query) {
        if (query.isBlank()) tabs
        else {
            val q = query.lowercase()
            tabs.filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(edge.chromeFrame)
            .testTag("tab_preview_overview")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${tabs.size} ${if (tabs.size == 1) "tab" else "tabs"}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = edge.textPrimary
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search tabs", style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null, modifier = Modifier.size(16.dp)) },
                    shape = RoundedCornerShape(8.dp),
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = {
                        onNewPrivateTab()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, edge.divider)
                ) {
                    Icon(Icons.Outlined.VisibilityOff, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("InPrivate")
                }
                Button(
                    onClick = {
                        onNewTab()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New tab")
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close tab overview")
                }
            }

            HorizontalDivider(thickness = 1.dp, color = edge.divider)

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 220.dp),
                contentPadding = PaddingValues(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered, key = { it.id }) { tab ->
                    val isActive = tab.id == activeTabId
                    val preview = remember(tabPreviews[tab.id]) { tabPreviews[tab.id]?.asImageBitmap() }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onSelectTab(tab.id)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = edge.toolbar,
                        shadowElevation = if (edge.isDark) 0.dp else 1.dp,
                        border = BorderStroke(
                            if (isActive) 2.dp else 0.5.dp,
                            if (isActive) edge.accent else edge.divider
                        )
                    ) {
                        Column {
                            // Card header: favicon + title + close
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FaviconImage(
                                    bitmap = faviconsByTab[tab.id],
                                    isHome = tab.isHome,
                                    isPrivate = tab.isPrivate,
                                    size = 15.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tab.title.ifBlank { "New tab" },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                                    ),
                                    color = edge.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onCloseTab(tab.id) }) {
                                    Icon(Icons.Outlined.Close, "Close tab", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }

                            // Real WebView preview thumbnail (or calm neutral preview for start page)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .background(edge.pageCanvas),
                                contentAlignment = Alignment.Center
                            ) {
                                if (preview != null && !tab.isHome) {
                                    Image(
                                        bitmap = preview,
                                        contentDescription = "Preview of ${tab.title}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        FaviconImage(
                                            bitmap = faviconsByTab[tab.id],
                                            isHome = tab.isHome,
                                            isPrivate = tab.isPrivate,
                                            size = 24.dp
                                        )
                                        Text(
                                            text = if (tab.isHome) "New tab" else WebViewEngineController.extractDisplayHost(tab.url),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = edge.textTertiary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                    }
                                }
                            }

                            // Subtle action footer
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(onClick = { onPinTab(tab.id) }) {
                                    Icon(
                                        Icons.Outlined.PushPin,
                                        contentDescription = if (tab.isPinned) "Unpin tab" else "Pin tab",
                                        tint = if (tab.isPinned) edge.accent else edge.textTertiary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                IconButton(onClick = {
                                    onOpenInSplit(tab.id)
                                    onDismiss()
                                }) {
                                    Icon(
                                        Icons.Outlined.VerticalSplit,
                                        contentDescription = "Open in split screen",
                                        tint = edge.textTertiary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
