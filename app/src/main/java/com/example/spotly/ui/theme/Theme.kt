package com.example.spotly.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SpotlyOrange,
    secondary = SpotlyGray,
    background = SpotlyBlack,
    surface = SpotlyBlack,
    onPrimary = White,
    onBackground = White,
    onSurface = White
)

@Composable
fun SpotlyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}