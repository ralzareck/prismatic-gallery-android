package fr.ralzareck.prismaticgallery.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt

@Composable
fun ColorSwatch(hex: String?, modifier: Modifier = Modifier) {
    val color = runCatching {
        Color((hex ?: "#FF888888").toColorInt())
    }.getOrDefault(Color.Gray)
    Box(modifier.size(36.dp).clip(RoundedCornerShape(6.dp)).background(color))
}