package com.example.ui.components

import android.content.ClipData
import android.content.ClipDescription
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DragIndicator
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VerticalSplit
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.engine.WebViewEngineController
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.PanelSlot
import com.example.viewmodel.SplitWorkspaceState
import com.example.viewmodel.TabItem

@Composable
fun SplitScreenWorkspace(
    splitState: SplitWorkspaceState,
    primaryTab: TabItem,
    secondaryTab: TabItem,
    faviconsByTab: Map<String, Bitmap>,
    onSelectPanel: (PanelSlot) -> Unit,
    onUpdateRatio: (Float) -> Unit,
    onSwapPanels: () -> Unit,
    onToggleOrientation: () -> Unit,
    onCloseSplit: () -> Unit,
    onPanelBack: (TabItem) -> Unit,
    onPanelReload: (TabItem) -> Unit,
    onPanelNavigate: (PanelSlot, String) -> Unit,
    panelContent: @Composable (TabItem, PanelSlot) -> Unit
) {
    val edge = LocalEdgeColors.current
    val density = LocalDensity.current

    Column(modifier = Modifier.fillMaxSize().background(edge.chromeFrame)) {
        // Minimal Edge-style split screen control bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Split screen",
                style = MaterialTheme.typography.labelMedium,
                color = edge.textSecondary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSwapPanels, modifier = Modifier.testTag("split_swap_button")) {
                    Icon(Icons.Outlined.SwapHoriz, "Swap panels", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onToggleOrientation, modifier = Modifier.testTag("split_orientation_button")) {
                    Icon(
                        if (splitState.stackVertically) Icons.Outlined.VerticalSplit else Icons.Outlined.ViewAgenda,
                        "Toggle split layout",
                        tint = edge.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onCloseSplit, modifier = Modifier.testTag("split_close_button")) {
                    Icon(Icons.Outlined.Close, "Close split screen", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val totalWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
            val totalHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)

            if (splitState.stackVertically) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SplitPanelFrame(
                        tab = primaryTab,
                        slot = PanelSlot.PRIMARY,
                        favicon = faviconsByTab[primaryTab.id],
                        isActive = splitState.activePanel == PanelSlot.PRIMARY,
                        onFocus = { onSelectPanel(PanelSlot.PRIMARY) },
                        onBack = { onPanelBack(primaryTab) },
                        onReload = { onPanelReload(primaryTab) },
                        onNavigate = { onPanelNavigate(PanelSlot.PRIMARY, it) },
                        modifier = Modifier.weight(splitState.splitRatio).fillMaxWidth(),
                        content = { panelContent(primaryTab, PanelSlot.PRIMARY) }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .pointerInput(splitState.splitRatio, totalHeightPx) {
                                detectVerticalDragGestures { change, dragAmount ->
                                    change.consume()
                                    onUpdateRatio(splitState.splitRatio + dragAmount / totalHeightPx)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(edge.divider)
                        )
                    }
                    SplitPanelFrame(
                        tab = secondaryTab,
                        slot = PanelSlot.SECONDARY,
                        favicon = faviconsByTab[secondaryTab.id],
                        isActive = splitState.activePanel == PanelSlot.SECONDARY,
                        onFocus = { onSelectPanel(PanelSlot.SECONDARY) },
                        onBack = { onPanelBack(secondaryTab) },
                        onReload = { onPanelReload(secondaryTab) },
                        onNavigate = { onPanelNavigate(PanelSlot.SECONDARY, it) },
                        modifier = Modifier.weight(1f - splitState.splitRatio).fillMaxWidth(),
                        content = { panelContent(secondaryTab, PanelSlot.SECONDARY) }
                    )
                }
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    SplitPanelFrame(
                        tab = primaryTab,
                        slot = PanelSlot.PRIMARY,
                        favicon = faviconsByTab[primaryTab.id],
                        isActive = splitState.activePanel == PanelSlot.PRIMARY,
                        onFocus = { onSelectPanel(PanelSlot.PRIMARY) },
                        onBack = { onPanelBack(primaryTab) },
                        onReload = { onPanelReload(primaryTab) },
                        onNavigate = { onPanelNavigate(PanelSlot.PRIMARY, it) },
                        modifier = Modifier.weight(splitState.splitRatio).fillMaxHeight(),
                        content = { panelContent(primaryTab, PanelSlot.PRIMARY) }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(10.dp)
                            .pointerInput(splitState.splitRatio, totalWidthPx) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    onUpdateRatio(splitState.splitRatio + dragAmount / totalWidthPx)
                                }
                            }
                            .testTag("split_divider"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(36.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(edge.divider)
                        )
                    }
                    SplitPanelFrame(
                        tab = secondaryTab,
                        slot = PanelSlot.SECONDARY,
                        favicon = faviconsByTab[secondaryTab.id],
                        isActive = splitState.activePanel == PanelSlot.SECONDARY,
                        onFocus = { onSelectPanel(PanelSlot.SECONDARY) },
                        onBack = { onPanelBack(secondaryTab) },
                        onReload = { onPanelReload(secondaryTab) },
                        onNavigate = { onPanelNavigate(PanelSlot.SECONDARY, it) },
                        modifier = Modifier.weight(1f - splitState.splitRatio).fillMaxHeight(),
                        content = { panelContent(secondaryTab, PanelSlot.SECONDARY) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SplitPanelFrame(
    tab: TabItem,
    slot: PanelSlot,
    favicon: Bitmap?,
    isActive: Boolean,
    onFocus: () -> Unit,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val edge = LocalEdgeColors.current
    var miniUrl by remember(tab.id, tab.url) {
        mutableStateOf(if (tab.isHome) "" else WebViewEngineController.extractDisplayHost(tab.url))
    }
    var isDropTargetHovered by remember { mutableStateOf(false) }

    val dropTarget = remember(slot) {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) { isDropTargetHovered = true }
            override fun onExited(event: DragAndDropEvent) { isDropTargetHovered = false }
            override fun onEnded(event: DragAndDropEvent) { isDropTargetHovered = false }
            override fun onDrop(event: DragAndDropEvent): Boolean {
                isDropTargetHovered = false
                val clip = event.toAndroidDragEvent().clipData ?: return false
                if (clip.itemCount > 0) {
                    val droppedUrl = clip.getItemAt(0).text?.toString()
                    if (!droppedUrl.isNullOrBlank()) {
                        onNavigate(droppedUrl)
                        return true
                    }
                }
                return false
            }
        }
    }

    val borderColor = when {
        isDropTargetHovered -> edge.safeGreen
        isActive -> edge.accent
        else -> edge.divider
    }

    Surface(
        modifier = modifier
            .clickable(onClick = onFocus)
            .dragAndDropTarget(
                shouldStartDragAndDrop = { it.mimeTypes().contains(ClipDescription.MIMETYPE_TEXT_PLAIN) },
                target = dropTarget
            )
            .testTag("split_panel_${slot.name.lowercase()}"),
        shape = RoundedCornerShape(6.dp),
        color = edge.pageCanvas,
        border = BorderStroke(if (isActive || isDropTargetHovered) 1.5.dp else 0.5.dp, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(edge.toolbar)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, enabled = tab.canGoBack) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        "Back",
                        tint = if (tab.canGoBack) edge.textPrimary else edge.textTertiary.copy(alpha = 0.4f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onReload) {
                    Icon(Icons.Outlined.Refresh, "Refresh", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(edge.addressBar)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FaviconImage(bitmap = favicon, isHome = tab.isHome, isPrivate = tab.isPrivate, size = 13.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    BasicTextField(
                        value = miniUrl,
                        onValueChange = { miniUrl = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(color = edge.textPrimary),
                        cursorBrush = SolidColor(edge.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(onGo = { onNavigate(miniUrl) }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .dragAndDropSource(
                            transferData = {
                                DragAndDropTransferData(
                                    clipData = ClipData.newPlainText("omnibrowser_url", tab.url)
                                )
                            }
                        )
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.DragIndicator, "Drag link to other panel", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
        }
    }
}
