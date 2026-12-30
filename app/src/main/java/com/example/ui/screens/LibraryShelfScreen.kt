package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ItemStatus
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.data.ShelfViewMode
import com.example.data.UiState
import com.example.data.formatRussianItemCount
import com.example.data.labelRu
import com.example.ui.components.BookSpineView
import com.example.ui.components.ShelfBackground
import com.example.ui.components.ShelfCoverCard
import com.example.ui.components.WoodenShelfLedge
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalPolkaPalette
import com.example.ui.theme.ManropeFontFamily

@Composable
fun LibraryShelfScreen(
    itemsState: UiState<List<LibraryItem>>,
    selectedCategory: MediaCategory,
    searchQuery: String,
    viewMode: ShelfViewMode,
    onSelectCategory: (MediaCategory) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleViewMode: (ShelfViewMode) -> Unit,
    onItemClick: (LibraryItem) -> Unit,
    onAddClick: () -> Unit,
    onScanClick: () -> Unit,
    onLoadStarters: () -> Unit,
    onReorderItems: (List<String>) -> Unit = {},
    contentBottomPadding: PaddingValues = PaddingValues(bottom = 96.dp)
) {
    val palette = LocalPolkaPalette.current
    var searchExpanded by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }
    var selectedMoveId by remember { mutableStateOf<String?>(null) }
    var draftOrderedIds by remember { mutableStateOf<List<String>>(emptyList()) }

    val allItems = (itemsState as? UiState.Success)?.data.orEmpty()
    val rawCategoryItems = remember(allItems, selectedCategory, searchQuery) {
        allItems.filter { item ->
            item.categoryEnum == selectedCategory &&
                (searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.creator.contains(searchQuery, ignoreCase = true) ||
                    item.genre.contains(searchQuery, ignoreCase = true))
        }
    }

    LaunchedEffect(selectedCategory, searchQuery, allItems) {
        if (!reorderMode) {
            draftOrderedIds = rawCategoryItems.map { it.id }
        }
    }

    val categoryItems = remember(rawCategoryItems, draftOrderedIds, reorderMode) {
        if (!reorderMode || draftOrderedIds.isEmpty()) {
            rawCategoryItems
        } else {
            val map = rawCategoryItems.associateBy { it.id }
            val ordered = draftOrderedIds.mapNotNull { map[it] }
            val missing = rawCategoryItems.filter { it.id !in draftOrderedIds }
            ordered + missing
        }
    }

    fun startReorderWith(itemId: String? = null) {
        if (searchQuery.isNotBlank()) {
            onSearchQueryChange("")
        }
        draftOrderedIds = rawCategoryItems.map { it.id }
        selectedMoveId = itemId ?: draftOrderedIds.firstOrNull()
        reorderMode = true
    }

    fun moveSelectedBy(delta: Int) {
        val id = selectedMoveId ?: return
        val list = draftOrderedIds.toMutableList()
        val idx = list.indexOf(id)
        if (idx == -1) return
        val newIdx = (idx + delta).coerceIn(0, list.lastIndex)
        if (newIdx != idx) {
            val moved = list.removeAt(idx)
            list.add(newIdx, moved)
            draftOrderedIds = list
        }
    }

    fun moveSelectedToStart() {
        val id = selectedMoveId ?: return
        val list = draftOrderedIds.toMutableList()
        val idx = list.indexOf(id)
        if (idx > 0) {
            list.removeAt(idx)
            list.add(0, id)
            draftOrderedIds = list
        }
    }

    fun finishReorderAndSave() {
        val fullCatOrder = allItems
            .filter { it.categoryEnum == selectedCategory }
            .sortedBy { it.shelfOrder }
        val mapIds = draftOrderedIds.toMutableList()
        fullCatOrder.forEach { if (it.id !in mapIds) mapIds.add(it.id) }
        reorderMode = false
        selectedMoveId = null
        if (mapIds.isNotEmpty()) {
            onReorderItems(mapIds)
        }
    }

    ShelfBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {

            // Header matching video 00:03 ("Моя библиотека / X книг на полке" + Search / Add / Mode)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 12.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedCategory.myLibraryTitleRu,
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.onBackground,
                        maxLines = 1
                    )
                    Text(
                        text = formatRussianItemCount(categoryItems.size, selectedCategory),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.onSurfaceMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (viewMode == ShelfViewMode.SHOWCASE && rawCategoryItems.size >= 2) {
                        IconButton(
                            onClick = {
                                if (reorderMode) finishReorderAndSave() else startReorderWith(null)
                            },
                            modifier = Modifier.testTag("shelf_reorder_toggle")
                        ) {
                            Icon(
                                imageVector = if (reorderMode) Icons.Filled.Check else Icons.Filled.SwapHoriz,
                                contentDescription = if (reorderMode) "Сохранить порядок" else "Переставить на полке",
                                tint = if (reorderMode) palette.accent else palette.onBackground
                            )
                        }
                    }
                    IconButton(
                        onClick = { searchExpanded = !searchExpanded },
                        modifier = Modifier.testTag("shelf_search_toggle")
                    ) {
                        Icon(
                            imageVector = if (searchExpanded) Icons.Filled.Close else Icons.Filled.Search,
                            contentDescription = "Поиск",
                            tint = palette.onBackground
                        )
                    }
                    IconButton(
                        onClick = {
                            if (reorderMode) {
                                reorderMode = false
                                selectedMoveId = null
                            }
                            onToggleViewMode(
                                if (viewMode == ShelfViewMode.SHOWCASE) ShelfViewMode.BY_STATUS
                                else ShelfViewMode.SHOWCASE
                            )
                        },
                        modifier = Modifier.testTag("shelf_view_mode_toggle")
                    ) {
                        Icon(
                            imageVector = if (viewMode == ShelfViewMode.SHOWCASE) Icons.Filled.ViewAgenda else Icons.Filled.ViewColumn,
                            contentDescription = "Переключить вид полки",
                            tint = palette.accent
                        )
                    }
                    IconButton(
                        onClick = onScanClick,
                        modifier = Modifier.testTag("shelf_scan_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Сканировать обложку",
                            tint = palette.onBackground
                        )
                    }
                    IconButton(
                        onClick = onAddClick,
                        modifier = Modifier.testTag("shelf_add_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Добавить",
                            tint = palette.accent
                        )
                    }
                }
            }

            // Expandable Search bar
            AnimatedVisibility(visible = searchExpanded) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Поиск по названию, автору или жанру…",
                            color = palette.onSurfaceMuted,
                            fontSize = 14.sp
                        )
                    },
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = palette.accent)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Очистить", tint = palette.onSurfaceMuted)
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.accent,
                        unfocusedBorderColor = palette.cardBorder,
                        focusedTextColor = palette.onBackground,
                        unfocusedTextColor = palette.onBackground,
                        focusedContainerColor = palette.surface.copy(alpha = 0.9f),
                        unfocusedContainerColor = palette.surface.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .testTag("shelf_search_input")
                )
            }

            // Category Pills matching Polka screenshot (Книги / Фильмы / Сериалы / Рецепты)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MediaCategory.entries.forEach { cat ->
                    val selected = cat == selectedCategory
                    Surface(
                        color = if (selected) palette.accent else palette.surface.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .border(
                                width = 1.dp,
                                color = if (selected) palette.accent else palette.cardBorder,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                if (reorderMode) {
                                    reorderMode = false
                                    selectedMoveId = null
                                }
                                onSelectCategory(cat)
                            }
                            .testTag("category_pill_${cat.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                tint = if (selected) palette.onAccent else palette.onBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = cat.pluralRu,
                                color = if (selected) palette.onAccent else palette.onBackground,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontFamily = ManropeFontFamily
                            )
                        }
                    }
                }
            }

            when (itemsState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = palette.accent)
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = palette.surface.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.border(1.dp, palette.cardBorder, RoundedCornerShape(20.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Ошибка загрузки",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = palette.onBackground
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = itemsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.onSurfaceMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                is UiState.Success -> {
                    if (categoryItems.isEmpty()) {
                        EmptyShelfSection(
                            category = selectedCategory,
                            hasSearch = searchQuery.isNotBlank(),
                            hasAnyItems = allItems.isNotEmpty(),
                            onAddClick = onAddClick,
                            onScanClick = onScanClick,
                            onLoadStarters = onLoadStarters
                        )
                    } else if (viewMode == ShelfViewMode.SHOWCASE) {
                        ShowcaseBookcaseView(
                            items = categoryItems,
                            selectedMoveId = if (reorderMode) selectedMoveId else null,
                            onItemClick = { clicked ->
                                if (reorderMode) {
                                    val movingId = selectedMoveId
                                    if (movingId == null || movingId == clicked.id) {
                                        selectedMoveId = clicked.id
                                    } else {
                                        val list = draftOrderedIds.toMutableList()
                                        val fromIdx = list.indexOf(movingId)
                                        val toIdx = list.indexOf(clicked.id)
                                        if (fromIdx != -1 && toIdx != -1) {
                                            val item = list.removeAt(fromIdx)
                                            list.add(toIdx, item)
                                            draftOrderedIds = list
                                        }
                                    }
                                } else {
                                    onItemClick(clicked)
                                }
                            },
                            onItemLongClick = { longItem ->
                                if (rawCategoryItems.size >= 2) {
                                    startReorderWith(longItem.id)
                                }
                            },
                            bottomPadding = contentBottomPadding
                        )
                    } else {
                        GroupedStatusShelvesView(
                            category = selectedCategory,
                            items = categoryItems,
                            onItemClick = onItemClick,
                            bottomPadding = contentBottomPadding
                        )
                    }
                }
            }
        }

            // Floating golden reorder toolbar at bottom above nav bar
            AnimatedVisibility(
                visible = reorderMode,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = contentBottomPadding.calculateBottomPadding() + 14.dp
                    )
            ) {
                val movingItem = categoryItems.firstOrNull { it.id == selectedMoveId }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surface.copy(alpha = 0.96f),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.4.dp, palette.accent.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                        .testTag("shelf_reorder_toolbar")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (movingItem != null) {
                                    "Переставляем «${movingItem.title}»"
                                } else {
                                    "Выберите книгу для перестановки"
                                },
                                color = palette.onBackground,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "или нажмите место",
                                color = palette.onSurfaceMuted,
                                fontSize = 11.sp
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { moveSelectedToStart() },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                                modifier = Modifier.height(48.dp).testTag("reorder_move_start")
                            ) {
                                Icon(Icons.Filled.FirstPage, contentDescription = "В начало", tint = palette.onBackground, modifier = Modifier.size(18.dp))
                            }
                            OutlinedButton(
                                onClick = { moveSelectedBy(-1) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("reorder_move_left")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = palette.onBackground, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Влево", color = palette.onBackground, fontSize = 12.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { moveSelectedBy(1) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("reorder_move_right")
                            ) {
                                Text("Вправо", color = palette.onBackground, fontSize = 12.sp, maxLines = 1)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = palette.onBackground, modifier = Modifier.size(16.dp))
                            }
                            Button(
                                onClick = { finishReorderAndSave() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.onAccent
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier.height(48.dp).testTag("reorder_done_button")
                            ) {
                                Text("Готово", fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcaseBookcaseView(
    items: List<LibraryItem>,
    selectedMoveId: String?,
    onItemClick: (LibraryItem) -> Unit,
    onItemLongClick: (LibraryItem) -> Unit,
    bottomPadding: PaddingValues
) {
    // Pack items neatly onto continuous wooden rows — ALL categories respect featuredOnShelf (cover vs spine)!
    val rows = remember(items) {
        val result = mutableListOf<List<LibraryItem>>()
        val current = mutableListOf<LibraryItem>()
        var units = 0f
        items.forEach { item ->
            val w = if (item.featuredOnShelf) 2.5f else 1f
            if (current.isNotEmpty() && units + w > 7.5f) {
                result.add(current.toList())
                current.clear()
                units = 0f
            }
            current.add(item)
            units += w
        }
        if (current.isNotEmpty()) result.add(current.toList())
        while (result.size < 3) {
            result.add(emptyList())
        }
        result
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + if (selectedMoveId != null) 120.dp else 18.dp
        )
    ) {
        itemsIndexed(rows) { _, rowItems ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (rowItems.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(rowItems, key = { it.id }) { item ->
                                val isMoving = item.id == selectedMoveId
                                if (item.featuredOnShelf) {
                                    ShelfCoverCard(
                                        item = item,
                                        onClick = { onItemClick(item) },
                                        onLongClick = { onItemLongClick(item) },
                                        isSelectedForMove = isMoving,
                                        width = 104.dp,
                                        height = 152.dp
                                    )
                                } else {
                                    BookSpineView(
                                        item = item,
                                        onClick = { onItemClick(item) },
                                        onLongClick = { onItemLongClick(item) },
                                        isSelectedForMove = isMoving
                                    )
                                }
                            }
                        }
                    }
                }
                Box(modifier = Modifier.padding(horizontal = 12.dp)) {
                    WoodenShelfLedge()
                }
            }
        }
    }
}

@Composable
private fun GroupedStatusShelvesView(
    category: MediaCategory,
    items: List<LibraryItem>,
    onItemClick: (LibraryItem) -> Unit,
    bottomPadding: PaddingValues
) {
    val palette = LocalPolkaPalette.current
    val groups = remember(items) {
        ItemStatus.entries.map { status ->
            status to items.filter { it.statusEnum == status }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomPadding.calculateBottomPadding() + 18.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        items(groups) { (status, groupItems) ->
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${status.labelRu(category)} · ${groupItems.size}",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.onBackground,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (status == ItemStatus.ACTIVE && groupItems.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(palette.accent)
                        )
                    }
                }

                // Recessed cozy shelf alcove matching Screenshot 2!
                Surface(
                    shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 6.dp),
                    color = palette.surface.copy(alpha = 0.62f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 0.8.dp,
                            color = palette.cardBorder,
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
                        )
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(166.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            if (groupItems.isEmpty()) {
                                Text(
                                    text = "Здесь пока пусто",
                                    color = palette.onSurfaceMuted.copy(alpha = 0.65f),
                                    fontSize = 13.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            } else {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    items(groupItems, key = { it.id }) { item ->
                                        ShelfCoverCard(
                                            item = item,
                                            onClick = { onItemClick(item) },
                                            width = 98.dp,
                                            height = 144.dp
                                        )
                                    }
                                }
                            }
                        }
                        WoodenShelfLedge()
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyShelfSection(
    category: MediaCategory,
    hasSearch: Boolean,
    hasAnyItems: Boolean,
    onAddClick: () -> Unit,
    onScanClick: () -> Unit,
    onLoadStarters: () -> Unit
) {
    val palette = LocalPolkaPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = palette.surface.copy(alpha = 0.88f),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, palette.cardBorder, RoundedCornerShape(28.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = if (hasSearch) "Ничего не найдено" else "Эта полка пока пуста",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (hasSearch) {
                        "Попробуйте изменить запрос или выбрать другой раздел."
                    } else {
                        "Сфотографируйте обложку, найдите описание онлайн или добавьте ${category.titleRu.lowercase()} вручную."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.onSurfaceMuted,
                    textAlign = TextAlign.Center
                )

                if (!hasSearch) {
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onAddClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("empty_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Добавить вручную", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onScanClick,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("empty_scan_button")
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = palette.onBackground, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Сканировать обложку", color = palette.onBackground)
                    }
                    if (!hasAnyItems) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onLoadStarters,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("empty_load_starters_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Заполнить красивыми примерами", color = palette.accent)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        WoodenShelfLedge()
    }
}
