package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkQuote
import com.example.data.ItemStatus
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.ShelfBackground
import com.example.ui.components.ShelfCoverCard
import com.example.ui.components.WoodenShelfLedge
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalPolkaPalette
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.ManropeFontFamily

@Composable
fun HomeOverviewScreen(
    itemsState: UiState<List<LibraryItem>>,
    bookmarksState: UiState<List<BookmarkQuote>>,
    profile: UserProfile?,
    onOpenCategory: (MediaCategory) -> Unit,
    onItemClick: (LibraryItem) -> Unit,
    onScanClick: () -> Unit,
    onLoadStarters: () -> Unit,
    contentBottomPadding: PaddingValues = PaddingValues(bottom = 96.dp)
) {
    val palette = LocalPolkaPalette.current
    val allItems = (itemsState as? UiState.Success)?.data.orEmpty()
    val allBookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()

    val recentItems = remember(allItems) {
        allItems.sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
            .take(12)
    }
    val activeItems = remember(allItems) {
        allItems.filter { it.statusEnum == ItemStatus.ACTIVE }
    }
    val genreShelves = remember(allItems) {
        allItems
            .filter { it.genre.trim().isNotBlank() }
            .groupBy { item ->
                // Take primary genre before comma/slash so shelves stay clean
                item.genre.substringBefore(",").substringBefore("/").trim()
                    .replaceFirstChar { it.uppercaseChar() }
            }
            .entries
            .filter { it.key.isNotBlank() }
            .sortedByDescending { it.value.size }
            .take(4)
            .map { it.key to it.value }
    }

    val doneBooksCount = remember(allItems) {
        allItems.count { it.categoryEnum == MediaCategory.BOOK && it.statusEnum == ItemStatus.DONE }
    }
    val goal = (profile?.readingGoalYearly ?: 24L).toInt().coerceAtLeast(1)
    val goalFraction = (doneBooksCount.toFloat() / goal.toFloat()).coerceIn(0f, 1f)

    ShelfBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = contentBottomPadding.calculateBottomPadding() + 26.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Compact luxury header + goal ring + quick scan action
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "С возвращением,",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.accent
                        )
                        Text(
                            text = profile?.displayName?.ifBlank { "Читатель" } ?: "Читатель",
                            style = MaterialTheme.typography.displaySmall,
                            color = palette.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Compact yearly goal ring pill
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = palette.surface.copy(alpha = 0.85f),
                            modifier = Modifier
                                .height(48.dp)
                                .border(0.8.dp, palette.cardBorder, RoundedCornerShape(22.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        drawArc(
                                            color = palette.onSurfaceMuted.copy(alpha = 0.25f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = stroke
                                        )
                                        drawArc(
                                            color = palette.accent,
                                            startAngle = -90f,
                                            sweepAngle = 360f * goalFraction,
                                            useCenter = false,
                                            style = stroke
                                        )
                                    }
                                    Text(
                                        text = "$doneBooksCount",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.onBackground
                                    )
                                }
                                Text(
                                    text = "/ $goal",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.onSurfaceMuted
                                )
                            }
                        }

                        // Quick camera scan button
                        Surface(
                            shape = CircleShape,
                            color = palette.accent,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onScanClick)
                                .testTag("home_scan_banner")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.CameraAlt,
                                    contentDescription = "Сканер обложек",
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Mixed Multi-Category Shelf: Недавно добавленные
            if (recentItems.isNotEmpty()) {
                item {
                    MixedWoodenShelfSection(
                        title = "Недавно добавленные",
                        subtitle = "Из всех разделов вашей коллекции",
                        items = recentItems,
                        showCategoryBadges = true,
                        onItemClick = onItemClick
                    )
                }
            } else {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.surface.copy(alpha = 0.88f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.9.dp, palette.cardBorder, RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onLoadStarters)
                            .testTag("home_load_starters_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.accent)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Заполнить полку примерами",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.onBackground
                                )
                                Text(
                                    text = "Добавим классику, фильмы, сериал и рецепт, чтобы полюбоваться шкафом",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurfaceMuted
                                )
                            }
                        }
                    }
                }
            }

            // Active items wooden shelf
            if (activeItems.isNotEmpty()) {
                item {
                    MixedWoodenShelfSection(
                        title = "Сейчас в процессе",
                        subtitle = "Продолжите с того места, где остановились",
                        items = activeItems,
                        showCategoryBadges = true,
                        onItemClick = onItemClick
                    )
                }
            }

            // Compact category quick-access tiles (horizontal row)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(MediaCategory.entries) { cat ->
                        val count = allItems.count { it.categoryEnum == cat }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = palette.surface.copy(alpha = 0.85f),
                            modifier = Modifier
                                .height(58.dp)
                                .border(0.8.dp, palette.cardBorder, RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onOpenCategory(cat) }
                                .testTag("home_category_${cat.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(cat),
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = cat.pluralRu,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.onBackground,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "$count шт.",
                                        fontSize = 11.sp,
                                        color = palette.onSurfaceMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Auto-grouped genre shelves across ALL categories!
            if (genreShelves.isNotEmpty()) {
                items(genreShelves, key = { it.first }) { (genreTitle, shelfItems) ->
                    MixedWoodenShelfSection(
                        title = genreTitle,
                        subtitle = "Полка жанра · ${shelfItems.size}",
                        items = shelfItems,
                        showCategoryBadges = true,
                        onItemClick = onItemClick
                    )
                }
            }

            // Recent Quotes & Bookmarks
            if (allBookmarks.isNotEmpty()) {
                item {
                    Text(
                        text = "Любимые цитаты",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onBackground
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        allBookmarks.take(3).forEach { quote ->
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = palette.surface.copy(alpha = 0.86f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.8.dp, palette.cardBorder, RoundedCornerShape(18.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.FormatQuote,
                                            contentDescription = null,
                                            tint = palette.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = quote.itemTitle,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.accent
                                        )
                                        if (quote.locationLabel.isNotBlank()) {
                                            Text(
                                                text = " · ${quote.locationLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.onSurfaceMuted
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "«${quote.quoteText}»",
                                        fontFamily = LoraFontFamily,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp,
                                        color = palette.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MixedWoodenShelfSection(
    title: String,
    subtitle: String,
    items: List<LibraryItem>,
    showCategoryBadges: Boolean,
    onItemClick: (LibraryItem) -> Unit
) {
    val palette = LocalPolkaPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.onSurfaceMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            items(items, key = { it.id }) { item ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(102.dp)
                ) {
                    ShelfCoverCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        width = 98.dp,
                        height = 144.dp,
                        showCategoryBadge = showCategoryBadges
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = item.title,
                        fontSize = 11.sp,
                        fontFamily = ManropeFontFamily,
                        color = palette.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        WoodenShelfLedge()
    }
}
