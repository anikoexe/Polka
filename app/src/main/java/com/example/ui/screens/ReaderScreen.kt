package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AiTaskState
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.data.ReaderPrefs
import com.example.data.ReaderTheme
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.WarmCream

@Composable
fun ReaderScreen(
    item: LibraryItem,
    readerPrefs: ReaderPrefs,
    aiState: AiTaskState,
    onBack: () -> Unit,
    onUpdatePrefs: (ReaderPrefs) -> Unit,
    onAddBookmark: (String, String, String, String, (Boolean, String) -> Unit) -> Unit,
    onGenerateCompanion: (LibraryItem, (String) -> Unit) -> Unit
) {
    BackHandler(onBack = onBack)

    var showChrome by remember { mutableStateOf(true) }
    var displayText by remember(item.id, item.sampleContent) {
        mutableStateOf(
            when {
                item.sampleContent.isNotBlank() -> item.sampleContent
                item.categoryEnum == MediaCategory.RECIPE && item.notes.isNotBlank() -> item.notes
                item.description.isNotBlank() -> buildString {
                    append(item.description)
                    if (item.notes.isNotBlank()) {
                        append("\n\n")
                        append(item.notes)
                    }
                }
                else -> ""
            }
        )
    }
    var showQuoteDialog by remember { mutableStateOf(false) }
    var quoteLocation by remember { mutableStateOf("") }
    var quoteBody by remember { mutableStateOf("") }
    var quoteError by remember { mutableStateOf<String?>(null) }

    val bgColor = when (readerPrefs.theme) {
        ReaderTheme.LIGHT -> Color(0xFFFBF7F0)
        ReaderTheme.SEPIA -> Color(0xFFEFE3CB)
        ReaderTheme.NIGHT -> Color(0xFF131823)
    }
    val textColor = when (readerPrefs.theme) {
        ReaderTheme.LIGHT -> Color(0xFF231A13)
        ReaderTheme.SEPIA -> Color(0xFF332316)
        ReaderTheme.NIGHT -> Color(0xFFE6DFD3)
    }
    val mutedColor = textColor.copy(alpha = 0.58f)
    val barBg = when (readerPrefs.theme) {
        ReaderTheme.LIGHT -> Color(0xF5F3EBDE)
        ReaderTheme.SEPIA -> Color(0xF5E5D5B8)
        ReaderTheme.NIGHT -> Color(0xF51B2231)
    }

    val aiBusy = aiState is AiTaskState.Loading

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // Main scrollable parchment reading surface (tap center toggles controls just like video 00:10!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showChrome = !showChrome }
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 72.dp)
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (item.creator.isNotBlank()) {
                Text(
                    text = item.creator.uppercase(),
                    fontSize = 11.sp,
                    letterSpacing = 1.8.sp,
                    color = mutedColor,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(
                text = item.title,
                fontFamily = CormorantFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                color = textColor,
                textAlign = TextAlign.Center
            )
            val metaLine = remember(item.genre, item.year, item.categoryEnum) {
                if (item.categoryEnum == MediaCategory.RECIPE) {
                    item.genre
                } else {
                    listOf(item.genre, item.year).filter { it.isNotBlank() }.joinToString(" · ")
                }
            }
            if (metaLine.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = metaLine,
                    fontSize = 12.sp,
                    color = mutedColor
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "✦   ✦   ✦",
                fontSize = 11.sp,
                color = mutedColor
            )
            Spacer(Modifier.height(22.dp))

            if (displayText.isNotBlank()) {
                Text(
                    text = displayText,
                    fontFamily = LoraFontFamily,
                    fontSize = readerPrefs.fontSizeSp.sp,
                    lineHeight = (readerPrefs.fontSizeSp * readerPrefs.lineSpacingMultiplier).sp,
                    color = textColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "Добавьте файл FB2 или TXT в карточке книги, чтобы читать прямо здесь, или создайте атмосферный путеводитель на русском языке.",
                    fontFamily = LoraFontFamily,
                    fontSize = 16.sp,
                    lineHeight = 26.sp,
                    color = mutedColor,
                    textAlign = TextAlign.Center
                )
            }

            if (item.sampleContent.isBlank()) {
                Spacer(Modifier.height(28.dp))
                Button(
                    onClick = {
                        onGenerateCompanion(item) { generated ->
                            displayText = generated
                        }
                    },
                    enabled = !aiBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BurgundyPrimary,
                        contentColor = WarmCream
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("reader_generate_companion_button")
                ) {
                    if (aiBusy) {
                        CircularProgressIndicator(color = WarmCream, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Подготавливаю…")
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (item.categoryEnum == MediaCategory.RECIPE) "Подробный рецепт от ИИ"
                            else "Вступление и разбор от ИИ",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Top reader chrome
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = barBg,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("reader_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = textColor)
                    }
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = textColor,
                        maxLines = 1,
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        textAlign = TextAlign.Center
                    )
                    IconButton(
                        onClick = { showQuoteDialog = true },
                        modifier = Modifier.testTag("reader_add_bookmark_button")
                    ) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = "Добавить цитату", tint = textColor)
                    }
                }
            }
        }

        // Bottom reader typography & theme controls
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = barBg,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Font size + theme pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    onUpdatePrefs(readerPrefs.copy(fontSizeSp = (readerPrefs.fontSizeSp - 1).coerceAtLeast(14)))
                                },
                                modifier = Modifier.testTag("reader_font_dec")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Меньше шрифт", tint = textColor)
                            }
                            Text(
                                text = "${readerPrefs.fontSizeSp} pt",
                                color = textColor,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            IconButton(
                                onClick = {
                                    onUpdatePrefs(readerPrefs.copy(fontSizeSp = (readerPrefs.fontSizeSp + 1).coerceAtMost(28)))
                                },
                                modifier = Modifier.testTag("reader_font_inc")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Больше шрифт", tint = textColor)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ReaderTheme.entries.forEach { t ->
                                val selected = readerPrefs.theme == t
                                val chipColor = when (t) {
                                    ReaderTheme.LIGHT -> Color(0xFFFBF7F0)
                                    ReaderTheme.SEPIA -> Color(0xFFE7D7B9)
                                    ReaderTheme.NIGHT -> Color(0xFF1A2233)
                                }
                                val chipText = if (t == ReaderTheme.NIGHT) WarmCream else Color(0xFF281D14)
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(chipColor)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) BurgundyPrimary else textColor.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onUpdatePrefs(readerPrefs.copy(theme = t)) }
                                        .padding(horizontal = 12.dp)
                                        .testTag("reader_theme_${t.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = t.titleRu,
                                        color = chipText,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuoteDialog) {
        AlertDialog(
            onDismissRequest = {
                showQuoteDialog = false
                quoteError = null
            },
            containerColor = Color(0xFFF6EFE2),
            title = { Text("Сохранить цитату", color = Color(0xFF231710)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = quoteLocation,
                        onValueChange = { if (it.length <= 60) quoteLocation = it },
                        label = { Text("Страница или глава") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = quoteBody,
                        onValueChange = {
                            if (it.length <= 1500) {
                                quoteBody = it
                                if (quoteError != null) quoteError = null
                            }
                        },
                        label = { Text("Цитата") },
                        isError = quoteError != null,
                        supportingText = quoteError?.let { msg ->
                            { Text(msg, color = Color(0xFFD14343), fontSize = 12.sp) }
                        },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (quoteBody.trim().isEmpty()) {
                            quoteError = "Введите текст цитаты"
                            return@TextButton
                        }
                        if (item.id.isBlank()) {
                            quoteError = "Сначала сохраните карточку"
                            return@TextButton
                        }
                        onAddBookmark(item.id, item.title, quoteLocation, quoteBody) { ok, msg ->
                            if (ok) {
                                quoteLocation = ""
                                quoteBody = ""
                                quoteError = null
                                showQuoteDialog = false
                            } else {
                                quoteError = msg
                            }
                        }
                    }
                ) {
                    Text("Сохранить", color = BurgundyPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showQuoteDialog = false
                    quoteError = null
                }) {
                    Text("Отмена", color = Color(0xFF5A493D))
                }
            }
        )
    }
}
