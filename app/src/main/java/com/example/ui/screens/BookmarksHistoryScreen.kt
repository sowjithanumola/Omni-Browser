package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerticalSplit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookmarkEntity
import com.example.data.ClosedTabEntity
import com.example.data.HistoryEntity
import com.example.engine.WebViewEngineController
import com.example.ui.components.FaviconImage
import com.example.ui.theme.LocalEdgeColors
import java.text.DateFormat
import java.util.Date

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkEntity>,
    faviconsByHost: Map<String, Bitmap>,
    onOpenUrl: (String) -> Unit,
    onOpenInSplit: (String) -> Unit,
    onAddBookmark: (String, String, String) -> Unit,
    onDeleteBookmark: (BookmarkEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val edge = LocalEdgeColors.current
    var query by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = remember(bookmarks, query) {
        if (query.isBlank()) bookmarks
        else {
            val q = query.lowercase()
            bookmarks.filter {
                it.title.lowercase().contains(q) || it.url.lowercase().contains(q) || it.folder.lowercase().contains(q)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(edge.pageCanvas)) {
        ScreenHeaderBar(
            title = "Favorites",
            onBack = onBack,
            actions = {
                TextButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.padding(end = 6.dp).testTag("add_bookmark_button")
                ) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add favorite")
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search favorites") },
                leadingIcon = { Icon(Icons.Outlined.Search, null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (filtered.isEmpty()) {
                EmptyPlaceholderCard(
                    icon = Icons.Outlined.CollectionsBookmark,
                    title = "No favorites saved",
                    subtitle = "Click the star in the address bar to save a website."
                )
            } else {
                Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                    LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                        itemsIndexed(filtered, key = { _, it -> it.id }) { index, bm ->
                            val host = WebViewEngineController.extractDisplayHost(bm.url)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenUrl(bm.url) }
                                    .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FaviconImage(bitmap = faviconsByHost[host], size = 18.dp)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(bm.title, style = MaterialTheme.typography.titleSmall, color = edge.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${bm.folder} - $host", style = MaterialTheme.typography.bodySmall, color = edge.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { onOpenInSplit(bm.url) }) {
                                    Icon(Icons.Outlined.VerticalSplit, "Open in split screen", tint = edge.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onDeleteBookmark(bm) }) {
                                    Icon(Icons.Outlined.DeleteOutline, "Remove", tint = edge.textTertiary, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (index < filtered.lastIndex) {
                                HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(start = 48.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        var folder by remember { mutableStateOf("Favorites bar") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Add favorite") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Name") }, singleLine = true, shape = RoundedCornerShape(8.dp))
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("URL") }, singleLine = true, shape = RoundedCornerShape(8.dp))
                    OutlinedTextField(value = folder, onValueChange = { folder = it }, label = { Text("Folder") }, singleLine = true, shape = RoundedCornerShape(8.dp))
                }
            },
            confirmButton = {
                Button(
                    onClick = { onAddBookmark(title, url, folder); showAddDialog = false },
                    enabled = url.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun HistoryScreen(
    history: List<HistoryEntity>,
    closedTabs: List<ClosedTabEntity>,
    faviconsByHost: Map<String, Bitmap>,
    onOpenUrl: (String) -> Unit,
    onOpenInSplit: (String) -> Unit,
    onReopenClosedTab: (ClosedTabEntity) -> Unit,
    onDeleteHistoryItem: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val edge = LocalEdgeColors.current
    var query by remember { mutableStateOf("") }
    val formatter = remember { DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT) }

    val filtered = remember(history, query) {
        if (query.isBlank()) history
        else {
            val q = query.lowercase()
            history.filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(edge.pageCanvas)) {
        ScreenHeaderBar(
            title = "History",
            onBack = onBack,
            actions = {
                if (history.isNotEmpty()) {
                    TextButton(
                        onClick = onClearHistory,
                        modifier = Modifier.padding(end = 6.dp).testTag("clear_history_button")
                    ) { Text("Clear history") }
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text("Search history") },
                leadingIcon = { Icon(Icons.Outlined.Search, null, modifier = Modifier.size(18.dp)) },
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (closedTabs.isNotEmpty() && query.isBlank()) {
                    item(key = "closed") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Recently closed", style = MaterialTheme.typography.labelLarge, color = edge.textSecondary)
                            Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    closedTabs.take(5).forEachIndexed { i, closed ->
                                        val host = WebViewEngineController.extractDisplayHost(closed.url)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onReopenClosedTab(closed) }
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            FaviconImage(bitmap = faviconsByHost[host], size = 16.dp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(closed.title, style = MaterialTheme.typography.bodyMedium, color = edge.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                            Text("Reopen", style = MaterialTheme.typography.labelLarge, color = edge.accent)
                                        }
                                        if (i < closedTabs.take(5).lastIndex) {
                                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(start = 44.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "all") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("All history", style = MaterialTheme.typography.labelLarge, color = edge.textSecondary)
                        if (filtered.isEmpty()) {
                            EmptyPlaceholderCard(
                                icon = Icons.Outlined.History,
                                title = "No history found",
                                subtitle = "Pages visited in InPrivate tabs are not saved."
                            )
                        } else {
                            Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    filtered.forEachIndexed { i, entry ->
                                        val host = WebViewEngineController.extractDisplayHost(entry.url)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenUrl(entry.url) }
                                                .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            FaviconImage(bitmap = faviconsByHost[host], size = 16.dp)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(entry.title, style = MaterialTheme.typography.titleSmall, color = edge.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("$host - ${formatter.format(Date(entry.lastVisitedAt))}", style = MaterialTheme.typography.bodySmall, color = edge.textTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            IconButton(onClick = { onOpenInSplit(entry.url) }) {
                                                Icon(Icons.Outlined.VerticalSplit, "Open in split", tint = edge.textSecondary, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { onDeleteHistoryItem(entry.id) }) {
                                                Icon(Icons.Outlined.DeleteOutline, "Delete", tint = edge.textTertiary, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        if (i < filtered.lastIndex) {
                                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(start = 44.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyPlaceholderCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val edge = LocalEdgeColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = edge.textTertiary, modifier = Modifier.size(32.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
    }
}
