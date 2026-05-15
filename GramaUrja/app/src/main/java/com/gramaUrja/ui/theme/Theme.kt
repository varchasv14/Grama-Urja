package com.gramaUrja.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Grama-Urja green-first palette — optimised for outdoor readability
val Green700   = Color(0xFF388E3C)
val Green800   = Color(0xFF2E7D32)
val Green900   = Color(0xFF1B5E20)
val GreenLight = Color(0xFFE8F5E9)
val GreenAccent= Color(0xFF69F0AE)

val RedStrong  = Color(0xFFC62828)
val RedLight   = Color(0xFFFFEBEE)

val SlateText  = Color(0xFF1A237E)
val SlateGray  = Color(0xFF37474F)
val Surface    = Color(0xFFF5F5F5)
val White      = Color(0xFFFFFFFF)

private val LightColorScheme = lightColorScheme(
    primary          = Green700,
    onPrimary        = White,
    primaryContainer = GreenLight,
    onPrimaryContainer = Green900,
    secondary        = SlateGray,
    onSecondary      = White,
    background       = Surface,
    onBackground     = SlateText,
    surface          = White,
    onSurface        = SlateText,
    error            = RedStrong,
    onError          = White,
    errorContainer   = RedLight,
    onErrorContainer = RedStrong
)

private val DarkColorScheme = darkColorScheme(
    primary          = GreenAccent,
    onPrimary        = Green900,
    primaryContainer = Green800,
    onPrimaryContainer = GreenLight,
    secondary        = GreenLight,
    onSecondary      = Green900,
    background       = Color(0xFF121212),
    onBackground     = Color(0xFFE0E0E0),
    surface          = Color(0xFF1E1E1E),
    onSurface        = Color(0xFFE0E0E0),
    error            = Color(0xFFEF9A9A),
    onError          = RedStrong
)

@Composable
fun GramaUrjaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
