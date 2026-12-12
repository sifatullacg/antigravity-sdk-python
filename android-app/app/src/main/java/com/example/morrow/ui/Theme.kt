package com.example.morrow.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Color(0xFF235E53),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB7F1DE),
    onPrimaryContainer = Color(0xFF002019),
    secondary = Color(0xFF4A635B),
    secondaryContainer = Color(0xFFCCE9DE),
    background = Color(0xFFF6F8F5),
    surface = Color(0xFFF6F8F5),
    surfaceVariant = Color(0xFFDCE5DF),
    onSurface = Color(0xFF171D1A),
    onSurfaceVariant = Color(0xFF404944),
    outline = Color(0xFF707A74),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9CD4C1),
    onPrimary = Color(0xFF00382D),
    primaryContainer = Color(0xFF175144),
    onPrimaryContainer = Color(0xFFB7F1DE),
    secondary = Color(0xFFB1CCC0),
    secondaryContainer = Color(0xFF334B42),
    background = Color(0xFF101512),
    surface = Color(0xFF101512),
    surfaceVariant = Color(0xFF3B4942),
    onSurface = Color(0xFFE0E5E1),
    onSurfaceVariant = Color(0xFFBEC9C2),
    outline = Color(0xFF89958E),
)

@Composable
fun MorrowTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dark ->
            dynamicDarkColorScheme(context)
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            dynamicLightColorScheme(context)
        dark -> DarkColors
        else -> LightColors
    }
    MaterialTheme(colorScheme = colors, content = content)
}
