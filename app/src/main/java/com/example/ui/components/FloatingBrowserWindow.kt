package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.engine.WebViewEngineController
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.TabItem
import kotlin.math.roundToInt

@Composable
fun FloatingBrowserWindow(
    tab: TabItem,
    onPromoteToMain: () -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    val edge = LocalEdgeColors.current
    var offsetX by remember { mutableFloatStateOf(40f) }
    var offsetY by remember { mutableFloatStateOf(80f) }

    Surface(
        modifier = Modifier
            .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
            .width(340.dp)
            .height(420.dp)
            .testTag("floating_browser_window"),
        shape = RoundedCornerShape(10.dp),
        color = edge.toolbar,
        shadowElevation = 10.dp,
        border = BorderStroke(0.5.dp, edge.divider)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(edge.chromeFrame)
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            offsetX += dragAmount.x
                            offsetY += dragAmount.y
                        }
                    }
                    .padding(start = 12.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tab.title.ifBlank { "New tab" },
                        style = MaterialTheme.typography.titleSmall,
                        color = edge.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = WebViewEngineController.extractDisplayHost(tab.url),
                        style = MaterialTheme.typography.labelSmall,
                        color = edge.textTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row {
                    IconButton(onClick = onPromoteToMain) {
                        Icon(Icons.Outlined.OpenInFull, "Open in main tab", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Outlined.Close, "Close", tint = edge.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = edge.divider)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
        }
    }
}
