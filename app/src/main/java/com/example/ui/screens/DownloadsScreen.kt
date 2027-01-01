package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.DownloadEntity
import com.example.data.DownloadHelper
import com.example.data.DownloadStatus
import com.example.ui.theme.LocalEdgeColors

@Composable
fun DownloadsScreen(
    downloads: List<DownloadEntity>,
    onStartDownload: (String) -> Unit,
    onOpenDownload: (DownloadEntity) -> Unit,
    onCancelDownload: (DownloadEntity) -> Unit,
    onDeleteDownload: (DownloadEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val edge = LocalEdgeColors.current
    var showNewDownloadDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(edge.pageCanvas)) {
        ScreenHeaderBar(
            title = "Downloads",
            onBack = onBack,
            actions = {
                TextButton(
                    onClick = { showNewDownloadDialog = true },
                    modifier = Modifier.padding(end = 6.dp).testTag("new_download_button")
                ) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New URL")
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (downloads.isEmpty()) {
                EmptyPlaceholderCard(
                    icon = Icons.Outlined.Download,
                    title = "No downloads yet",
                    subtitle = "Files downloaded via websites or New URL appear here with live progress."
                )
            } else {
                Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                    LazyColumn(contentPadding = PaddingValues(vertical = 4.dp)) {
                        itemsIndexed(downloads, key = { _, it -> it.id }) { index, item ->
                            val status = runCatching { DownloadStatus.valueOf(item.status) }
                                .getOrDefault(DownloadStatus.QUEUED)
                            val category = DownloadHelper.fileCategoryLabel(item.mimeType, item.fileName)
                            val fileIcon = when (category) {
                                "Image" -> Icons.Outlined.Image
                                "Video" -> Icons.Outlined.Movie
                                "Audio" -> Icons.Outlined.MusicNote
                                "Archive" -> Icons.Outlined.FolderZip
                                else -> Icons.Outlined.Description
                            }
                            val progress = if (item.totalBytes > 0L) {
                                (item.downloadedBytes.toFloat() / item.totalBytes.toFloat()).coerceIn(0f, 1f)
                            } else 0f

                            Column(modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 10.dp, bottom = 10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(fileIcon, contentDescription = category, tint = edge.textSecondary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.fileName, style = MaterialTheme.typography.titleSmall, color = edge.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "$category - ${status.label} - ${DownloadHelper.formatBytes(item.totalBytes)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = edge.textTertiary
                                        )
                                    }
                                    if (status == DownloadStatus.COMPLETED) {
                                        IconButton(onClick = { onOpenDownload(item) }) {
                                            Icon(Icons.Outlined.OpenInNew, "Open file", tint = edge.accent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (status == DownloadStatus.RUNNING || status == DownloadStatus.QUEUED || status == DownloadStatus.PAUSED) {
                                        IconButton(onClick = { onCancelDownload(item) }) {
                                            Icon(Icons.Outlined.Close, "Cancel", tint = edge.textSecondary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    IconButton(onClick = { onDeleteDownload(item) }) {
                                        Icon(Icons.Outlined.DeleteOutline, "Remove", tint = edge.textTertiary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (status == DownloadStatus.RUNNING || status == DownloadStatus.QUEUED || status == DownloadStatus.PAUSED) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    if (item.totalBytes > 0L) {
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            modifier = Modifier.fillMaxWidth().padding(end = 12.dp).height(3.dp),
                                            color = edge.accent,
                                            trackColor = edge.divider
                                        )
                                    } else {
                                        LinearProgressIndicator(
                                            modifier = Modifier.fillMaxWidth().padding(end = 12.dp).height(3.dp),
                                            color = edge.accent,
                                            trackColor = edge.divider
                                        )
                                    }
                                }
                            }
                            if (index < downloads.lastIndex) {
                                HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(start = 50.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewDownloadDialog) {
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewDownloadDialog = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Start download") },
            text = {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    singleLine = true,
                    label = { Text("Direct file URL (HTTP/HTTPS)") },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { onStartDownload(url.trim()); showNewDownloadDialog = false },
                    enabled = DownloadHelper.isHttpOrHttpsUrl(url),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Download") }
            },
            dismissButton = { TextButton(onClick = { showNewDownloadDialog = false }) { Text("Cancel") } }
        )
    }
}
