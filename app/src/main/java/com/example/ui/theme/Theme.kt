package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NoorLightColorScheme = lightColorScheme(
    primary = NoorEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6EDE4),
    onPrimaryContainer = NoorEmeraldDark,
    secondary = NoorGold,
    onSecondary = NoorEmeraldDeep,
    secondaryContainer = Color(0xFFF6EBCB),
    onSecondaryContainer = NoorGoldDark,
    tertiary = NoorEmeraldBright,
    onTertiary = Color.White,
    background = NoorCream,
    onBackground = NoorTextDark,
    surface = NoorCreamCard,
    onSurface = NoorTextDark,
    surfaceVariant = NoorSand,
    onSurfaceVariant = NoorTextMuted,
    outline = NoorParchmentBorder,
    outlineVariant = Color(0xFFEAE1CF),
    error = NoorErrorRed,
    onError = Color.White
)

private val NoorDarkColorScheme = darkColorScheme(
    primary = NoorGold,
    onPrimary = NoorEmeraldDeep,
    primaryContainer = NoorEmeraldLight,
    onPrimaryContainer = NoorTextLight,
    secondary = NoorGoldLight,
    onSecondary = NoorEmeraldDeep,
    secondaryContainer = NoorGoldMuted,
    onSecondaryContainer = NoorGoldBright,
    tertiary = NoorSuccessGreen,
    onTertiary = Color.White,
    background = NoorEmeraldDeep,
    onBackground = NoorTextLight,
    surface = NoorEmeraldCardDark,
    onSurface = NoorTextLight,
    surfaceVariant = NoorEmerald,
    onSurfaceVariant = NoorTextLightMuted,
    outline = NoorEmeraldBorder,
    outlineVariant = Color(0xFF174536),
    error = Color(0xFFFF897D),
    onError = Color(0xFF690005)
)

val NoorShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun NoorAlQuranTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NoorDarkColorScheme else NoorLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NoorTypography,
        shapes = NoorShapes,
        content = content
    )
}
