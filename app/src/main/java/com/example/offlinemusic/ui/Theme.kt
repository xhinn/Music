package com.example.offlinemusic.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

val Bg = Color(0xFF08080B)
val Accent = Color(0xFFFF375F)
val AccentSoft = Color(0xFFFF5A7D)
val TextSecondary = Color(0xFFA1A1AC)
val GlassFill = Color(0x17FFFFFF)
val GlassStroke = Color(0x24FFFFFF)

@Composable
fun MusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent, background = Bg, surface = Bg,
            onBackground = Color.White, onSurface = Color.White,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White, content = content)
    }
}

/** Efek "kaca": lapisan transparan + garis tepi tipis. */
fun Modifier.glass(shape: Shape = RoundedCornerShape(24.dp)): Modifier =
    this.clip(shape).background(GlassFill).border(1.dp, GlassStroke, shape)

@Composable
fun AppBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .background(Bg)
            .drawBehind {
                drawRect(
                    Brush.radialGradient(
                        listOf(Accent.copy(alpha = .30f), Color.Transparent),
                        center = Offset(size.width * .15f, 0f), radius = size.width,
                    ),
                )
                drawRect(
                    Brush.radialGradient(
                        listOf(Color(0xFF5E5CE6).copy(alpha = .28f), Color.Transparent),
                        center = Offset(size.width, 0f), radius = size.width * .9f,
                    ),
                )
            },
        content = content,
    )
}
