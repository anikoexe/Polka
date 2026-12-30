package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.ShelfTheme

@Immutable
data class PolkaPalette(
    val theme: ShelfTheme,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceOverlay: Color,
    val onBackground: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val accent: Color,
    val accentSecondary: Color,
    val onAccent: Color,
    val shelfWoodTop: Color,
    val shelfWoodFront: Color,
    val shelfWoodBottom: Color,
    val shelfTrim: Color,
    val shelfShadow: Color,
    val navBarBg: Color,
    val navBarContent: Color,
    val navBarActive: Color,
    val navBarActivePill: Color,
    val cardBorder: Color,
    val isDark: Boolean
)

val CelestialPalette = PolkaPalette(
    theme = ShelfTheme.CELESTIAL,
    background = Color(0xFF0B1325),
    surface = Color(0xFF131F3A),
    surfaceElevated = Color(0xFF1B2B4E),
    surfaceOverlay = Color(0xE80D162B),
    onBackground = Color(0xFFF6EFE2),
    onSurface = Color(0xFFF6EFE2),
    onSurfaceMuted = Color(0xFFB5B9C9),
    accent = Color(0xFFE5BE6C),
    accentSecondary = Color(0xFF7B2834),
    onAccent = Color(0xFF1A1308),
    shelfWoodTop = Color(0xFF282D3C),
    shelfWoodFront = Color(0xFF141722),
    shelfWoodBottom = Color(0xFF080A10),
    shelfTrim = Color(0xFFD0A95B),
    shelfShadow = Color(0xB8000000),
    navBarBg = Color(0xFFF5EDE0),
    navBarContent = Color(0xFF5D4D42),
    navBarActive = Color(0xFF7B232D),
    navBarActivePill = Color(0xFFEADBC7),
    cardBorder = Color(0x40E5BE6C),
    isDark = true
)

val WalnutPalette = PolkaPalette(
    theme = ShelfTheme.WALNUT,
    background = Color(0xFF1A110B),
    surface = Color(0xFF281B12),
    surfaceElevated = Color(0xFF352418),
    surfaceOverlay = Color(0xEB1A110B),
    onBackground = Color(0xFFF6ECDD),
    onSurface = Color(0xFFF6ECDD),
    onSurfaceMuted = Color(0xFFC2B09C),
    accent = Color(0xFFE2A858),
    accentSecondary = Color(0xFF8A3E24),
    onAccent = Color(0xFF1E1106),
    shelfWoodTop = Color(0xFF5B3B25),
    shelfWoodFront = Color(0xFF3B2415),
    shelfWoodBottom = Color(0xFF1E1109),
    shelfTrim = Color(0xFFC8924C),
    shelfShadow = Color(0xCC000000),
    navBarBg = Color(0xFFF3E7D7),
    navBarContent = Color(0xFF5E4738),
    navBarActive = Color(0xFF7F2F1B),
    navBarActivePill = Color(0xFFE6D4BC),
    cardBorder = Color(0x44E2A858),
    isDark = true
)

val EmeraldPalette = PolkaPalette(
    theme = ShelfTheme.EMERALD,
    background = Color(0xFF0A1F1B),
    surface = Color(0xFF112E29),
    surfaceElevated = Color(0xFF183D36),
    surfaceOverlay = Color(0xEB0A1F1B),
    onBackground = Color(0xFFF4EFE4),
    onSurface = Color(0xFFF4EFE4),
    onSurfaceMuted = Color(0xFFAABEB8),
    accent = Color(0xFFDFC178),
    accentSecondary = Color(0xFF853340),
    onAccent = Color(0xFF14180F),
    shelfWoodTop = Color(0xFF3A2F24),
    shelfWoodFront = Color(0xFF231B14),
    shelfWoodBottom = Color(0xFF0E0A07),
    shelfTrim = Color(0xFFCAA95D),
    shelfShadow = Color(0xBA000000),
    navBarBg = Color(0xFFF4EFE3),
    navBarContent = Color(0xFF475550),
    navBarActive = Color(0xFF174B40),
    navBarActivePill = Color(0xFFDCE6E0),
    cardBorder = Color(0x40DFC178),
    isDark = true
)

val ParchmentPalette = PolkaPalette(
    theme = ShelfTheme.PARCHMENT,
    background = Color(0xFFF5EDE0),
    surface = Color(0xFFFBF7F0),
    surfaceElevated = Color(0xFFEDE1CE),
    surfaceOverlay = Color(0xF0F5EDE0),
    onBackground = Color(0xFF2A1E16),
    onSurface = Color(0xFF2A1E16),
    onSurfaceMuted = Color(0xFF6E5C4F),
    accent = Color(0xFF7B2430),
    accentSecondary = Color(0xFFC29248),
    onAccent = Color(0xFFFBF5EC),
    shelfWoodTop = Color(0xFFC29B6B),
    shelfWoodFront = Color(0xFF916B43),
    shelfWoodBottom = Color(0xFF65472A),
    shelfTrim = Color(0xFFE0BE8A),
    shelfShadow = Color(0x553A2616),
    navBarBg = Color(0xFFEDE2D1),
    navBarContent = Color(0xFF5D4D42),
    navBarActive = Color(0xFF7B2430),
    navBarActivePill = Color(0xFFE0CEB8),
    cardBorder = Color(0x337B2430),
    isDark = false
)

val ChickenCurryPalette = PolkaPalette(
    theme = ShelfTheme.CHICKEN_CURRY,
    background = Color(0xFF1A0D08),
    surface = Color(0xFF2B160D),
    surfaceElevated = Color(0xFF3E2013),
    surfaceOverlay = Color(0xEC1A0D08),
    onBackground = Color(0xFFFBEEDC),
    onSurface = Color(0xFFFBEEDC),
    onSurfaceMuted = Color(0xFFD6B494),
    accent = Color(0xFFF4A83A),
    accentSecondary = Color(0xFFB83526),
    onAccent = Color(0xFF211004),
    shelfWoodTop = Color(0xFF5A331C),
    shelfWoodFront = Color(0xFF381E10),
    shelfWoodBottom = Color(0xFF1B0D06),
    shelfTrim = Color(0xFFE59A38),
    shelfShadow = Color(0xD4000000),
    navBarBg = Color(0xFF2A140B),
    navBarContent = Color(0xFFCFA984),
    navBarActive = Color(0xFFF6B046),
    navBarActivePill = Color(0xFF4A2314),
    cardBorder = Color(0x55F4A83A),
    isDark = true
)

val MagicAcademyPalette = PolkaPalette(
    theme = ShelfTheme.MAGIC_ACADEMY,
    background = Color(0xFF130E21),
    surface = Color(0xFF201835),
    surfaceElevated = Color(0xFF2D2249),
    surfaceOverlay = Color(0xEB130E21),
    onBackground = Color(0xFFF8F0E5),
    onSurface = Color(0xFFF8F0E5),
    onSurfaceMuted = Color(0xFFC1B4D4),
    accent = Color(0xFFEDCA7A),
    accentSecondary = Color(0xFF7B3B6E),
    onAccent = Color(0xFF1A120A),
    shelfWoodTop = Color(0xFF3E2F4A),
    shelfWoodFront = Color(0xFF251B2E),
    shelfWoodBottom = Color(0xFF120C18),
    shelfTrim = Color(0xFFD6B162),
    shelfShadow = Color(0xCC000000),
    navBarBg = Color(0xFF1D1530),
    navBarContent = Color(0xFFBEB0D1),
    navBarActive = Color(0xFFEDCA7A),
    navBarActivePill = Color(0xFF382856),
    cardBorder = Color(0x4DEDCA7A),
    isDark = true
)

val ElvenForestPalette = PolkaPalette(
    theme = ShelfTheme.ELVEN_FOREST,
    background = Color(0xFF0A1D19),
    surface = Color(0xFF122D27),
    surfaceElevated = Color(0xFF1B3F36),
    surfaceOverlay = Color(0xE80A1D19),
    onBackground = Color(0xFFF4F2E8),
    onSurface = Color(0xFFF4F2E8),
    onSurfaceMuted = Color(0xFFACC6BC),
    accent = Color(0xFFE7D188),
    accentSecondary = Color(0xFF3D7A67),
    onAccent = Color(0xFF0D1D18),
    shelfWoodTop = Color(0xFF47503E),
    shelfWoodFront = Color(0xFF293226),
    shelfWoodBottom = Color(0xFF131A12),
    shelfTrim = Color(0xFFD8C279),
    shelfShadow = Color(0xB8040C09),
    navBarBg = Color(0xFF122B25),
    navBarContent = Color(0xFFA9C3B9),
    navBarActive = Color(0xFFE7D188),
    navBarActivePill = Color(0xFF224B41),
    cardBorder = Color(0x4DE7D188),
    isDark = true
)

val CyberArchivePalette = PolkaPalette(
    theme = ShelfTheme.CYBER_ARCHIVE,
    background = Color(0xFF090B16),
    surface = Color(0xFF12162A),
    surfaceElevated = Color(0xFF1C2240),
    surfaceOverlay = Color(0xEC090B16),
    onBackground = Color(0xFFEDF6F9),
    onSurface = Color(0xFFEDF6F9),
    onSurfaceMuted = Color(0xFF9EAAC9),
    accent = Color(0xFF4CE0D2),
    accentSecondary = Color(0xFFFF5E8A),
    onAccent = Color(0xFF07161B),
    shelfWoodTop = Color(0xFF262D4D),
    shelfWoodFront = Color(0xFF15192E),
    shelfWoodBottom = Color(0xFF0A0C1A),
    shelfTrim = Color(0xFF4CE0D2),
    shelfShadow = Color(0xD803040A),
    navBarBg = Color(0xFF111529),
    navBarContent = Color(0xFF99A5C4),
    navBarActive = Color(0xFF4CE0D2),
    navBarActivePill = Color(0xFF1D2C4A),
    cardBorder = Color(0x4D4CE0D2),
    isDark = true
)

fun paletteFor(theme: ShelfTheme): PolkaPalette = when (theme) {
    ShelfTheme.CELESTIAL -> CelestialPalette
    ShelfTheme.CHICKEN_CURRY -> ChickenCurryPalette
    ShelfTheme.MAGIC_ACADEMY -> MagicAcademyPalette
    ShelfTheme.ELVEN_FOREST -> ElvenForestPalette
    ShelfTheme.CYBER_ARCHIVE -> CyberArchivePalette
    ShelfTheme.WALNUT -> WalnutPalette
    ShelfTheme.EMERALD -> EmeraldPalette
    ShelfTheme.PARCHMENT -> ParchmentPalette
}

val BurgundyPrimary = Color(0xFF7B232D)
val AntiqueGold = Color(0xFFE5BE6C)
val WarmCream = Color(0xFFF6EFE2)
val RatingGold = Color(0xFFF2C261)
val SuccessJade = Color(0xFF5FA886)
