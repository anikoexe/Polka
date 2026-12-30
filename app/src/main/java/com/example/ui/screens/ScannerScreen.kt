package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AiTaskState
import com.example.data.DocumentImportHelper
import com.example.data.EnrichedItemResult
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.launch

@Composable
fun ScannerScreen(
    initialCategory: MediaCategory,
    aiState: AiTaskState,
    onBack: () -> Unit,
    onIdentifyCover: (Bitmap, MediaCategory, (EnrichedItemResult) -> Unit) -> Unit,
    onScannedItemReady: (LibraryItem) -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var previewUri by remember { mutableStateOf<String?>(null) }
    var scannedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val handleUri: (Uri) -> Unit = { uri ->
        scope.launch {
            val savedPath = DocumentImportHelper.copyCoverUriToInternal(context, uri)
            val bmp = DocumentImportHelper.decodeScaledBitmap(context, uri)
            previewUri = savedPath ?: uri.toString()
            scannedBitmap = bmp
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) handleUri(uri)
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) handleUri(uri)
    }

    val isBusy = aiState is AiTaskState.Loading
    val infiniteTransition = rememberInfiniteTransition(label = "scan_line")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_y"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0E17), Color(0xFF141D32), Color(0xFF090C14))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar matching video 00:00-00:01
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .background(Color(0x44FFFFFF), CircleShape)
                        .testTag("scanner_close_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = WarmCream)
                }

                Text(
                    text = if (previewUri == null) "Сканер обложки" else "Границы снимка",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmCream
                )

                IconButton(
                    onClick = {
                        previewUri = null
                        scannedBitmap = null
                    },
                    enabled = previewUri != null && !isBusy,
                    modifier = Modifier
                        .background(Color(0x33FFFFFF), CircleShape)
                        .testTag("scanner_reset_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Переснять", tint = WarmCream)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Category pills
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MediaCategory.entries.forEach { cat ->
                    val selected = selectedCategory == cat
                    Surface(
                        color = if (selected) AntiqueGold else Color(0x33FFFFFF),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { selectedCategory = cat }
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = cat.titleRu,
                                color = if (selected) Color(0xFF1A1206) else WarmCream,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Viewfinder / Crop Frame matching video 00:00–00:01!
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .aspectRatio(0.68f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF121A2B)),
                    contentAlignment = Alignment.Center
                ) {
                    if (previewUri != null) {
                        AsyncImage(
                            model = previewUri,
                            contentDescription = "Выбранная обложка",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CameraAlt,
                                contentDescription = null,
                                tint = AntiqueGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                            Text(
                                text = "Поместите обложку целиком в рамку",
                                style = MaterialTheme.typography.titleMedium,
                                color = WarmCream,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Сделайте фото или выберите из галереи — ИИ распознает название, автора и описание",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmCream.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Dashed golden reticle frame + corner handles
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val dash = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f)
                        drawRoundRect(
                            color = if (previewUri == null) Color(0xCCFFFFFF) else AntiqueGold,
                            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = if (previewUri == null) dash else null)
                        )
                        if (previewUri != null) {
                            val r = 7.dp.toPx()
                            val inset = 2.dp.toPx()
                            listOf(
                                Offset(inset, inset),
                                Offset(size.width - inset, inset),
                                Offset(inset, size.height - inset),
                                Offset(size.width - inset, size.height - inset)
                            ).forEach { corner ->
                                drawCircle(color = AntiqueGold, radius = r, center = corner)
                            }
                        }
                        if (isBusy) {
                            val y = size.height * scanLineProgress
                            drawLine(
                                color = AntiqueGold,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 3.dp.toPx()
                            )
                        }
                    }

                    if (isBusy) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x880B111E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = AntiqueGold)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "Распознаю обложку…",
                                    color = WarmCream,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            if (aiState is AiTaskState.Error) {
                Surface(
                    color = Color(0xCC6B242B),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = aiState.message,
                        color = WarmCream,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Bottom action bar matching video 00:00 and 00:01!
            if (previewUri == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .padding(12.dp)
                            .testTag("scanner_gallery_button")
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = "Галерея", tint = WarmCream, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.height(4.dp))
                        Text("Галерея", color = WarmCream, fontSize = 12.sp)
                    }

                    // Glowing shutter circle matching video 00:00!
                    Box(
                        modifier = Modifier
                            .size(78.dp)
                            .clip(CircleShape)
                            .border(3.dp, WarmCream, CircleShape)
                            .padding(5.dp)
                            .clip(CircleShape)
                            .background(WarmCream)
                            .clickable {
                                val (_, uri) = DocumentImportHelper.createCameraCaptureFile(context)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            }
                            .testTag("scanner_shutter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "Сделать снимок", tint = Color(0xFF1A130C), modifier = Modifier.size(30.dp))
                    }

                    Spacer(Modifier.width(68.dp))
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val (_, uri) = DocumentImportHelper.createCameraCaptureFile(context)
                            pendingCameraUri = uri
                            cameraLauncher.launch(uri)
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("scanner_retake_button")
                    ) {
                        Text("Переснять", color = WarmCream, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            val bmp = scannedBitmap
                            if (bmp != null) {
                                onIdentifyCover(bmp, selectedCategory) { res ->
                                    onScannedItemReady(
                                        LibraryItem(
                                            category = selectedCategory.name,
                                            title = res.title,
                                            creator = res.creator,
                                            year = res.year,
                                            genre = res.genre,
                                            description = res.description,
                                            pageCount = res.pageCount.toLong(),
                                            coverUrl = previewUri.orEmpty(),
                                            spineColorHex = res.spineColorHex,
                                            accentColorHex = res.accentColorHex,
                                            notes = res.notes,
                                            featuredOnShelf = true
                                        )
                                    )
                                }
                            } else {
                                onScannedItemReady(
                                    LibraryItem(
                                        category = selectedCategory.name,
                                        coverUrl = previewUri.orEmpty(),
                                        featuredOnShelf = true
                                    )
                                )
                            }
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = Color(0xFF1A1206)
                        ),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(54.dp)
                            .testTag("scanner_done_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Готово", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}
