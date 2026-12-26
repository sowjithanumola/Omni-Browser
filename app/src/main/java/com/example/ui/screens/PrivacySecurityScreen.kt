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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.BrowserPreferences
import com.example.data.SavedCredentialEntity
import com.example.ui.theme.LocalEdgeColors

@Composable
fun PrivacySecurityScreen(
    preferences: BrowserPreferences,
    credentials: List<SavedCredentialEntity>,
    onToggleTrackingProtection: (Boolean) -> Unit,
    onToggleBlockThirdPartyCookies: (Boolean) -> Unit,
    onToggleHttpsOnly: (Boolean) -> Unit,
    onToggleJavaScript: (Boolean) -> Unit,
    onClearBrowsingData: (Boolean, Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSaveCredential: (String, String, String) -> Unit,
    onDecryptPassword: (SavedCredentialEntity) -> String?,
    onDeleteCredential: (Long) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val edge = LocalEdgeColors.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showAddCredDialog by remember { mutableStateOf(false) }
    val revealedPasswords = remember { mutableStateMapOf<Long, String>() }

    Column(modifier = Modifier.fillMaxSize().background(edge.pageCanvas)) {
        ScreenHeaderBar(title = "Privacy & passwords", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            item(key = "privacy_section") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tracking prevention & security", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                    Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
                            SettingSwitchRow(
                                title = "Tracking prevention",
                                subtitle = "Block known analytics and ad tracker domains.",
                                checked = preferences.trackingProtectionEnabled,
                                onCheckedChange = onToggleTrackingProtection,
                                testTag = "switch_tracking_protection"
                            )
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                            SettingSwitchRow(
                                title = "Block third-party cookies",
                                subtitle = "Restrict cross-site cookies where supported by WebView.",
                                checked = preferences.blockThirdPartyCookies,
                                onCheckedChange = onToggleBlockThirdPartyCookies,
                                testTag = "switch_block_cookies"
                            )
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                            SettingSwitchRow(
                                title = "HTTPS-only mode",
                                subtitle = "Upgrade HTTP requests to HTTPS and block mixed content.",
                                checked = preferences.httpsOnlyEnabled,
                                onCheckedChange = onToggleHttpsOnly,
                                testTag = "switch_https_only"
                            )
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                            SettingSwitchRow(
                                title = "Enable JavaScript",
                                subtitle = "Disable for stricter static-page browsing.",
                                checked = preferences.javaScriptEnabled,
                                onCheckedChange = onToggleJavaScript,
                                testTag = "switch_javascript"
                            )
                        }
                    }
                }
            }

            item(key = "clear_section") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Clear browsing data", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                    Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Choose what to clear", style = MaterialTheme.typography.titleSmall, color = edge.textPrimary)
                                Text("History, cookies, cached files, form data, or notes.", style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            OutlinedButton(
                                onClick = { showClearDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.testTag("open_clear_data_dialog")
                            ) { Text("Clear data") }
                        }
                    }
                }
            }

            item(key = "vault_section") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Saved passwords", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                            Text("Encrypted with AES-GCM via Android Keystore.", style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
                        }
                        TextButton(
                            onClick = { showAddCredDialog = true },
                            modifier = Modifier.testTag("add_credential_button")
                        ) {
                            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add password")
                        }
                    }

                    if (credentials.isEmpty()) {
                        EmptyPlaceholderCard(
                            icon = Icons.Outlined.Key,
                            title = "No saved passwords",
                            subtitle = "Credentials added here stay encrypted locally on this device."
                        )
                    } else {
                        Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                credentials.forEachIndexed { i, cred ->
                                    val revealed = revealedPasswords[cred.id]
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 18.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cred.domain, style = MaterialTheme.typography.titleSmall, color = edge.textPrimary)
                                            Text(cred.username, style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
                                            if (revealed != null) {
                                                Text(revealed, style = MaterialTheme.typography.labelMedium, color = edge.accent)
                                            }
                                        }
                                        IconButton(onClick = {
                                            if (revealed != null) revealedPasswords.remove(cred.id)
                                            else onDecryptPassword(cred)?.let { revealedPasswords[cred.id] = it }
                                        }) {
                                            Icon(
                                                if (revealed != null) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                "Toggle password visibility",
                                                tint = edge.textSecondary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = {
                                            revealedPasswords.remove(cred.id)
                                            onDeleteCredential(cred.id)
                                        }) {
                                            Icon(Icons.Outlined.DeleteOutline, "Delete credential", tint = edge.textTertiary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (i < credentials.lastIndex) {
                                        HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(start = 18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        var cHist by remember { mutableStateOf(true) }
        var cCookies by remember { mutableStateOf(true) }
        var cCache by remember { mutableStateOf(true) }
        var cForm by remember { mutableStateOf(true) }
        var cClosed by remember { mutableStateOf(true) }
        var cNotes by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Clear browsing data") },
            text = {
                Column {
                    CheckRow("Browsing history", cHist) { cHist = it }
                    CheckRow("Cookies and site data", cCookies) { cCookies = it }
                    CheckRow("Cached files", cCache) { cCache = it }
                    CheckRow("Autofill form data", cForm) { cForm = it }
                    CheckRow("Recently closed tabs", cClosed) { cClosed = it }
                    CheckRow("Saved assistant notes", cNotes) { cNotes = it }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearBrowsingData(cHist, cCookies, cCache, cForm, cClosed, cNotes)
                        showClearDialog = false
                    },
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Clear now") }
            },
            dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddCredDialog) {
        var domain by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddCredDialog = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Add password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = domain, onValueChange = { domain = it }, label = { Text("Site") }, singleLine = true, shape = RoundedCornerShape(8.dp))
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, shape = RoundedCornerShape(8.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { onSaveCredential(domain, username, password); showAddCredDialog = false },
                    enabled = domain.isNotBlank() && username.isNotBlank() && password.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddCredDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    val edge = LocalEdgeColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 14.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = edge.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier
        )
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
