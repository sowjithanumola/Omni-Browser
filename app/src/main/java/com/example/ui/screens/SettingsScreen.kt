package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppThemeMode
import com.example.data.BrowserPreferences
import com.example.data.SearchEngine
import com.example.engine.BrowserEngineRegistry
import com.example.ui.theme.LocalEdgeColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: BrowserPreferences,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onToggleCompactMode: (Boolean) -> Unit,
    onToggleVerticalTabs: (Boolean) -> Unit,
    onToggleDesktopUa: (Boolean) -> Unit,
    onChangeMaxActiveWebViews: (Int) -> Unit,
    onToggleAiAssistant: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val edge = LocalEdgeColors.current
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(edge.pageCanvas)) {
        ScreenHeaderBar(title = "Settings", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Appearance (Light default / Dark / System)
            item(key = "appearance") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                    Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Overall appearance", style = MaterialTheme.typography.titleSmall, color = edge.textPrimary)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(edge.addressBar)
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    val selected = mode == preferences.themeMode
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onSelectThemeMode(mode) }
                                            .testTag("theme_mode_${mode.id}"),
                                        color = if (selected) edge.surfaceElevated else androidx.compose.ui.graphics.Color.Transparent,
                                        shadowElevation = if (selected && !edge.isDark) 1.dp else 0.dp,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) edge.accent else edge.textSecondary,
                                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                            SettingSwitchRow(
                                title = "Vertical tabs",
                                subtitle = "Show open tabs in a left sidebar instead of the top strip.",
                                checked = preferences.useVerticalTabs,
                                onCheckedChange = onToggleVerticalTabs,
                                testTag = "switch_vertical_tabs"
                            )
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                            SettingSwitchRow(
                                title = "Compact toolbar",
                                subtitle = "Reduce tab strip and address bar height for more webpage space.",
                                checked = preferences.compactMode,
                                onCheckedChange = onToggleCompactMode,
                                testTag = "switch_compact_mode"
                            )
                        }
                    }
                }
            }

            // General & Search Engine
            item(key = "general") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("General", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                    Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Search engine used in the address bar", style = MaterialTheme.typography.titleSmall, color = edge.textPrimary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                SearchEngine.entries.forEach { engine ->
                                    val selected = engine == preferences.searchEngine
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onSelectSearchEngine(engine) },
                                        color = if (selected) edge.accentTint else edge.addressBar,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = engine.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (selected) edge.accent else edge.textPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(top = 4.dp))
                            SettingSwitchRow(
                                title = "Request desktop site by default",
                                subtitle = "Load desktop webpage layouts on tablets.",
                                checked = preferences.desktopUserAgent,
                                onCheckedChange = onToggleDesktopUa
                            )
                            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
                            SettingSwitchRow(
                                title = "Show Assistant button in toolbar",
                                subtitle = "Optional page summary and Q&A sidebar. Core browsing works without it.",
                                checked = preferences.aiAssistantEnabled,
                                onCheckedChange = onToggleAiAssistant
                            )
                        }
                    }
                }
            }

            // Performance
            item(key = "performance") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("System and performance", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                    Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Sleeping tabs limit (${preferences.maxActiveWebViews} active)", style = MaterialTheme.typography.titleSmall, color = edge.textPrimary)
                            Text("Inactive tabs beyond this count are paused to conserve tablet memory.", style = MaterialTheme.typography.bodySmall, color = edge.textSecondary)
                            Slider(
                                value = preferences.maxActiveWebViews.toFloat(),
                                onValueChange = { onChangeMaxActiveWebViews(it.roundToInt()) },
                                valueRange = 2f..10f,
                                steps = 7
                            )
                        }
                    }
                }
            }

            // Keyboard shortcuts
            item(key = "shortcuts") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Keyboard shortcuts", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                    Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                            ShortcutLine("Ctrl + T", "New tab")
                            ShortcutLine("Ctrl + Shift + P", "New InPrivate tab")
                            ShortcutLine("Ctrl + W", "Close current tab")
                            ShortcutLine("Ctrl + L", "Focus address bar")
                            ShortcutLine("Ctrl + R", "Refresh page")
                            ShortcutLine("Ctrl + F", "Find on page")
                            ShortcutLine("Ctrl + B", "Toggle vertical tabs")
                            ShortcutLine("Ctrl + Shift + S", "Toggle split screen")
                            ShortcutLine("Alt + Left / Right", "Back / Forward")
                        }
                    }
                }
            }

            // About & Legal
            item(key = "about") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("About OmniBrowser", style = MaterialTheme.typography.titleMedium, color = edge.textPrimary)
                    Surface(shape = RoundedCornerShape(10.dp), color = edge.toolbar, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Engine: ${BrowserEngineRegistry.activeEngine.displayName}. Free for personal use with no required accounts or paid API keys.",
                                style = MaterialTheme.typography.bodySmall,
                                color = edge.textSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                TextButton(onClick = { showPrivacyPolicy = true }) { Text("Privacy Policy") }
                                TextButton(onClick = { showTerms = true }) { Text("Terms & Conditions") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPrivacyPolicy) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicy = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Privacy Policy") },
            text = {
                Text(
                    "OmniBrowser stores favorites, browsing history, quick links, closed tabs, notes, and encrypted passwords locally on your device. " +
                        "InPrivate tabs do not save browsing history. When you invoke the optional AI assistant, your prompt or page excerpt is sent through Firebase AI Logic."
                )
            },
            confirmButton = { Button(onClick = { showPrivacyPolicy = false }, shape = RoundedCornerShape(8.dp)) { Text("Close") } }
        )
    }

    if (showTerms) {
        AlertDialog(
            onDismissRequest = { showTerms = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Terms & Conditions") },
            text = {
                Text(
                    "OmniBrowser provides browser-mode themes and privacy presets built on Android System WebView. " +
                        "Profile names describe workflow inspiration only and are not affiliated with third-party browser vendors."
                )
            },
            confirmButton = { Button(onClick = { showTerms = false }, shape = RoundedCornerShape(8.dp)) { Text("Close") } }
        )
    }
}

@Composable
private fun ShortcutLine(keys: String, label: String) {
    val edge = LocalEdgeColors.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = edge.textPrimary)
        Text(keys, style = MaterialTheme.typography.labelMedium, color = edge.textSecondary)
    }
}
