package com.example.fitnesstrackerapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.fitnesstrackerapp.ui.theme.GlassBg
import com.example.fitnesstrackerapp.ui.theme.GlassBorder

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()

    val backgroundBrush = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                Color(0x22FFFFFF),
                Color(0x05FFFFFF)
            )
        } else {
            listOf(
                Color(0x1500E5FF),
                Color(0x0A00E5FF)
            )
        }
    )

    val borderBrush = Brush.linearGradient(
        colors = if (isDark) {
            listOf(
                GlassBorder,
                Color(0x0500E5FF)
            )
        } else {
            listOf(
                Color(0x66008080),
                Color(0x11008080)
            )
        }
    )

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(cornerRadius),
                clip = false
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                color = if (isDark) GlassBg else Color(0xBBFFFFFF),
                shape = RoundedCornerShape(cornerRadius)
            )
            .background(
                brush = backgroundBrush,
                shape = RoundedCornerShape(cornerRadius)
            )
            .border(
                width = borderWidth,
                brush = borderBrush,
                shape = RoundedCornerShape(cornerRadius)
            )
            .padding(16.dp)
    ) {
        content()
    }
}
