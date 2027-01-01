package com.example.ui.components

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.BrowserPreferences
import com.example.engine.TabEngineConfig
import com.example.engine.WebViewEngineController
import com.example.ui.theme.LocalEdgeColors
import com.example.viewmodel.TabItem

@Composable
fun WebViewPane(
    tab: TabItem,
    preferences: BrowserPreferences,
    engineController: WebViewEngineController,
    buildConfig: (TabItem) -> TabEngineConfig,
    protectedTabIds: Set<String> = emptySet(),
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val edge = LocalEdgeColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(edge.pageCanvas)
    ) {
        key(tab.id) {
            AndroidView(
                factory = {
                    val webView = engineController.getOrCreateWebView(
                        tabId = tab.id,
                        initialUrl = tab.url,
                        config = buildConfig(tab),
                        maxActiveWebViews = preferences.maxActiveWebViews,
                        protectedTabIds = protectedTabIds
                    )
                    (webView.parent as? ViewGroup)?.removeView(webView)
                    webView.layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    webView
                },
                update = { _ -> },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (tab.loadError != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(edge.pageCanvas)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = edge.textSecondary, modifier = Modifier.size(32.dp))
                    Text("Hmm... can't reach this page", style = MaterialTheme.typography.headlineMedium, color = edge.textPrimary)
                    Text(tab.loadError, style = MaterialTheme.typography.bodyMedium, color = edge.textSecondary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onRetry, shape = RoundedCornerShape(8.dp)) {
                            Icon(Icons.Outlined.Refresh, null, modifier = Modifier.size(16.dp))
                            Text(" Refresh")
                        }
                        OutlinedButton(onClick = onGoHome, shape = RoundedCornerShape(8.dp)) {
                            Text("New tab")
                        }
                    }
                }
            }
        }
    }
}
