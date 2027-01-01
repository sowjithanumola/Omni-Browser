package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerticalSplit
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.ClosedTabEntity
import com.example.engine.WebViewEngineController
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.TabGroup
import com.example.viewmodel.TabItem

/**
 * Refined Microsoft Edge-style Vertical Tabs rail.
 * Rests cleanly on the soft chrome frame with real favicons and calm active state.
 */
@Composable
fun VerticalTabSidebar(
    tabs: List<TabItem>,
    tabGroups: List<TabGroup>,
    activeTabId: String,
    faviconsByTab: Map<String, Bitmap>,
    searchQuery: String,
    closedTabs: List<ClosedTabEntity>,
    modifier: Modifier = Modifier,
    onSearchQueryChange: (String) -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onPinTab: (String) -> Unit,
    onDuplicateTab: (String) -> Unit,
    onOpenTabInSplit: (String) -> Unit,
    onAssignTabToGroup: (String, String?) -> Unit,
    onMoveTab: (Int, Int) -> Unit,
    onCreateTab: () -> Unit,
    onCreateGroup: (String, Long) -> Unit,
    onToggleGroupCollapsed: (String) -> Unit,
    onReopenClosedTab: (ClosedTabEntity) -> Unit
) {
    val edge = LocalEdgeColors.current
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showClosedTabs by remember { mutableStateOf(false) }
    var draggedTabId by remember { mutableStateOf<String?>(null) }
    var dragAccumulatedY by remember { mutableFloatStateOf(0f) }

    val filteredTabs = remember(tabs, searchQuery) {
        if (searchQuery.isBlank()) tabs
        else {
            val q = searchQuery.trim().lowercase()
            tabs.filter { it.title.lowercase().contains(q) || it.url.lowercase().contains(q) }
        }
    }

    val pinnedTabs = remember(filteredTabs) { filteredTabs.filter { it.isPinned } }
    val unpinnedTabs = remember(filteredTabs) { filteredTabs.filterNot { it.isPinned } }

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(248.dp),
        color = edge.chromeFrame
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Minimal header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tabs",
                    style = MaterialTheme.typography.titleMedium,
                    color = edge.textPrimary
                )
                IconButton(onClick = { showCreateGroupDialog = true }) {
                    Icon(
                        imageVector = Icons.Outlined.CreateNewFolder,
                        contentDescription = "New tab group",
                        tint = edge.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Quiet search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                placeholder = { Text("Search tabs", style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, modifier = Modifier.size(15.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Outlined.Close, "Clear", modifier = Modifier.size(15.dp))
                        }
                    }
                },
                shape = RoundedCornerShape(8.dp),
                textStyle = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("tab_search_input")
            )

            // Subtle inline "+ New tab" row (like Edge vertical tabs)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onCreateTab)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("sidebar_new_tab_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = edge.textSecondary, modifier = Modifier.size(18.dp))
                Text("New tab", style = MaterialTheme.typography.bodyMedium, color = edge.textPrimary)
            }

            HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(horizontal = 10.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (pinnedTabs.isNotEmpty()) {
                    item(key = "hdr_pinned") {
                        Text(
                            text = "Pinned",
                            style = MaterialTheme.typography.labelSmall,
                            color = edge.textTertiary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    items(pinnedTabs, key = { "pin_${it.id}" }) { tab ->
                        val sectionIdx = pinnedTabs.indexOfFirst { it.id == tab.id }
                        VerticalTabRow(
                            tab = tab,
                            isActive = tab.id == activeTabId,
                            favicon = faviconsByTab[tab.id],
                            tabGroups = tabGroups,
                            isDragging = draggedTabId == tab.id,
                            dragOffsetY = if (draggedTabId == tab.id) dragAccumulatedY else 0f,
                            dragEnabled = searchQuery.isBlank(),
                            onSelect = { onSelectTab(tab.id) },
                            onClose = { onCloseTab(tab.id) },
                            onPin = { onPinTab(tab.id) },
                            onDuplicate = { onDuplicateTab(tab.id) },
                            onOpenInSplit = { onOpenTabInSplit(tab.id) },
                            onAssignGroup = { onAssignTabToGroup(tab.id, it) },
                            onDragStart = { draggedTabId = tab.id; dragAccumulatedY = 0f },
                            onDragDelta = { delta ->
                                dragAccumulatedY += delta
                                if (dragAccumulatedY > 56f && sectionIdx in 0 until pinnedTabs.lastIndex) {
                                    val from = tabs.indexOfFirst { it.id == tab.id }
                                    val to = tabs.indexOfFirst { it.id == pinnedTabs[sectionIdx + 1].id }
                                    if (from >= 0 && to >= 0) onMoveTab(from, to)
                                    dragAccumulatedY = 0f
                                } else if (dragAccumulatedY < -56f && sectionIdx > 0) {
                                    val from = tabs.indexOfFirst { it.id == tab.id }
                                    val to = tabs.indexOfFirst { it.id == pinnedTabs[sectionIdx - 1].id }
                                    if (from >= 0 && to >= 0) onMoveTab(from, to)
                                    dragAccumulatedY = 0f
                                }
                            },
                            onDragEnd = { draggedTabId = null; dragAccumulatedY = 0f }
                        )
                    }
                }

                tabGroups.forEach { group ->
                    val groupTabs = unpinnedTabs.filter { it.groupId == group.id }
                    if (groupTabs.isNotEmpty()) {
                        item(key = "grp_${group.id}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onToggleGroupCollapsed(group.id) }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(group.colorHex))
                                )
                                Text(
                                    text = "${group.name} (${groupTabs.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = edge.textSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    if (group.isCollapsed) Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess,
                                    contentDescription = null,
                                    tint = edge.textTertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        if (!group.isCollapsed) {
                            items(groupTabs, key = { "g_${group.id}_${it.id}" }) { tab ->
                                val sectionIdx = groupTabs.indexOfFirst { it.id == tab.id }
                                VerticalTabRow(
                                    tab = tab,
                                    isActive = tab.id == activeTabId,
                                    favicon = faviconsByTab[tab.id],
                                    tabGroups = tabGroups,
                                    isDragging = draggedTabId == tab.id,
                                    dragOffsetY = if (draggedTabId == tab.id) dragAccumulatedY else 0f,
                                    dragEnabled = searchQuery.isBlank(),
                                    onSelect = { onSelectTab(tab.id) },
                                    onClose = { onCloseTab(tab.id) },
                                    onPin = { onPinTab(tab.id) },
                                    onDuplicate = { onDuplicateTab(tab.id) },
                                    onOpenInSplit = { onOpenTabInSplit(tab.id) },
                                    onAssignGroup = { onAssignTabToGroup(tab.id, it) },
                                    onDragStart = { draggedTabId = tab.id; dragAccumulatedY = 0f },
                                    onDragDelta = { delta ->
                                        dragAccumulatedY += delta
                                        if (dragAccumulatedY > 56f && sectionIdx in 0 until groupTabs.lastIndex) {
                                            val from = tabs.indexOfFirst { it.id == tab.id }
                                            val to = tabs.indexOfFirst { it.id == groupTabs[sectionIdx + 1].id }
                                            if (from >= 0 && to >= 0) onMoveTab(from, to)
                                            dragAccumulatedY = 0f
                                        } else if (dragAccumulatedY < -56f && sectionIdx > 0) {
                                            val from = tabs.indexOfFirst { it.id == tab.id }
                                            val to = tabs.indexOfFirst { it.id == groupTabs[sectionIdx - 1].id }
                                            if (from >= 0 && to >= 0) onMoveTab(from, to)
                                            dragAccumulatedY = 0f
                                        }
                                    },
                                    onDragEnd = { draggedTabId = null; dragAccumulatedY = 0f }
                                )
                            }
                        }
                    }
                }

                val ungrouped = unpinnedTabs.filter { tab -> tab.groupId == null || tabGroups.none { it.id == tab.groupId } }
                items(ungrouped, key = { "t_${it.id}" }) { tab ->
                    val sectionIdx = ungrouped.indexOfFirst { it.id == tab.id }
                    VerticalTabRow(
                        tab = tab,
                        isActive = tab.id == activeTabId,
                        favicon = faviconsByTab[tab.id],
                        tabGroups = tabGroups,
                        isDragging = draggedTabId == tab.id,
                        dragOffsetY = if (draggedTabId == tab.id) dragAccumulatedY else 0f,
                        dragEnabled = searchQuery.isBlank(),
                        onSelect = { onSelectTab(tab.id) },
                        onClose = { onCloseTab(tab.id) },
                        onPin = { onPinTab(tab.id) },
                        onDuplicate = { onDuplicateTab(tab.id) },
                        onOpenInSplit = { onOpenTabInSplit(tab.id) },
                        onAssignGroup = { onAssignTabToGroup(tab.id, it) },
                        onDragStart = { draggedTabId = tab.id; dragAccumulatedY = 0f },
                        onDragDelta = { delta ->
                            dragAccumulatedY += delta
                            if (dragAccumulatedY > 56f && sectionIdx in 0 until ungrouped.lastIndex) {
                                val from = tabs.indexOfFirst { it.id == tab.id }
                                val to = tabs.indexOfFirst { it.id == ungrouped[sectionIdx + 1].id }
                                if (from >= 0 && to >= 0) onMoveTab(from, to)
                                dragAccumulatedY = 0f
                            } else if (dragAccumulatedY < -56f && sectionIdx > 0) {
                                val from = tabs.indexOfFirst { it.id == tab.id }
                                val to = tabs.indexOfFirst { it.id == ungrouped[sectionIdx - 1].id }
                                if (from >= 0 && to >= 0) onMoveTab(from, to)
                                dragAccumulatedY = 0f
                            }
                        },
                        onDragEnd = { draggedTabId = null; dragAccumulatedY = 0f }
                    )
                }

                if (closedTabs.isNotEmpty()) {
                    item(key = "closed_hdr") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { showClosedTabs = !showClosedTabs }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Restore, null, tint = edge.textTertiary, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Recently closed (${closedTabs.size})",
                                style = MaterialTheme.typography.bodySmall,
                                color = edge.textTertiary
                            )
                        }
                    }
                    if (showClosedTabs) {
                        items(closedTabs.take(5), key = { "c_${it.id}" }) { closed ->
                            Text(
                                text = closed.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = edge.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onReopenClosedTab(closed) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateGroupDialog) {
        var groupName by remember { mutableStateOf("") }
        var selectedColor by remember { mutableStateOf(0xFF0078D4L) }
        val swatches = listOf(0xFF0078D4L, 0xFF0F7B0FL, 0xFF9D5D00L, 0xFFC42B1CL, 0xFF038387L, 0xFF5C6B73L)
        AlertDialog(
            onDismissRequest = { showCreateGroupDialog = false },
            containerColor = edge.surfaceElevated,
            title = { Text("Create tab group") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        singleLine = true,
                        label = { Text("Name") },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        swatches.forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(hex))
                                    .clickable { selectedColor = hex }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateGroup(groupName, selectedColor)
                        showCreateGroupDialog = false
                    },
                    enabled = groupName.isNotBlank(),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showCreateGroupDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun VerticalTabRow(
    tab: TabItem,
    isActive: Boolean,
    favicon: Bitmap?,
    tabGroups: List<TabGroup>,
    isDragging: Boolean,
    dragOffsetY: Float,
    dragEnabled: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    onPin: () -> Unit,
    onDuplicate: () -> Unit,
    onOpenInSplit: () -> Unit,
    onAssignGroup: (String?) -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val edge = LocalEdgeColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 1f else 0f)
            .graphicsLayer { translationY = dragOffsetY }
            .then(
                if (dragEnabled) {
                    Modifier.pointerInput(tab.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { onDragStart() },
                            onDrag = { change, amount ->
                                change.consume()
                                onDragDelta(amount.y)
                            },
                            onDragEnd = { onDragEnd() },
                            onDragCancel = { onDragEnd() }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onSelect),
        color = when {
            isDragging || isActive -> edge.toolbar
            else -> Color.Transparent
        },
        shadowElevation = if (isActive && !edge.isDark) 1.dp else 0.dp,
        border = if (isActive && edge.isDark) BorderStroke(0.5.dp, edge.divider) else null,
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FaviconImage(
                bitmap = favicon,
                isHome = tab.isHome,
                isPrivate = tab.isPrivate,
                size = 16.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tab.title.ifBlank { "New tab" },
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
                    ),
                    color = if (isActive) edge.textPrimary else edge.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tab.isSuspended) {
                    Text("Sleeping", style = MaterialTheme.typography.labelSmall, color = edge.textTertiary)
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Outlined.MoreHoriz, "Tab menu", tint = edge.textTertiary, modifier = Modifier.size(16.dp))
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier.background(edge.surfaceElevated)
                ) {
                    DropdownMenuItem(
                        text = { Text(if (tab.isPinned) "Unpin tab" else "Pin tab") },
                        leadingIcon = { Icon(Icons.Outlined.PushPin, null, modifier = Modifier.size(17.dp)) },
                        onClick = { menuExpanded = false; onPin() }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplicate") },
                        leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(17.dp)) },
                        onClick = { menuExpanded = false; onDuplicate() }
                    )
                    DropdownMenuItem(
                        text = { Text("Open in split screen") },
                        leadingIcon = { Icon(Icons.Outlined.VerticalSplit, null, modifier = Modifier.size(17.dp)) },
                        onClick = { menuExpanded = false; onOpenInSplit() }
                    )
                    HorizontalDivider(color = edge.divider)
                    tabGroups.forEach { grp ->
                        DropdownMenuItem(
                            text = { Text("Move to ${grp.name}") },
                            onClick = { menuExpanded = false; onAssignGroup(grp.id) }
                        )
                    }
                    if (tab.groupId != null) {
                        DropdownMenuItem(
                            text = { Text("Remove from group") },
                            onClick = { menuExpanded = false; onAssignGroup(null) }
                        )
                    }
                }
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, "Close tab", tint = edge.textTertiary, modifier = Modifier.size(15.dp))
            }
        }
    }
}
