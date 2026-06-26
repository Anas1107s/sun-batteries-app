package com.anas.sunbatteries.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Brand colours ──────────────────────────────────────────────────────────
val SolarGold   = Color(0xFFFFB300)
val SolarOrange = Color(0xFFFF6D00)
val SolarDark   = Color(0xFF121212)

// ── Dark scheme ────────────────────────────────────────────────────────────
private val DarkColorScheme = darkColorScheme(
    primary          = SolarGold,
    onPrimary        = Color(0xFF121212),
    secondary        = SolarOrange,
    onSecondary      = Color.White,
    background       = Color(0xFF121212),
    onBackground     = Color.White,
    surface          = Color(0xFF1A1A1A),
    onSurface        = Color.White,
    surfaceVariant   = Color(0xFF2A2A2A),
    outline          = Color.White.copy(alpha = 0.12f),
    error            = Color(0xFFFF6B6B),
)

// ── Light scheme ───────────────────────────────────────────────────────────
private val LightColorScheme = lightColorScheme(
    primary          = Color(0xFFB36A00),   // darker gold for legibility on white
    onPrimary        = Color.White,
    secondary        = SolarOrange,
    onSecondary      = Color.White,
    background       = Color(0xFFF8F4EE),   // warm cream
    onBackground     = Color(0xFF1A1000),
    surface          = Color(0xFFFFFFFF),
    onSurface        = Color(0xFF1A1000),
    surfaceVariant   = Color(0xFFF0E8DC),
    outline          = Color(0xFFB36A00).copy(alpha = 0.25f),
    error            = Color(0xFFD32F2F),
)

@Composable
fun SunBatteriesTheme(
    appTheme: AppTheme = ThemePreference.current,
    content: @Composable () -> Unit
) {
    val isDark = when (appTheme) {
        AppTheme.DARK   -> true
        AppTheme.LIGHT  -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content
    )
}