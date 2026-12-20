package com.niki.player

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val AlbRed = Color(0xFFE41E20)
val KosBlue = Color(0xFF244AA5)
val Gold = Color(0xFFD0A650)
val BgTop = Color(0xFF0B0F1A)
val BgBottom = Color(0xFF1B0A10)

@Composable
fun NikiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Gold,
            onPrimary = Color.Black,
            secondary = AlbRed,
            background = BgTop,
            surface = Color(0xFF151A28),
            onSurface = Color.White,
            onBackground = Color.White
        ),
        content = content
    )
}
