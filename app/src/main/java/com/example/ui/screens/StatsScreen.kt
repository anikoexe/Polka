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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookmarkQuote
import com.example.data.ItemStatus
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.data.UiState
import com.example.ui.components.ShelfBackground
import com.example.ui.components.ShelfCoverCard
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.LocalPolkaPalette
import com.example.ui.theme.RatingGold
import com.example.ui.theme.SuccessJade
import java.util.Locale

@Composable
fun StatsScreen(
    itemsState: UiState<List<LibraryItem>>,
    bookmarksState: UiState<List<BookmarkQuote>>,
    onItemClick: (LibraryItem) -> Unit,
    contentBottomPadding: PaddingValues = PaddingValues(bottom = 96.dp)
) {
    val palette = LocalPolkaPalette.current
    val items = (itemsState as? UiState.Success)?.data.orEmpty()
    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()

    val doneCount = remember(items) { items.count { it.statusEnum == ItemStatus.DONE } }
    val activeCount = remember(items) { items.count { it.statusEnum == ItemStatus.ACTIVE } }
    val plannedCount = remember(items) { items.count { it.statusEnum == ItemStatus.PLANNED } }
    val ratedItems = remember(items) { items.filter { it.ratingInt > 0 } }
    val avgRating = remember(ratedItems) {
        if (ratedItems.isEmpty()) 0f else ratedItems.map { it.ratingInt }.average().toFloat()
    }
    val ratingBuckets = remember(ratedItems) {
        (1..10).map { score -> score to ratedItems.count { it.ratingInt == score } }
    }
    val maxBucket = remember(ratingBuckets) {
        (ratingBuckets.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    }
    val topItems = remember(ratedItems) {
        ratedItems.sortedByDescending { it.ratingInt }.take(5)
    }

    ShelfBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 14.dp,
                bottom = contentBottomPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "Статистика",
                        style = MaterialTheme.typography.displayMedium,
                        color = palette.onBackground
                    )
                    Text(
                        text = "Ваши достижения, оценки и любимые разделы",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.onSurfaceMuted
                    )
                }
            }

            // 2x2 Summary KPI cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        StatKpiCard(
                            label = "Всего на полке",
                            value = items.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatKpiCard(
                            label = "Завершено",
                            value = doneCount.toString(),
                            accentValue = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        StatKpiCard(
                            label = "Средняя оценка",
                            value = if (ratedItems.isEmpty()) "—" else String.format(Locale("ru"), "%.1f", avgRating),
                            modifier = Modifier.weight(1f)
                        )
                        StatKpiCard(
                            label = "Цитат и закладок",
                            value = bookmarks.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Status Stacked Bar
            item {
                val total = (items.size).coerceAtLeast(1).toFloat()
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Распределение по статусам",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onBackground
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.onSurfaceMuted.copy(alpha = 0.16f))
                        ) {
                            if (items.isNotEmpty()) {
                                if (doneCount > 0) Box(Modifier.weight(doneCount / total).height(16.dp).background(SuccessJade))
                                if (activeCount > 0) Box(Modifier.weight(activeCount / total).height(16.dp).background(AntiqueGold))
                                if (plannedCount > 0) Box(Modifier.weight(plannedCount / total).height(16.dp).background(BurgundyPrimary))
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            LegendDot("Готово · $doneCount", SuccessJade)
                            LegendDot("В процессе · $activeCount", AntiqueGold)
                            LegendDot("В планах · $plannedCount", BurgundyPrimary)
                        }
                    }
                }
            }

            // Ratings 1..10 Bar Chart
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Распределение оценок (1–10)",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onBackground
                        )
                        Spacer(Modifier.height(14.dp))
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                        ) {
                            val barCount = 10
                            val gap = 8.dp.toPx()
                            val barWidth = (size.width - gap * (barCount - 1)) / barCount
                            ratingBuckets.forEachIndexed { idx, (_, count) ->
                                val ratio = count.toFloat() / maxBucket.toFloat()
                                val barH = if (count > 0) (size.height * ratio).coerceAtLeast(10.dp.toPx()) else 4.dp.toPx()
                                val x = idx * (barWidth + gap)
                                val y = size.height - barH
                                drawRoundRect(
                                    color = if (count > 0) palette.accent else palette.onSurfaceMuted.copy(alpha = 0.18f),
                                    topLeft = Offset(x, y),
                                    size = Size(barWidth, barH),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            (1..10).forEach { n ->
                                Text(
                                    text = "$n",
                                    fontSize = 11.sp,
                                    color = palette.onSurfaceMuted,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Breakdown by category
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "По разделам",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.onBackground
                        )
                        val maxCat = MediaCategory.entries.maxOf { c -> items.count { it.categoryEnum == c } }.coerceAtLeast(1)
                        MediaCategory.entries.forEach { cat ->
                            val count = items.count { it.categoryEnum == cat }
                            val ratio = count.toFloat() / maxCat.toFloat()
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Icon(
                                    imageVector = categoryIcon(cat),
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = cat.pluralRu,
                                    color = palette.onBackground,
                                    fontSize = 13.sp,
                                    modifier = Modifier.width(80.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(palette.onSurfaceMuted.copy(alpha = 0.16f))
                                ) {
                                    if (count > 0) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(ratio.coerceAtLeast(0.06f))
                                                .height(10.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(palette.accent)
                                        )
                                    }
                                }
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "$count",
                                    color = palette.onBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            if (topItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Любимое по оценкам",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.onBackground
                    )
                }
                items(topItems, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surface.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.7.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onItemClick(item) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ShelfCoverCard(
                                item = item,
                                onClick = { onItemClick(item) },
                                width = 46.dp,
                                height = 68.dp,
                                showRatingBadge = false
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.creator.ifBlank { item.categoryEnum.titleRu },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.onSurfaceMuted,
                                    maxLines = 1
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = RatingGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${item.ratingInt}/10",
                                    color = palette.onBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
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
private fun StatKpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentValue: Boolean = false
) {
    val palette = LocalPolkaPalette.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surface.copy(alpha = 0.88f),
        modifier = modifier.border(0.8.dp, palette.cardBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.displayMedium,
                color = if (accentValue) palette.accent else palette.onBackground
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = palette.onSurfaceMuted
            )
        }
    }
}

@Composable
private fun LegendDot(text: String, color: Color) {
    val palette = LocalPolkaPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Text(text = text, fontSize = 11.sp, color = palette.onSurfaceMuted)
    }
}
