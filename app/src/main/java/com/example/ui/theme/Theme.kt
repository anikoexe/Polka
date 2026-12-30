package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.CustomizationPrefs
import com.example.data.NavBarStyle
import com.example.data.ShelfTheme

val LocalPolkaPalette = staticCompositionLocalOf { CelestialPalette }
val LocalPolkaCustomization = staticCompositionLocalOf { CustomizationPrefs() }

val PolkaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PolkaTheme(
    shelfTheme: ShelfTheme = ShelfTheme.CELESTIAL,
    customizationPrefs: CustomizationPrefs = CustomizationPrefs(),
    content: @Composable () -> Unit
) {
    val palette = paletteFor(shelfTheme)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.surfaceElevated,
            onPrimaryContainer = palette.onBackground,
            secondary = palette.accentSecondary,
            onSecondary = WarmCream,
            secondaryContainer = palette.accentSecondary.copy(alpha = 0.25f),
            onSecondaryContainer = palette.onBackground,
            background = palette.background,
            onBackground = palette.onBackground,
            surface = palette.surface,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.onSurfaceMuted,
            outline = palette.cardBorder
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.surfaceElevated,
            onPrimaryContainer = palette.onBackground,
            secondary = palette.accentSecondary,
            onSecondary = palette.onBackground,
            secondaryContainer = palette.accentSecondary.copy(alpha = 0.18f),
            onSecondaryContainer = palette.onBackground,
            background = palette.background,
            onBackground = palette.onBackground,
            surface = palette.surface,
            onSurface = palette.onSurface,
            surfaceVariant = palette.surfaceElevated,
            onSurfaceVariant = palette.onSurfaceMuted,
            outline = palette.cardBorder
        )
    }

    val lightNavIcons = when (customizationPrefs.navBarStyle) {
        NavBarStyle.CREAM_CLASSIC -> true
        NavBarStyle.DARK_OBSIDIAN -> false
        NavBarStyle.FLOATING_PILL -> !palette.isDark
        NavBarStyle.THEME_GLASS -> !palette.isDark
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !palette.isDark
                controller.isAppearanceLightNavigationBars = lightNavIcons
            }
        }
    }

    CompositionLocalProvider(
        LocalPolkaPalette provides palette,
        LocalPolkaCustomization provides customizationPrefs
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PolkaTypography,
            shapes = PolkaShapes,
            content = content
        )
    }
}
