package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import com.example.data.AiTaskState
import com.example.data.BookmarkQuote
import com.example.data.CURATED_SPINE_COLORS
import com.example.data.DocumentImportHelper
import com.example.data.EnrichedItemResult
import com.example.data.ItemStatus
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.data.creatorLabelRu
import com.example.data.labelRu
import com.example.data.notesLabelRu
import com.example.data.progressUnitLabelRu
import com.example.data.readerButtonLabelRu
import com.example.ui.components.Interactive3DBook
import com.example.ui.components.ShelfBackground
import com.example.ui.components.parseHexColor
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.LocalPolkaPalette
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.launch

@Composable
fun ItemEditorScreen(
    initialItem: LibraryItem,
    bookmarks: List<BookmarkQuote>,
    aiState: AiTaskState,
    onBack: () -> Unit,
    onSave: (LibraryItem) -> Unit,
    onDelete: (String) -> Unit,
    onOpenReader: (LibraryItem) -> Unit,
    onEnrichMetadata: (String, String, MediaCategory, (EnrichedItemResult) -> Unit) -> Unit,
    onIdentifyCoverBitmap: (android.graphics.Bitmap, MediaCategory, (EnrichedItemResult) -> Unit) -> Unit,
    onAddBookmark: (String, String, String, String, (Boolean, String) -> Unit) -> Unit,
    onDeleteBookmark: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = LocalPolkaPalette.current
    val isNew = initialItem.id.isBlank()

    var category by remember(initialItem.id) { mutableStateOf(initialItem.categoryEnum) }
    var title by remember(initialItem.id) { mutableStateOf(initialItem.title) }
    var creator by remember(initialItem.id) { mutableStateOf(initialItem.creator) }
    var description by remember(initialItem.id) { mutableStateOf(initialItem.description) }
    var status by remember(initialItem.id) { mutableStateOf(initialItem.statusEnum) }
    var rating by remember(initialItem.id) { mutableIntStateOf(initialItem.ratingInt) }
    var year by remember(initialItem.id) { mutableStateOf(initialItem.year) }
    var genre by remember(initialItem.id) { mutableStateOf(initialItem.genre) }
    var coverUrl by remember(initialItem.id) { mutableStateOf(initialItem.coverUrl) }
    var spineColorHex by remember(initialItem.id) { mutableStateOf(initialItem.spineColorHex.ifBlank { "#7B2834" }) }
    var accentColorHex by remember(initialItem.id) { mutableStateOf(initialItem.accentColorHex.ifBlank { "#E5BE6C" }) }
    var pageCountText by remember(initialItem.id) {
        mutableStateOf(if (initialItem.pageCount > 0) initialItem.pageCount.toString() else "")
    }
    var currentProgress by remember(initialItem.id) { mutableIntStateOf(initialItem.currentProgress.toInt()) }
    var featuredOnShelf by remember(initialItem.id) { mutableStateOf(initialItem.featuredOnShelf) }
    var notes by remember(initialItem.id) { mutableStateOf(initialItem.notes) }
    var sampleContent by remember(initialItem.id) { mutableStateOf(initialItem.sampleContent) }
    var localFileUri by remember(initialItem.id) { mutableStateOf(initialItem.localFileUri) }
    var localFileName by remember(initialItem.id) { mutableStateOf(initialItem.localFileName) }

    var coverCandidates by remember(initialItem.id) { mutableStateOf<List<String>>(emptyList()) }
    var quoteLocation by remember { mutableStateOf("") }
    var quoteText by remember { mutableStateOf("") }
    var quoteError by remember { mutableStateOf<String?>(null) }
    var quoteSaving by remember { mutableStateOf(false) }
    var quoteSavedBadge by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val draftItem = remember(
        initialItem.id, category, title, creator, description, status, rating,
        year, genre, coverUrl, spineColorHex, accentColorHex, pageCountText,
        currentProgress, featuredOnShelf, notes, sampleContent, localFileUri, localFileName
    ) {
        initialItem.copy(
            category = category.name,
            title = title,
            creator = creator,
            description = description,
            status = status.name,
            rating = rating.toLong(),
            year = year,
            genre = genre,
            coverUrl = coverUrl,
            spineColorHex = spineColorHex,
            accentColorHex = accentColorHex,
            pageCount = pageCountText.toLongOrNull()?.coerceIn(0L, 10000L) ?: 0L,
            currentProgress = currentProgress.toLong().coerceIn(0L, 10000L),
            featuredOnShelf = featuredOnShelf,
            notes = notes,
            sampleContent = sampleContent,
            localFileUri = localFileUri,
            localFileName = localFileName
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = DocumentImportHelper.copyCoverUriToInternal(context, uri)
                if (saved != null) coverUrl = saved
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val saved = DocumentImportHelper.copyCoverUriToInternal(context, uri)
                if (saved != null) coverUrl = saved
                val bmp = DocumentImportHelper.decodeScaledBitmap(context, uri)
                if (bmp != null) {
                    onIdentifyCoverBitmap(bmp, category) { res ->
                        if (res.title.isNotBlank()) title = res.title
                        if (res.creator.isNotBlank()) creator = res.creator
                        if (res.year.isNotBlank()) year = res.year
                        if (res.genre.isNotBlank()) genre = res.genre
                        if (res.description.isNotBlank()) description = res.description
                        if (res.pageCount > 0) pageCountText = res.pageCount.toString()
                        spineColorHex = res.spineColorHex
                        accentColorHex = res.accentColorHex
                        if (res.notes.isNotBlank() && notes.isBlank()) notes = res.notes
                    }
                }
            }
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val (fileName, preview) = DocumentImportHelper.readAttachedDocument(context, uri)
                localFileUri = uri.toString()
                localFileName = fileName
                if (preview.isNotBlank()) sampleContent = preview
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.cardBorder,
        focusedTextColor = palette.onBackground,
        unfocusedTextColor = palette.onBackground,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.onSurfaceMuted,
        focusedContainerColor = palette.surface.copy(alpha = 0.85f),
        unfocusedContainerColor = palette.surface.copy(alpha = 0.72f)
    )

    val itemBookmarks = remember(bookmarks, initialItem.id) {
        bookmarks.filter { it.itemId == initialItem.id }
    }

    val aiBusy = aiState is AiTaskState.Loading

    ShelfBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top bar matching Polka screenshot ("← Назад")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = palette.surface.copy(alpha = 0.86f),
                    modifier = Modifier
                        .height(48.dp)
                        .border(0.8.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(onClick = onBack)
                        .testTag("editor_back_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = palette.onBackground,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Назад",
                            color = palette.onBackground,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isNew) {
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("editor_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Удалить запись",
                                tint = palette.onSurfaceMuted
                            )
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Interactive 3D Cover Centerpiece
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Interactive3DBook(
                            item = draftItem.copy(title = title.ifBlank { "Без названия" }),
                            coverWidth = 148.dp,
                            coverHeight = 214.dp
                        )
                        Spacer(Modifier.height(10.dp))
                        // Camera & Photo Picker row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val (_, uri) = DocumentImportHelper.createCameraCaptureFile(context)
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("editor_camera_button")
                            ) {
                                Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = palette.accent, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Камера", color = palette.onBackground, fontSize = 13.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("editor_pick_photo_button")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = palette.accent, modifier = Modifier.size(17.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Своё фото", color = palette.onBackground, fontSize = 13.sp)
                            }
                        }

                        if (coverCandidates.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Найденные обложки — выберите лучшую:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accent
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(coverCandidates, key = { it }) { candidateUrl ->
                                        val isSelected = coverUrl == candidateUrl
                                        Box(
                                            modifier = Modifier
                                                .width(64.dp)
                                                .height(92.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(palette.surface)
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    color = if (isSelected) palette.accent else palette.cardBorder,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { coverUrl = candidateUrl }
                                        ) {
                                            AsyncImage(
                                                model = candidateUrl,
                                                contentDescription = "Вариант обложки",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            if (isSelected) {
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(palette.accent),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = palette.onAccent,
                                                        modifier = Modifier.size(12.dp)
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

                // Category switcher pills
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MediaCategory.entries.forEach { cat ->
                            val selected = category == cat
                            Surface(
                                color = if (selected) palette.accent else palette.surface.copy(alpha = 0.78f),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .border(0.8.dp, if (selected) palette.accent else palette.cardBorder, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { category = cat }
                                    .testTag("editor_category_${cat.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat.titleRu,
                                        color = if (selected) palette.onAccent else palette.onBackground,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Title input
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 160) title = it },
                        label = { Text("Название") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_title_input")
                    )
                }

                // "Найти обложку и описание" button matching Polka Screenshot 1!
                item {
                    Button(
                        onClick = {
                            onEnrichMetadata(title, creator, category) { res ->
                                if (res.creator.isNotBlank() && creator.isBlank()) creator = res.creator
                                if (category != MediaCategory.RECIPE && res.year.isNotBlank()) year = res.year
                                if (res.genre.isNotBlank()) genre = res.genre
                                if (res.description.isNotBlank()) description = res.description
                                if (res.coverUrl.isNotBlank()) coverUrl = res.coverUrl
                                if (res.coverCandidates.isNotEmpty()) {
                                    coverCandidates = res.coverCandidates
                                } else if (res.coverUrl.isNotBlank()) {
                                    coverCandidates = listOf(res.coverUrl)
                                }
                                if (res.pageCount > 0) pageCountText = res.pageCount.toString()
                                spineColorHex = res.spineColorHex
                                accentColorHex = res.accentColorHex
                                if (res.notes.isNotBlank() && notes.isBlank()) notes = res.notes
                            }
                        },
                        enabled = !aiBusy && title.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.surfaceElevated,
                            contentColor = palette.accent
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .testTag("editor_find_cover_button")
                    ) {
                        if (aiBusy) {
                            CircularProgressIndicator(color = palette.accent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text((aiState as AiTaskState.Loading).label, fontSize = 14.sp)
                        } else {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Найти обложку и описание", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }

                // Creator input
                item {
                    OutlinedTextField(
                        value = creator,
                        onValueChange = { if (it.length <= 120) creator = it },
                        label = { Text(category.creatorLabelRu()) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_creator_input")
                    )
                }

                // Year + Genre + Pages Row (Recipes skip Year & use Dish Type + Cooking Time!)
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (category != MediaCategory.RECIPE) {
                            OutlinedTextField(
                                value = year,
                                onValueChange = { if (it.length <= 16) year = it },
                                label = { Text("Год") },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                        OutlinedTextField(
                            value = genre,
                            onValueChange = { if (it.length <= 80) genre = it },
                            label = {
                                Text(if (category == MediaCategory.RECIPE) "Тип блюда" else "Жанр")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(if (category == MediaCategory.RECIPE) 1.5f else 1.4f)
                        )
                        OutlinedTextField(
                            value = pageCountText,
                            onValueChange = { raw ->
                                pageCountText = raw.filter { it.isDigit() }.take(5)
                            },
                            label = {
                                Text(
                                    when (category) {
                                        MediaCategory.BOOK -> "Стр."
                                        MediaCategory.SERIES -> "Серий"
                                        MediaCategory.RECIPE -> "Время (мин)"
                                        MediaCategory.MOVIE -> "Мин."
                                    }
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.weight(if (category == MediaCategory.RECIPE) 1f else 0.8f)
                        )
                    }
                }

                // Status selector chips matching Polka Screenshot 1!
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Статус",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.onBackground
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ItemStatus.entries.forEach { st ->
                                val selected = status == st
                                Surface(
                                    color = if (selected) palette.accent else palette.surface.copy(alpha = 0.8f),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .border(
                                            1.dp,
                                            if (selected) palette.accent else palette.cardBorder,
                                            RoundedCornerShape(16.dp)
                                        )
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { status = st }
                                        .testTag("editor_status_${st.name.lowercase()}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                        Text(
                                            text = st.labelRu(category),
                                            color = if (selected) palette.onAccent else palette.onBackground,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 2,
                                            lineHeight = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Progress slider if pageCount > 0
                val totalPages = pageCountText.toIntOrNull() ?: 0
                if (totalPages > 0 && status == ItemStatus.ACTIVE) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.surface.copy(alpha = 0.8f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, palette.cardBorder, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Прогресс", style = MaterialTheme.typography.titleSmall, color = palette.onBackground)
                                    Text(
                                        text = "$currentProgress / $totalPages ${category.progressUnitLabelRu()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.accent
                                    )
                                }
                                Slider(
                                    value = currentProgress.coerceIn(0, totalPages).toFloat(),
                                    onValueChange = { currentProgress = it.toInt() },
                                    valueRange = 0f..totalPages.toFloat(),
                                    colors = SliderDefaults.colors(
                                        thumbColor = palette.accent,
                                        activeTrackColor = palette.accent
                                    )
                                )
                            }
                        }
                    }
                }

                // Rating 1..10 selector matching Polka Screenshot 1!
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Оценка из 10",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.onBackground
                            )
                            if (rating > 0) {
                                TextButton(onClick = { rating = 0 }) {
                                    Text("Сбросить", color = palette.onSurfaceMuted, fontSize = 12.sp)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..10).forEach { score ->
                                val selected = rating == score
                                Surface(
                                    color = if (selected) palette.accent else palette.surface.copy(alpha = 0.8f),
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .border(
                                            1.dp,
                                            if (selected) palette.accent else palette.cardBorder,
                                            CircleShape
                                        )
                                        .clip(CircleShape)
                                        .clickable { rating = score }
                                        .testTag("editor_rating_$score")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "$score",
                                            color = if (selected) palette.onAccent else palette.onBackground,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Spine color picker + Featured face-out toggle
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = palette.surface.copy(alpha = 0.8f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.8.dp, palette.cardBorder, RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Цвет переплёта на полке",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.onBackground
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CURATED_SPINE_COLORS.forEach { (bgHex, fgHex) ->
                                    val selected = spineColorHex.equals(bgHex, true)
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(parseHexColor(bgHex, BurgundyPrimary))
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) palette.accent else palette.cardBorder,
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                spineColorHex = bgHex
                                                accentColorHex = fgHex
                                            }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ставить обложкой вперёд",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.onBackground
                                    )
                                    Text(
                                        text = "Выделить на витрине среди корешков",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.onSurfaceMuted
                                    )
                                }
                                Switch(
                                    checked = featuredOnShelf,
                                    onCheckedChange = { featuredOnShelf = it },
                                    colors = SwitchDefaults.colors(checkedTrackColor = palette.accent)
                                )
                            }
                        }
                    }
                }

                // Description & Notes
                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 4000) description = it },
                        label = { Text("Описание") },
                        minLines = 3,
                        maxLines = 8,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_description_input")
                    )
                }

                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { if (it.length <= 8000) notes = it },
                        label = { Text(category.notesLabelRu()) },
                        minLines = 3,
                        maxLines = 10,
                        shape = RoundedCornerShape(16.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("editor_notes_input")
                    )
                }

                // Attach FB2/TXT file (only for Books!) + Open Reader/Card
                if (category == MediaCategory.BOOK || !isNew) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (category == MediaCategory.BOOK) {
                                OutlinedButton(
                                    onClick = { docPickerLauncher.launch(arrayOf("*/*")) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("editor_attach_file_button")
                                ) {
                                    Icon(Icons.Filled.AttachFile, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = localFileName.ifBlank { "Файл FB2/TXT" },
                                        color = palette.onBackground,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                            if (!isNew) {
                                OutlinedButton(
                                    onClick = { onOpenReader(draftItem) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("editor_open_reader_button")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = category.readerButtonLabelRu(),
                                        color = palette.onBackground,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Bookmarks & Quotes section (matching Screenshot 1!)
                if (!isNew) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.surface.copy(alpha = 0.85f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.8.dp, palette.cardBorder, RoundedCornerShape(20.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (itemBookmarks.isNotEmpty()) {
                                            "Закладки и цитаты (${itemBookmarks.size})"
                                        } else {
                                            "Закладки и цитаты"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.onBackground
                                    )
                                }
                                OutlinedTextField(
                                    value = quoteLocation,
                                    onValueChange = { if (it.length <= 60) quoteLocation = it },
                                    label = { Text(if (category == MediaCategory.RECIPE) "Метка (например: совет)" else "Страница / серия (например: стр. 42)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = quoteText,
                                    onValueChange = {
                                        if (it.length <= 1500) {
                                            quoteText = it
                                            if (quoteError != null) quoteError = null
                                        }
                                    },
                                    label = { Text("Цитата или мысль") },
                                    isError = quoteError != null,
                                    supportingText = quoteError?.let { msg ->
                                        { Text(msg, color = Color(0xFFE06469), fontSize = 12.sp) }
                                    },
                                    minLines = 2,
                                    maxLines = 5,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("editor_quote_input")
                                )
                                Button(
                                    onClick = {
                                        if (quoteText.trim().isEmpty()) {
                                            quoteError = "Сначала введите текст цитаты или мысли"
                                            return@Button
                                        }
                                        quoteError = null
                                        quoteSaving = true
                                        onAddBookmark(
                                            initialItem.id,
                                            title.ifBlank { initialItem.title },
                                            quoteLocation,
                                            quoteText
                                        ) { ok, msg ->
                                            quoteSaving = false
                                            if (ok) {
                                                quoteLocation = ""
                                                quoteText = ""
                                                quoteSavedBadge = true
                                                scope.launch {
                                                    delay(2200)
                                                    quoteSavedBadge = false
                                                }
                                            } else {
                                                quoteError = msg
                                            }
                                        }
                                    },
                                    enabled = !quoteSaving,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (quoteSavedBadge) Color(0xFF4F9D79) else palette.accent,
                                        contentColor = if (quoteSavedBadge) WarmCream else palette.onAccent
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("editor_add_quote_button")
                                ) {
                                    when {
                                        quoteSaving -> {
                                            CircularProgressIndicator(
                                                color = palette.onAccent,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Сохраняю…", fontWeight = FontWeight.SemiBold)
                                        }
                                        quoteSavedBadge -> {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Сохранено!", fontWeight = FontWeight.Bold)
                                        }
                                        else -> {
                                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Добавить закладку", fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                itemBookmarks.forEach { bm ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.background.copy(alpha = 0.65f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(Icons.Filled.FormatQuote, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                if (bm.locationLabel.isNotBlank()) {
                                                    Text(bm.locationLabel, fontSize = 11.sp, color = palette.accent)
                                                }
                                                Text(
                                                    text = "«${bm.quoteText}»",
                                                    fontFamily = LoraFontFamily,
                                                    fontStyle = FontStyle.Italic,
                                                    fontSize = 13.sp,
                                                    color = palette.onBackground
                                                )
                                            }
                                            IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                                Icon(Icons.Filled.Delete, contentDescription = "Удалить", tint = palette.onSurfaceMuted, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(12.dp)) }
            }

            // Sticky bottom Save bar
            Surface(
                color = palette.surface.copy(alpha = 0.96f),
                shadowElevation = 10.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = { onSave(draftItem) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurgundyPrimary,
                            contentColor = WarmCream
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("editor_save_button")
                    ) {
                        Text(
                            text = if (isNew) "Добавить в библиотеку" else "Сохранить изменения",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = palette.surface,
            title = { Text("Удалить с полки?", color = palette.onBackground) },
            text = {
                Text(
                    "Запись «${title.ifBlank { initialItem.title }}» будет удалена без возможности восстановления.",
                    color = palette.onSurfaceMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(initialItem.id)
                    }
                ) {
                    Text("Удалить", color = Color(0xFFE06469), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена", color = palette.onBackground)
                }
            }
        )
    }
}
