package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BookmarkEntity
import com.example.data.BrowserMode
import com.example.data.ClosedTabEntity
import com.example.data.HistoryEntity
import com.example.data.SearchEngine
import com.example.data.ShortcutEntity
import com.example.engine.WebViewEngineController
import com.example.ui.theme.LocalEdgeColors

/**
 * Clean, minimal Microsoft Edge-style New Tab Page.
 * Calm airy canvas with a centered search box, top site tiles, and understated quick links.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboard(
    activeMode: BrowserMode,
    isPrivate: Boolean,
    searchEngine: SearchEngine,
    shortcuts: List<ShortcutEntity>,
    frequentSites: List<HistoryEntity>,
    bookmarks: List<BookmarkEntity>,
    recentHistory: List<HistoryEntity>,
    closedTabs: List<ClosedTabEntity>,
    faviconsByHost: Map<String, Bitmap>,
    onSearchOrOpenUrl: (String) -> Unit,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onAddShortcut: (String, String, Long) -> Unit,
    onDeleteShortcut: (Long) -> Unit,
    onReopenClosedTab: (ClosedTabEntity) -> Unit
) {
    val edge = LocalEdgeColors.current
    var query by remember { mutableStateOf("") }
    var engineMenuOpen by remember { mutableStateOf(false) }
    var showAddShortcut by remember { mutableStateOf(false) }
    var editingShortcuts by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(edge.pageCanvas)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Subtle Brand / InPrivate Header
            item(key = "header") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isPrivate) {
                        Icon(
                            imageVector = Icons.Outlined.VisibilityOff,
                            contentDescription = null,
                            tint = edge.accent,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "You are browsing InPrivate",
                            style = MaterialTheme.typography.headlineMedium,
                            color = edge.textPrimary
                        )
                        Text(
                            text = "History, cookies, and form data are cleared when you close all InPrivate tabs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = edge.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Text(
                            text = "OmniBrowser",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = edge.textPrimary
                        )
                    }
                }
            }

            // Centered Search Bar (soft elevation, zero harsh border)
            item(key = "search_bar") {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = edge.surfaceElevated,
                    shadowElevation = if (edge.isDark) 0.dp else 2.dp,
                    border = BorderStroke(1.dp, edge.divider.copy(alpha = if (edge.isDark) 0.8f else 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 640.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(start = 14.dp, end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = edge.textTertiary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = if (isPrivate) "Search privately or enter web address" else "Search the web",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = edge.textTertiary
                                )
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(color = edge.textPrimary),
                                cursorBrush = SolidColor(edge.accent),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        if (query.isNotBlank()) onSearchOrOpenUrl(query)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dashboard_search_input")
                            )
                        }

                        // Subtle inline search engine selector
                        Box {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { engineMenuOpen = true }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = searchEngine.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = edge.textSecondary
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ExpandMore,
                                    contentDescription = "Choose search engine",
                                    tint = edge.textTertiary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = engineMenuOpen,
                                onDismissRequest = { engineMenuOpen = false },
                                modifier = Modifier.background(edge.surfaceElevated)
                            ) {
                                SearchEngine.entries.forEach { eng ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = eng.displayName,
                                                color = if (eng == searchEngine) edge.accent else edge.textPrimary
                                            )
                                        },
                                        onClick = {
                                            engineMenuOpen = false
                                            onSelectSearchEngine(eng)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Clean Top Site Icon Tiles (Microsoft Edge quick links anatomy)
            item(key = "top_sites") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.widthIn(max = 660.dp)
                    ) {
                        shortcuts.forEach { shortcut ->
                            val host = WebViewEngineController.extractDisplayHost(shortcut.url)
                            Box(contentAlignment = Alignment.TopEnd) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(76.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (!editingShortcuts) onSearchOrOpenUrl(shortcut.url)
                                        }
                                        .padding(vertical = 6.dp)
                                        .testTag("shortcut_tile_${shortcut.id}")
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        shadowElevation = if (edge.isDark) 0.dp else 1.dp,
                                        border = BorderStroke(0.5.dp, edge.divider.copy(alpha = 0.7f)),
                                        color = edge.surfaceElevated
                                    ) {
                                        SiteTileIcon(
                                            bitmap = faviconsByHost[host],
                                            letter = shortcut.iconLetter,
                                            tintHex = shortcut.colorHex,
                                            size = 44.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = shortcut.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = edge.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                if (editingShortcuts) {
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(edge.surfaceElevated)
                                            .clickable { onDeleteShortcut(shortcut.id) }
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Outlined.Close,
                                            contentDescription = "Remove shortcut",
                                            tint = edge.textSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Add site tile
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(76.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { showAddShortcut = true }
                                .padding(vertical = 6.dp)
                                .testTag("add_shortcut_button")
                        ) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = edge.hoverNeutral.copy(alpha = 0.8f),
                                border = BorderStroke(0.5.dp, edge.divider)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Add quick link",
                                        tint = edge.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Add site",
                                style = MaterialTheme.typography.bodySmall,
                                color = edge.textSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    if (shortcuts.isNotEmpty()) {
                        TextButton(onClick = { editingShortcuts = !editingShortcuts }) {
                            Text(
                                text = if (editingShortcuts) "Done" else "Edit shortcuts",
                                style = MaterialTheme.typography.labelMedium,
                                color = edge.textTertiary
                            )
                        }
                    }
                }
            }

            // Quiet borderless Favorites / Recent / Closed section (only shown when data exists)
            val hasSecondaryData = !isPrivate && (bookmarks.isNotEmpty() || frequentSites.isNotEmpty() || recentHistory.isNotEmpty() || closedTabs.isNotEmpty())
            if (hasSecondaryData) {
                item(key = "quick_access_list") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (bookmarks.isNotEmpty()) {
                            QuietSectionHeader(icon = Icons.Outlined.StarBorder, title = "Favorites")
                            bookmarks.take(4).forEach { bm ->
                                val host = WebViewEngineController.extractDisplayHost(bm.url)
                                QuietSiteRow(
                                    title = bm.title,
                                    host = host,
                                    favicon = faviconsByHost[host],
                                    onClick = { onSearchOrOpenUrl(bm.url) }
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        if (recentHistory.isNotEmpty()) {
                            QuietSectionHeader(icon = Icons.Outlined.History, title = "Recent activity")
                            recentHistory.take(4).forEach { entry ->
                                val host = WebViewEngineController.extractDisplayHost(entry.url)
                                QuietSiteRow(
                                    title = entry.title,
                                    host = host,
                                    favicon = faviconsByHost[host],
                                    onClick = { onSearchOrOpenUrl(entry.url) }
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        if (closedTabs.isNotEmpty()) {
                            QuietSectionHeader(icon = Icons.Outlined.Restore, title = "Recently closed")
                            closedTabs.take(3).forEach { closed ->
                                val host = WebViewEngineController.extractDisplayHost(closed.url)
                                QuietSiteRow(
                                    title = closed.title,
                                    host = host,
                                    favicon = faviconsByHost[host],
                                    onClick = { onReopenClosedTab(closed) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddShortcut) {
        var title by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddShortcut = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Add quick link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        singleLine = true,
                        label = { Text("Name") },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        singleLine = true,
                        label = { Text("URL") },
                        placeholder = { Text("https://example.org") },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddShortcut(title, url, activeMode.accentHex)
                        showAddShortcut = false
                    },
                    enabled = title.isNotBlank() && url.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddShortcut = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun QuietSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    val edge = LocalEdgeColors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = edge.textTertiary, modifier = Modifier.size(15.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = edge.textSecondary)
        }
        HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
    }
}

@Composable
private fun QuietSiteRow(
    title: String,
    host: String,
    favicon: Bitmap?,
    onClick: () -> Unit
) {
    val edge = LocalEdgeColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FaviconImage(bitmap = favicon, size = 16.dp)
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = edge.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = host,
            style = MaterialTheme.typography.bodySmall,
            color = edge.textTertiary,
            maxLines = 1
        )
    }
    HorizontalDivider(thickness = 0.5.dp, color = edge.divider.copy(alpha = 0.5f))
}
