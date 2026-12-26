package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalEdgeColors

@Composable
fun FaviconImage(
    bitmap: Bitmap?,
    isHome: Boolean = false,
    isPrivate: Boolean = false,
    fallbackLetter: String? = null,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val edge = LocalEdgeColors.current
    val imageBitmap = remember(bitmap) { bitmap?.asImageBitmap() }

    when {
        imageBitmap != null -> {
            Image(
                bitmap = imageBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(3.dp))
            )
        }
        isPrivate && isHome -> {
            Icon(
                imageVector = Icons.Outlined.VisibilityOff,
                contentDescription = null,
                tint = edge.accent,
                modifier = modifier.size(size)
            )
        }
        isHome -> {
            Icon(
                imageVector = Icons.Outlined.Home,
                contentDescription = null,
                tint = edge.textSecondary,
                modifier = modifier.size(size)
            )
        }
        !fallbackLetter.isNullOrBlank() -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(4.dp))
                    .background(edge.hoverNeutral),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fallbackLetter.take(1).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = edge.textPrimary
                )
            }
        }
        else -> {
            Icon(
                imageVector = Icons.Outlined.Language,
                contentDescription = null,
                tint = edge.textTertiary,
                modifier = modifier.size(size)
            )
        }
    }
}

@Composable
fun SiteTileIcon(
    bitmap: Bitmap?,
    letter: String,
    tintHex: Long,
    size: Dp = 44.dp
) {
    val imageBitmap = remember(bitmap) { bitmap?.asImageBitmap() }
    val edge = LocalEdgeColors.current

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(if (edge.isDark) Color(0xFF2B2E33) else Color.White),
        contentAlignment = Alignment.Center
    ) {
        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size * 0.56f).clip(RoundedCornerShape(4.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(size * 0.58f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(tintHex).copy(alpha = if (edge.isDark) 0.85f else 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }
        }
    }
}
