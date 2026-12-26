package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DownloadHelper
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.PendingDownloadPrompt
import com.example.viewmodel.PermissionPromptState
import com.example.viewmodel.SslPromptState

@Composable
fun FindInPageBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onFindPrev: () -> Unit,
    onFindNext: () -> Unit,
    onClose: () -> Unit
) {
    val edge = LocalEdgeColors.current
    Surface(color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = { Text("Find on page", style = MaterialTheme.typography.bodySmall) },
                    shape = RoundedCornerShape(8.dp),
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).testTag("find_in_page_input")
                )
                IconButton(onClick = onFindPrev) {
                    Icon(Icons.Outlined.KeyboardArrowUp, "Previous match", tint = edge.textSecondary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onFindNext) {
                    Icon(Icons.Outlined.KeyboardArrowDown, "Next match", tint = edge.textSecondary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Outlined.Close, "Close find bar", tint = edge.textSecondary, modifier = Modifier.size(18.dp))
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
        }
    }
}

@Composable
fun BrowserSecurityDialogs(
    sslPrompt: SslPromptState?,
    permissionPrompt: PermissionPromptState?,
    pendingDownload: PendingDownloadPrompt?,
    onDismissSsl: (Boolean) -> Unit,
    onDismissPermission: (Boolean) -> Unit,
    onConfirmDownload: () -> Unit,
    onDismissDownload: () -> Unit
) {
    val edge = LocalEdgeColors.current

    if (sslPrompt != null) {
        AlertDialog(
            onDismissRequest = { onDismissSsl(false) },
            containerColor = edge.surfaceElevated,
            icon = { Icon(Icons.Outlined.WarningAmber, null, tint = edge.dangerRed) },
            title = { Text("Connection is not private") },
            text = {
                Text(
                    "The certificate for ${sslPrompt.host} could not be verified. Continuing may expose your information."
                )
            },
            confirmButton = {
                TextButton(onClick = { onDismissSsl(true) }) {
                    Text("Continue anyway", color = edge.warningAmber)
                }
            },
            dismissButton = {
                Button(onClick = { onDismissSsl(false) }, shape = RoundedCornerShape(8.dp)) {
                    Text("Back to safety")
                }
            }
        )
    }

    if (permissionPrompt != null) {
        AlertDialog(
            onDismissRequest = { onDismissPermission(false) },
            containerColor = edge.surfaceElevated,
            title = { Text("Site wants permission") },
            text = {
                Text("${permissionPrompt.origin} wants to access: ${permissionPrompt.resources.joinToString(", ")}")
            },
            confirmButton = {
                Button(onClick = { onDismissPermission(true) }, shape = RoundedCornerShape(8.dp)) { Text("Allow") }
            },
            dismissButton = {
                TextButton(onClick = { onDismissPermission(false) }) { Text("Block") }
            }
        )
    }

    if (pendingDownload != null) {
        AlertDialog(
            onDismissRequest = onDismissDownload,
            containerColor = edge.surfaceElevated,
            icon = {
                Icon(
                    if (pendingDownload.isRisky) Icons.Outlined.WarningAmber else Icons.Outlined.Download,
                    null,
                    tint = if (pendingDownload.isRisky) edge.dangerRed else edge.accent
                )
            },
            title = { Text(if (pendingDownload.isRisky) "Keep potentially risky file?" else "Download file") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pendingDownload.fileName, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${DownloadHelper.fileCategoryLabel(pendingDownload.mimeType, pendingDownload.fileName)} - ${DownloadHelper.formatBytes(pendingDownload.contentLength)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = edge.textSecondary
                    )
                    if (pendingDownload.isRisky) {
                        Text(
                            "This file type could harm your device. Only download files from sources you trust.",
                            style = MaterialTheme.typography.bodySmall,
                            color = edge.warningAmber
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onConfirmDownload,
                    shape = RoundedCornerShape(8.dp),
                    colors = if (pendingDownload.isRisky) ButtonDefaults.buttonColors(containerColor = edge.dangerRed)
                    else ButtonDefaults.buttonColors()
                ) { Text("Download") }
            },
            dismissButton = {
                TextButton(onClick = onDismissDownload) { Text("Cancel") }
            }
        )
    }
}
