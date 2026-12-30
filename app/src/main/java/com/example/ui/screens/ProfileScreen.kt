package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BookmarkQuote
import com.example.data.CustomizationPrefs
import com.example.data.NavBarStyle
import com.example.data.ShelfTheme
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.ShelfBackground
import com.example.ui.theme.LocalPolkaPalette
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.paletteFor

@Composable
fun ProfileScreen(
    userEmail: String?,
    profile: UserProfile?,
    currentTheme: ShelfTheme,
    customizationPrefs: CustomizationPrefs,
    bookmarksState: UiState<List<BookmarkQuote>>,
    onSelectTheme: (ShelfTheme) -> Unit,
    onUpdateCustomization: (CustomizationPrefs) -> Unit,
    onChangeGoal: (Int) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onLoadStarters: () -> Unit,
    onSignOut: () -> Unit,
    contentBottomPadding: PaddingValues = PaddingValues(bottom = 96.dp)
) {
    val palette = LocalPolkaPalette.current
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val goal = (profile?.readingGoalYearly ?: 24L).toInt().coerceIn(1, 500)
    val initial = (profile?.displayName?.firstOrNull() ?: userEmail?.firstOrNull() ?: 'П').uppercaseChar()

    ShelfBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = contentBottomPadding.calculateBottomPadding() + 26.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text(
                    text = "Профиль",
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.onBackground
                )
            }

            // Account Header Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(palette.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initial.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.onAccent
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile?.displayName?.ifBlank { "Читатель" } ?: "Читатель",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.onBackground
                            )
                            if (!userEmail.isNullOrBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurfaceMuted
                                )
                            }
                        }
                        IconButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("profile_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Выйти из аккаунта",
                                tint = palette.onBackground
                            )
                        }
                    }
                }
            }

            // Shelf Themes Selector (all 8 themes with artwork swatches & fantasy badges!)
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Palette, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Text(
                        text = "Оформление шкафа",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onBackground
                    )
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ShelfTheme.entries.forEach { theme ->
                        val preview = paletteFor(theme)
                        val selected = currentTheme == theme
                        val swatchRes = when (theme) {
                            ShelfTheme.CELESTIAL -> R.drawable.img_celestial_shelf_bg_1798633020205
                            ShelfTheme.CHICKEN_CURRY -> R.drawable.img_theme_dcc_1798636613232
                            ShelfTheme.MAGIC_ACADEMY -> R.drawable.img_theme_academy_1798636612424
                            ShelfTheme.ELVEN_FOREST -> R.drawable.img_theme_elven_1798636613285
                            ShelfTheme.WALNUT -> R.drawable.img_walnut_shelf_bg_1798633021304
                            else -> null
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surface.copy(alpha = 0.88f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (selected) 1.8.dp else 0.8.dp,
                                    color = if (selected) palette.accent else palette.cardBorder,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectTheme(theme) }
                                .testTag("theme_option_${theme.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Rich artwork or gradient swatch
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(preview.background)
                                        .border(1.dp, preview.accent.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                                ) {
                                    if (swatchRes != null) {
                                        AsyncImage(
                                            model = swatchRes,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else if (theme == ShelfTheme.CYBER_ARCHIVE) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(Color(0xFF0A1024), Color(0xFF1F2B52), Color(0xFF33143F))
                                                    )
                                                )
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .background(preview.shelfWoodFront)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 10.dp)
                                            .fillMaxWidth()
                                            .height(1.5.dp)
                                            .background(preview.accent)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = theme.titleRu,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.onBackground,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        if (theme.badgeRu.isNotBlank()) {
                                            Surface(
                                                color = preview.accent.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    text = theme.badgeRu,
                                                    color = if (preview.isDark) preview.accent else palette.accent,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = theme.subtitleRu,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.onSurfaceMuted
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Выбрано",
                                        tint = palette.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Customization Studio (Bottom Nav Bar Style + Visual Toggles!)
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                    Text(
                        text = "Кастомизация интерфейса",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onBackground
                    )
                }
                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Стиль нижней панели",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onBackground
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            NavBarStyle.entries.forEach { style ->
                                val isSelected = customizationPrefs.navBarStyle == style
                                val barPreviewBg = when (style) {
                                    NavBarStyle.CREAM_CLASSIC -> Color(0xFFF5EDE0)
                                    NavBarStyle.FLOATING_PILL -> palette.surface.copy(alpha = 0.9f)
                                    NavBarStyle.DARK_OBSIDIAN -> Color(0xFF141112)
                                    NavBarStyle.THEME_GLASS -> palette.navBarBg
                                }
                                val barPreviewAccent = when (style) {
                                    NavBarStyle.CREAM_CLASSIC -> Color(0xFF7B232D)
                                    NavBarStyle.FLOATING_PILL -> palette.accent
                                    NavBarStyle.DARK_OBSIDIAN -> Color(0xFFE5BE6C)
                                    NavBarStyle.THEME_GLASS -> palette.navBarActive
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.background.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            width = if (isSelected) 1.6.dp else 0.7.dp,
                                            color = if (isSelected) palette.accent else palette.cardBorder,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onUpdateCustomization(customizationPrefs.copy(navBarStyle = style))
                                        }
                                        .testTag("nav_style_${style.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Mini dock preview pill
                                        Box(
                                            modifier = Modifier
                                                .width(56.dp)
                                                .height(26.dp)
                                                .clip(
                                                    if (style == NavBarStyle.FLOATING_PILL) RoundedCornerShape(13.dp)
                                                    else RoundedCornerShape(6.dp)
                                                )
                                                .background(barPreviewBg)
                                                .border(
                                                    0.8.dp,
                                                    barPreviewAccent.copy(alpha = 0.55f),
                                                    if (style == NavBarStyle.FLOATING_PILL) RoundedCornerShape(13.dp)
                                                    else RoundedCornerShape(6.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                repeat(3) { idx ->
                                                    Box(
                                                        Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (idx == 1) barPreviewAccent
                                                                else barPreviewAccent.copy(alpha = 0.35f)
                                                            )
                                                    )
                                                }
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = style.titleRu,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.onBackground,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = style.subtitleRu,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.onSurfaceMuted
                                            )
                                        }
                                        if (isSelected) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        CustomizationToggleRow(
                            title = "Подписи в нижней панели",
                            subtitle = "Показывать названия разделов под иконками",
                            checked = customizationPrefs.showNavLabels,
                            onCheckedChange = {
                                onUpdateCustomization(customizationPrefs.copy(showNavLabels = it))
                            }
                        )
                        CustomizationToggleRow(
                            title = "Оценки на обложках",
                            subtitle = "Золотой бейдж с рейтингом 1–10",
                            checked = customizationPrefs.showRatingBadges,
                            onCheckedChange = {
                                onUpdateCustomization(customizationPrefs.copy(showRatingBadges = it))
                            }
                        )
                        CustomizationToggleRow(
                            title = "Полоски прогресса",
                            subtitle = "Линия чтения или просмотра внизу обложки",
                            checked = customizationPrefs.showProgressBars,
                            onCheckedChange = {
                                onUpdateCustomization(customizationPrefs.copy(showProgressBars = it))
                            }
                        )
                        CustomizationToggleRow(
                            title = "Атмосферные частицы",
                            subtitle = "Искры, звёздочки, светлячки и блики",
                            checked = customizationPrefs.ambientParticles,
                            onCheckedChange = {
                                onUpdateCustomization(customizationPrefs.copy(ambientParticles = it))
                            }
                        )
                        CustomizationToggleRow(
                            title = "Подсветка полок",
                            subtitle = "Мягкое золотое свечение под деревянной полкой",
                            checked = customizationPrefs.shelfGlow,
                            onCheckedChange = {
                                onUpdateCustomization(customizationPrefs.copy(shelfGlow = it))
                            }
                        )
                    }
                }
            }

            // Yearly reading goal stepper
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.surface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Цель по книгам на год",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.onBackground
                            )
                            Text(
                                text = "Отслеживается на главном экране",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.onSurfaceMuted
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (goal > 1) onChangeGoal(goal - 1) },
                                modifier = Modifier.testTag("goal_decrement_button")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Меньше", tint = palette.onBackground)
                            }
                            Text(
                                text = "$goal",
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.accent,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = { if (goal < 500) onChangeGoal(goal + 1) },
                                modifier = Modifier.testTag("goal_increment_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Больше", tint = palette.onBackground)
                            }
                        }
                    }
                }
            }

            // Starter collection button
            item {
                OutlinedButton(
                    onClick = onLoadStarters,
                    shape = RoundedCornerShape(16.dp),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_load_starters_button")
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Добавить коллекцию примеров", color = palette.accent, fontWeight = FontWeight.SemiBold)
                }
            }

            // All Bookmarks & Quotes
            if (bookmarks.isNotEmpty()) {
                item {
                    Text(
                        text = "Все мои цитаты (${bookmarks.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onBackground
                    )
                }
                items(bookmarks, key = { it.id }) { bm ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.7.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FormatQuote,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = buildString {
                                        append(bm.itemTitle)
                                        if (bm.locationLabel.isNotBlank()) append(" · ${bm.locationLabel}")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "«${bm.quoteText}»",
                                    fontFamily = LoraFontFamily,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 13.sp,
                                    color = palette.onBackground
                                )
                            }
                            IconButton(
                                onClick = { onDeleteBookmark(bm.id) },
                                modifier = Modifier.testTag("profile_delete_bookmark_${bm.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Удалить цитату",
                                    tint = palette.onSurfaceMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomizationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalPolkaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.onBackground,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.onSurfaceMuted
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = palette.accent)
        )
    }
}
