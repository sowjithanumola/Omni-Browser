package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.BrowserMode
import com.example.engine.BrowserEngineRegistry
import com.example.ui.theme.LocalEdgeColors

@Composable
fun BrowserModesScreen(
    activeMode: BrowserMode,
    onSelectMode: (BrowserMode) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val edge = LocalEdgeColors.current

    Column(modifier = Modifier.fillMaxSize().background(edge.pageCanvas)) {
        ScreenHeaderBar(title = "Profiles & modes", onBack = onBack)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "intro") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Choose a browsing profile preset",
                        style = MaterialTheme.typography.titleMedium,
                        color = edge.textPrimary
                    )
                    Text(
                        text = BrowserEngineRegistry.activeEngine.transparencyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = edge.textSecondary
                    )
                }
            }

            item(key = "list_hdr") {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = edge.toolbar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        BrowserMode.entries.forEachIndexed { index, mode ->
                            val selected = mode == activeMode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectMode(mode) }
                                    .padding(horizontal = 18.dp, vertical = 14.dp)
                                    .testTag("select_mode_${mode.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(mode.accentColor)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = edge.textPrimary
                                    )
                                    Text(
                                        text = "${mode.defaultSearchEngine.displayName} - ${mode.defaultTabLayout.label}" +
                                            if (mode.defaultPrivate) " - InPrivate by default" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = edge.textSecondary
                                    )
                                }
                                if (selected) {
                                    Icon(Icons.Outlined.Check, "Active", tint = edge.accent, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (index < BrowserMode.entries.lastIndex) {
                                HorizontalDivider(thickness = 0.5.dp, color = edge.divider, modifier = Modifier.padding(start = 44.dp))
                            }
                        }
                    }
                }
            }

            item(key = "engine_info") {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = edge.toolbar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Rendering engine", style = MaterialTheme.typography.titleSmall, color = edge.textPrimary)
                        Text(
                            text = "${BrowserEngineRegistry.activeEngine.displayName} (${BrowserEngineRegistry.activeEngine.vendorNote})",
                            style = MaterialTheme.typography.bodySmall,
                            color = edge.textSecondary
                        )
                        BrowserEngineRegistry.plannedEngines.forEach { planned ->
                            Text(
                                text = "Planned slot: ${planned.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = edge.textTertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenHeaderBar(
    title: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    val edge = LocalEdgeColors.current
    Surface(color = edge.toolbar) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("screen_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to browser",
                        tint = edge.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = edge.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                actions()
            }
            HorizontalDivider(thickness = 1.dp, color = edge.divider)
        }
    }
}
