package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PictureInPictureAlt
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VerticalSplit
import androidx.compose.material.icons.outlined.ViewSidebar
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.WebAsset
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SearchEngine
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.DrawerDestination
import com.example.viewmodel.TabItem

/**
 * Clean, minimal Microsoft Edge-style navigation and address bar.
 * Sits directly beneath the active tab with a single hairline bottom separator.
 */
@Composable
fun EdgeToolbar(
    searchEngine: SearchEngine,
    focusedTab: TabItem?,
    isBookmarked: Boolean,
    compactMode: Boolean,
    isWideLayout: Boolean,
    hasActiveDownloads: Boolean,
    splitScreenEnabled: Boolean,
    floatingWindowEnabled: Boolean,
    bookmarksFlyoutOpen: Boolean,
    downloadsFlyoutOpen: Boolean,
    aiAssistantEnabled: Boolean,
    aiPanelVisible: Boolean,
    desktopUserAgent: Boolean,
    useVerticalTabs: Boolean,
    addressFocusTrigger: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onReloadOrStop: () -> Unit,
    onHome: () -> Unit,
    onSubmitUrl: (String) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleBookmarksFlyout: () -> Unit,
    onToggleDownloadsFlyout: () -> Unit,
    onToggleSplit: () -> Unit,
    onToggleFloating: () -> Unit,
    onEnterPip: () -> Unit,
    onToggleAiPanel: () -> Unit,
    onToggleFindInPage: () -> Unit,
    onToggleDesktopUa: () -> Unit,
    onToggleVerticalTabs: () -> Unit,
    onOpenDestination: (DrawerDestination) -> Unit,
    onNewPrivateTab: () -> Unit
) {
    val edge = LocalEdgeColors.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var omniboxFocused by remember { mutableStateOf(false) }
    var urlText by remember(focusedTab?.id, focusedTab?.url) {
        mutableStateOf(if (focusedTab == null || focusedTab.isHome) "" else focusedTab.url)
    }
    var overflowExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(addressFocusTrigger) {
        if (addressFocusTrigger > 0) {
            focusRequester.requestFocus()
        }
    }

    val barHeight = if (compactMode) 44.dp else 50.dp

    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = edge.toolbar,
            modifier = Modifier
                .fillMaxWidth()
                .height(barHeight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compactMode) 2.dp else 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Navigation cluster
                IconButton(
                    onClick = onBack,
                    enabled = focusedTab?.canGoBack == true,
                    modifier = Modifier.testTag("nav_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = if (focusedTab?.canGoBack == true) edge.textPrimary else edge.textTertiary.copy(alpha = 0.45f),
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (isWideLayout) {
                    IconButton(
                        onClick = onForward,
                        enabled = focusedTab?.canGoForward == true,
                        modifier = Modifier.testTag("nav_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (focusedTab?.canGoForward == true) edge.textPrimary else edge.textTertiary.copy(alpha = 0.45f),
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = onReloadOrStop,
                        modifier = Modifier.testTag("nav_reload_button")
                    ) {
                        Icon(
                            imageVector = if (focusedTab?.isLoading == true) Icons.Outlined.Close else Icons.Outlined.Refresh,
                            contentDescription = if (focusedTab?.isLoading == true) "Stop loading" else "Refresh",
                            tint = edge.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = onHome,
                        modifier = Modifier.testTag("nav_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Home,
                            contentDescription = "Home",
                            tint = edge.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Integrated Address & Search Bar (inset well, crisp blue ring on focus)
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compactMode) 34.dp else 38.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (omniboxFocused) edge.surfaceElevated else edge.addressBar,
                    border = if (omniboxFocused) {
                        BorderStroke(1.5.dp, edge.accent)
                    } else {
                        BorderStroke(0.5.dp, edge.divider.copy(alpha = 0.8f))
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val leadingIcon = when {
                            focusedTab?.isSecureHttps == true -> Icons.Outlined.Lock
                            focusedTab?.isInsecureHttp == true -> Icons.Outlined.WarningAmber
                            else -> Icons.Outlined.Search
                        }
                        val leadingTint = when {
                            focusedTab?.isSecureHttps == true -> edge.textSecondary
                            focusedTab?.isInsecureHttp == true -> edge.warningAmber
                            else -> edge.textTertiary
                        }
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = when {
                                focusedTab?.isSecureHttps == true -> "Connection is secure"
                                focusedTab?.isInsecureHttp == true -> "Not secure"
                                else -> "Search"
                            },
                            tint = leadingTint,
                            modifier = Modifier.size(15.dp)
                        )

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (urlText.isEmpty() && !omniboxFocused) {
                                Text(
                                    text = "Search or enter web address",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = edge.textTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = urlText,
                                onValueChange = { urlText = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = edge.textPrimary
                                ),
                                cursorBrush = SolidColor(edge.accent),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Uri,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        onSubmitUrl(urlText)
                                        focusManager.clearFocus()
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .onFocusChanged { omniboxFocused = it.isFocused }
                                    .testTag("omnibox_url_input")
                            )
                        }

                        if (urlText.isNotEmpty() && omniboxFocused) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { urlText = "" }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear address",
                                    tint = edge.textSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        } else if (focusedTab != null && !focusedTab.isHome) {
                            // Inline bookmark star inside the address bar (Edge style)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onToggleBookmark)
                                    .padding(6.dp)
                                    .testTag("bookmark_page_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isBookmarked) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                    contentDescription = if (isBookmarked) "Remove favorite" else "Add to favorites",
                                    tint = if (isBookmarked) edge.accent else edge.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Right toolbar actions (restrained, icon-only like Edge)
                if (isWideLayout) {
                    IconButton(
                        onClick = onToggleSplit,
                        modifier = Modifier.testTag("toggle_split_screen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerticalSplit,
                            contentDescription = "Split screen",
                            tint = if (splitScreenEnabled) edge.accent else edge.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleBookmarksFlyout,
                        modifier = Modifier.testTag("open_favorites_flyout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CollectionsBookmark,
                            contentDescription = "Favorites",
                            tint = if (bookmarksFlyoutOpen) edge.accent else edge.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Box(contentAlignment = Alignment.Center) {
                        IconButton(
                            onClick = onToggleDownloadsFlyout,
                            modifier = Modifier.testTag("open_downloads_flyout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = "Downloads",
                                tint = if (downloadsFlyoutOpen) edge.accent else edge.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        if (hasActiveDownloads) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(edge.accent)
                            )
                        }
                    }
                }

                if (aiAssistantEnabled) {
                    IconButton(
                        onClick = onToggleAiPanel,
                        modifier = Modifier.testTag("toggle_ai_panel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Assistant",
                            tint = if (aiPanelVisible) edge.accent else edge.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // Overflow menu ('...')
                Box {
                    IconButton(
                        onClick = { overflowExpanded = true },
                        modifier = Modifier.testTag("overflow_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreHoriz,
                            contentDescription = "Settings and more",
                            tint = edge.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = overflowExpanded,
                        onDismissRequest = { overflowExpanded = false },
                        modifier = Modifier.background(edge.surfaceElevated)
                    ) {
                        if (!isWideLayout) {
                            DropdownMenuItem(
                                text = { Text("Refresh") },
                                leadingIcon = { Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(18.dp)) },
                                onClick = { overflowExpanded = false; onReloadOrStop() }
                            )
                            DropdownMenuItem(
                                text = { Text("Home") },
                                leadingIcon = { Icon(Icons.Outlined.Home, null, modifier = Modifier.size(18.dp)) },
                                onClick = { overflowExpanded = false; onHome() }
                            )
                            DropdownMenuItem(
                                text = { Text("Split screen") },
                                leadingIcon = { Icon(Icons.Outlined.VerticalSplit, null, modifier = Modifier.size(18.dp)) },
                                onClick = { overflowExpanded = false; onToggleSplit() }
                            )
                            HorizontalDivider(color = edge.divider)
                        }
                        DropdownMenuItem(
                            text = { Text("New InPrivate tab") },
                            leadingIcon = { Icon(Icons.Outlined.VisibilityOff, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onNewPrivateTab() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (useVerticalTabs) "Turn off vertical tabs" else "Turn on vertical tabs") },
                            leadingIcon = { Icon(Icons.Outlined.ViewSidebar, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onToggleVerticalTabs() }
                        )
                        HorizontalDivider(color = edge.divider)
                        DropdownMenuItem(
                            text = { Text("Favorites") },
                            leadingIcon = { Icon(Icons.Outlined.CollectionsBookmark, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onOpenDestination(DrawerDestination.BOOKMARKS) }
                        )
                        DropdownMenuItem(
                            text = { Text("History") },
                            leadingIcon = { Icon(Icons.Outlined.History, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onOpenDestination(DrawerDestination.HISTORY) }
                        )
                        DropdownMenuItem(
                            text = { Text("Downloads") },
                            leadingIcon = { Icon(Icons.Outlined.Download, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onOpenDestination(DrawerDestination.DOWNLOADS) }
                        )
                        DropdownMenuItem(
                            text = { Text("Browser profiles & modes") },
                            leadingIcon = { Icon(Icons.Outlined.Tune, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onOpenDestination(DrawerDestination.MODES) }
                        )
                        HorizontalDivider(color = edge.divider)
                        DropdownMenuItem(
                            text = { Text("Find on page") },
                            leadingIcon = { Icon(Icons.Outlined.FindInPage, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onToggleFindInPage() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (desktopUserAgent) "View mobile site" else "View desktop site") },
                            leadingIcon = {
                                Icon(
                                    if (desktopUserAgent) Icons.Outlined.Smartphone else Icons.Outlined.DesktopWindows,
                                    null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = { overflowExpanded = false; onToggleDesktopUa() }
                        )
                        DropdownMenuItem(
                            text = { Text(if (floatingWindowEnabled) "Close floating window" else "Floating window") },
                            leadingIcon = { Icon(Icons.Outlined.WebAsset, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onToggleFloating() }
                        )
                        DropdownMenuItem(
                            text = { Text("Picture in picture") },
                            leadingIcon = { Icon(Icons.Outlined.PictureInPictureAlt, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onEnterPip() }
                        )
                        HorizontalDivider(color = edge.divider)
                        DropdownMenuItem(
                            text = { Text("Privacy & passwords") },
                            leadingIcon = { Icon(Icons.Outlined.Security, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onOpenDestination(DrawerDestination.PRIVACY) }
                        )
                        DropdownMenuItem(
                            text = { Text("Settings") },
                            leadingIcon = { Icon(Icons.Outlined.Settings, null, modifier = Modifier.size(18.dp)) },
                            onClick = { overflowExpanded = false; onOpenDestination(DrawerDestination.SETTINGS) }
                        )
                    }
                }
            }
        }

        // Single clean hairline separator (or 2dp Fluent Blue loading bar)
        if (focusedTab?.isLoading == true) {
            LinearProgressIndicator(
                progress = { (focusedTab.progress / 100f).coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = edge.accent,
                trackColor = edge.divider.copy(alpha = 0.4f)
            )
        } else {
            HorizontalDivider(thickness = 1.dp, color = edge.divider)
        }
    }
}
