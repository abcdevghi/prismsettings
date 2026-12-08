package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = PrismPrimaryDark,
    onPrimary = PrismOnPrimaryDark,
    primaryContainer = PrismPrimaryContainerDark,
    onPrimaryContainer = PrismOnPrimaryContainerDark,
    secondary = PrismSecondaryDark,
    onSecondary = PrismOnSecondaryDark,
    secondaryContainer = PrismSecondaryContainerDark,
    onSecondaryContainer = PrismOnSecondaryContainerDark,
    tertiary = PrismTertiaryDark,
    onTertiary = PrismOnTertiaryDark,
    tertiaryContainer = PrismTertiaryContainerDark,
    onTertiaryContainer = PrismOnTertiaryContainerDark,
    error = PrismErrorDark,
    onError = PrismOnErrorDark,
    errorContainer = PrismErrorContainerDark,
    onErrorContainer = PrismOnErrorContainerDark,
    background = PrismBackgroundDark,
    onBackground = PrismOnSurfaceDark,
    surface = PrismSurfaceDark,
    onSurface = PrismOnSurfaceDark,
    onSurfaceVariant = PrismOnSurfaceVariantDark,
    surfaceContainerLowest = PrismSurfaceContainerLowestDark,
    surfaceContainerLow = PrismSurfaceContainerLowDark,
    surfaceContainer = PrismSurfaceContainerDark,
    surfaceContainerHigh = PrismSurfaceContainerHighDark,
    surfaceContainerHighest = PrismSurfaceContainerHighestDark,
    outline = PrismOutlineDark,
    outlineVariant = PrismOutlineVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrismPrimaryLight,
    onPrimary = PrismOnPrimaryLight,
    primaryContainer = PrismPrimaryContainerLight,
    onPrimaryContainer = PrismOnPrimaryContainerLight,
    secondary = PrismSecondaryLight,
    onSecondary = PrismOnSecondaryLight,
    secondaryContainer = PrismSecondaryContainerLight,
    onSecondaryContainer = PrismOnSecondaryContainerLight,
    tertiary = PrismTertiaryLight,
    onTertiary = PrismOnTertiaryLight,
    tertiaryContainer = PrismTertiaryContainerLight,
    onTertiaryContainer = PrismOnTertiaryContainerLight,
    error = PrismErrorLight,
    onError = PrismOnErrorLight,
    errorContainer = PrismErrorContainerLight,
    onErrorContainer = PrismOnErrorContainerLight,
    background = PrismBackgroundLight,
    onBackground = PrismOnSurfaceLight,
    surface = PrismSurfaceLight,
    onSurface = PrismOnSurfaceLight,
    onSurfaceVariant = PrismOnSurfaceVariantLight,
    surfaceContainerLowest = PrismSurfaceContainerLowestLight,
    surfaceContainerLow = PrismSurfaceContainerLowLight,
    surfaceContainer = PrismSurfaceContainerLight,
    surfaceContainerHigh = PrismSurfaceContainerHighLight,
    surfaceContainerHighest = PrismSurfaceContainerHighestLight,
    outline = PrismOutlineLight,
    outlineVariant = PrismOutlineVariantLight
)

val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PrismSettingsTheme(
    themeMode: String = "SYSTEM",
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = ExpressiveShapes,
        content = content
    )
}
