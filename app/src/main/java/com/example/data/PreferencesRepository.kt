package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.polkaDataStore: DataStore<Preferences> by preferencesDataStore(name = "polka_prefs")

data class ReaderPrefs(
    val fontSizeSp: Int = 18,
    val lineSpacingMultiplier: Float = 1.6f,
    val theme: ReaderTheme = ReaderTheme.LIGHT
)

data class CustomizationPrefs(
    val navBarStyle: NavBarStyle = NavBarStyle.CREAM_CLASSIC,
    val showNavLabels: Boolean = true,
    val showRatingBadges: Boolean = true,
    val showProgressBars: Boolean = true,
    val ambientParticles: Boolean = true,
    val shelfGlow: Boolean = true
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SHELF_VIEW_MODE = stringPreferencesKey("shelf_view_mode")
        val LOCAL_THEME_CACHE = stringPreferencesKey("local_theme_cache")
        val READER_FONT_SIZE = intPreferencesKey("reader_font_size")
        val READER_LINE_SPACING = floatPreferencesKey("reader_line_spacing")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val NAV_BAR_STYLE = stringPreferencesKey("nav_bar_style")
        val SHOW_NAV_LABELS = booleanPreferencesKey("show_nav_labels")
        val SHOW_RATING_BADGES = booleanPreferencesKey("show_rating_badges")
        val SHOW_PROGRESS_BARS = booleanPreferencesKey("show_progress_bars")
        val AMBIENT_PARTICLES = booleanPreferencesKey("ambient_particles")
        val SHELF_GLOW = booleanPreferencesKey("shelf_glow")
    }

    val shelfViewMode: Flow<ShelfViewMode> = context.polkaDataStore.data.map { prefs ->
        val raw = prefs[Keys.SHELF_VIEW_MODE]
        ShelfViewMode.entries.firstOrNull { it.name == raw } ?: ShelfViewMode.SHOWCASE
    }

    val cachedTheme: Flow<ShelfTheme> = context.polkaDataStore.data.map { prefs ->
        ShelfTheme.safeValueOf(prefs[Keys.LOCAL_THEME_CACHE])
    }

    val readerPrefs: Flow<ReaderPrefs> = context.polkaDataStore.data.map { prefs ->
        val themeRaw = prefs[Keys.READER_THEME]
        ReaderPrefs(
            fontSizeSp = (prefs[Keys.READER_FONT_SIZE] ?: 18).coerceIn(14, 28),
            lineSpacingMultiplier = (prefs[Keys.READER_LINE_SPACING] ?: 1.6f).coerceIn(1.2f, 2.2f),
            theme = ReaderTheme.entries.firstOrNull { it.name == themeRaw } ?: ReaderTheme.LIGHT
        )
    }

    val customizationPrefs: Flow<CustomizationPrefs> = context.polkaDataStore.data.map { prefs ->
        CustomizationPrefs(
            navBarStyle = NavBarStyle.safeValueOf(prefs[Keys.NAV_BAR_STYLE]),
            showNavLabels = prefs[Keys.SHOW_NAV_LABELS] ?: true,
            showRatingBadges = prefs[Keys.SHOW_RATING_BADGES] ?: true,
            showProgressBars = prefs[Keys.SHOW_PROGRESS_BARS] ?: true,
            ambientParticles = prefs[Keys.AMBIENT_PARTICLES] ?: true,
            shelfGlow = prefs[Keys.SHELF_GLOW] ?: true
        )
    }

    suspend fun setShelfViewMode(mode: ShelfViewMode) {
        context.polkaDataStore.edit { it[Keys.SHELF_VIEW_MODE] = mode.name }
    }

    suspend fun setCachedTheme(theme: ShelfTheme) {
        context.polkaDataStore.edit { it[Keys.LOCAL_THEME_CACHE] = theme.name }
    }

    suspend fun updateReaderPrefs(prefs: ReaderPrefs) {
        context.polkaDataStore.edit {
            it[Keys.READER_FONT_SIZE] = prefs.fontSizeSp.coerceIn(14, 28)
            it[Keys.READER_LINE_SPACING] = prefs.lineSpacingMultiplier.coerceIn(1.2f, 2.2f)
            it[Keys.READER_THEME] = prefs.theme.name
        }
    }

    suspend fun updateCustomizationPrefs(prefs: CustomizationPrefs) {
        context.polkaDataStore.edit {
            it[Keys.NAV_BAR_STYLE] = prefs.navBarStyle.name
            it[Keys.SHOW_NAV_LABELS] = prefs.showNavLabels
            it[Keys.SHOW_RATING_BADGES] = prefs.showRatingBadges
            it[Keys.SHOW_PROGRESS_BARS] = prefs.showProgressBars
            it[Keys.AMBIENT_PARTICLES] = prefs.ambientParticles
            it[Keys.SHELF_GLOW] = prefs.shelfGlow
        }
    }
}
