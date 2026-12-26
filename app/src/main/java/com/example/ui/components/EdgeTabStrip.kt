package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ViewSidebar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.TabItem

/**
 * Authentic Microsoft Edge-inspired horizontal tab strip resting on a calm Mica frame.
 * The active tab seamlessly connects downward into the toolbar surface.
 */
@Composable
fun EdgeTabStrip(
    tabs: List<TabItem>,
    activeTabId: String,
    faviconsByTab: Map<String, Bitmap>,
    compactMode: Boolean,
    isWideLayout: Boolean,
    useVerticalTabs: Boolean,
    isPrivate: Boolean,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: () -> Unit,
    onToggleVerticalTabs: () -> Unit,
    onOpenTabOverview: () -> Unit
) {
    val edge = LocalEdgeColors.current
    val stripHeight = if (compactMode) 40.dp else 44.dp
    val scrollState = rememberScrollState()

    Surface(
        color = edge.chromeFrame,
        modifier = Modifier
            .fillMaxWidth()
            .height(stripHeight)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(start = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Vertical tabs switcher button (Edge's signature top-left control)
            if (isWideLayout) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(bottom = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onToggleVerticalTabs,
                        modifier = Modifier.testTag("toggle_sidebar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ViewSidebar,
                            contentDescription = "Toggle vertical tabs",
                            tint = if (useVerticalTabs) edge.accent else edge.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (isPrivate) {
                Surface(
                    color = edge.accentTint,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(end = 6.dp, bottom = 10.dp)
                ) {
                    Text(
                        text = "InPrivate",
                        style = MaterialTheme.typography.labelSmall,
                        color = edge.accent,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Scrollable horizontal tab items + trailing '+' button
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .horizontalScroll(scrollState)
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isActive = tab.id == activeTabId
                    val nextTabIsActive = index + 1 < tabs.size && tabs[index + 1].id == activeTabId
                    val showTrailingDivider = !isActive && !nextTabIsActive && index < tabs.lastIndex

                    EdgeHorizontalTab(
                        tab = tab,
                        isActive = isActive,
                        favicon = faviconsByTab[tab.id],
                        showTrailingDivider = showTrailingDivider,
                        compactMode = compactMode,
                        onSelect = { onSelectTab(tab.id) },
                        onClose = { onCloseTab(tab.id) }
                    )
                }

                // Inline New Tab '+' button right next to tabs
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = 2.dp, bottom = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = onNewTab,
                        modifier = Modifier.testTag("strip_new_tab_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "New tab",
                            tint = edge.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Tab Overview / Preview Switcher button (right corner)
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(bottom = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenTabOverview)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                        .testTag("open_tab_overview_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, edge.textSecondary)
                    ) {
                        Text(
                            text = if (tabs.size > 99) "99+" else tabs.size.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = edge.textPrimary,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EdgeHorizontalTab(
    tab: TabItem,
    isActive: Boolean,
    favicon: Bitmap?,
    showTrailingDivider: Boolean,
    compactMode: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit
) {
    val edge = LocalEdgeColors.current
    val tabShape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
    val minW = if (tab.isPinned) 56.dp else if (compactMode) 136.dp else 156.dp
    val maxW = if (tab.isPinned) 64.dp else 224.dp

    Row(
        modifier = Modifier.fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(min = minW, max = maxW)
                .clip(tabShape)
                .background(if (isActive) edge.toolbar else Color.Transparent)
                .clickable(onClick = onSelect)
                .testTag("tab_item_${tab.id}"),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = if (tab.isPinned) 10.dp else 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FaviconImage(
                    bitmap = favicon,
                    isHome = tab.isHome,
                    isPrivate = tab.isPrivate,
                    size = 15.dp
                )
                if (!tab.isPinned) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tab.title.ifBlank { "New tab" },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
                        ),
                        color = if (isActive) edge.textPrimary else edge.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isActive || !compactMode) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(4.dp))
                                .clickable(onClick = onClose)
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close tab",
                                tint = if (isActive) edge.textSecondary else edge.textTertiary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                }
            }
        }

        if (showTrailingDivider) {
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(edge.divider)
            )
        }
    }
}
