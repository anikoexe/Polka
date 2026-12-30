package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ItemStatus
import com.example.data.LibraryItem
import com.example.data.MediaCategory
import com.example.data.ShelfTheme
import com.example.data.labelRu
import com.example.data.readerButtonLabelRu
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BurgundyPrimary
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.LocalPolkaCustomization
import com.example.ui.theme.LocalPolkaPalette
import com.example.ui.theme.ManropeFontFamily
import com.example.ui.theme.RatingGold
import com.example.ui.theme.WarmCream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}

fun categoryIcon(category: MediaCategory) = when (category) {
    MediaCategory.BOOK -> Icons.AutoMirrored.Filled.MenuBook
    MediaCategory.MOVIE -> Icons.Filled.Movie
    MediaCategory.SERIES -> Icons.Filled.Tv
    MediaCategory.RECIPE -> Icons.Filled.RestaurantMenu
}

@Composable
fun ShelfBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalPolkaPalette.current
    val custom = LocalPolkaCustomization.current
    val isPreview = LocalInspectionMode.current

    Box(modifier = modifier.fillMaxSize().background(palette.background)) {
        when (palette.theme) {
            ShelfTheme.CELESTIAL -> {
                AsyncImage(
                    model = R.drawable.img_celestial_shelf_bg_1798633020205,
                    contentDescription = null,
                    placeholder = if (isPreview) painterResource(R.drawable.img_celestial_shelf_bg_1798633020205) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.86f
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xA80A1120),
                                    Color(0x450B1426),
                                    Color(0x88080E1C)
                                )
                            )
                        )
                )
            }
            ShelfTheme.CHICKEN_CURRY -> {
                AsyncImage(
                    model = R.drawable.img_theme_dcc_1798636613232,
                    contentDescription = null,
                    placeholder = if (isPreview) painterResource(R.drawable.img_theme_dcc_1798636613232) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.9f
                )
                // Animated flickering torchlight vignette for tavern dungeon vibe!
                val flickerTransition = rememberInfiniteTransition(label = "torch_flicker")
                val flicker by flickerTransition.animateFloat(
                    initialValue = 0.14f,
                    targetValue = 0.28f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "torch_alpha"
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x9E140804),
                                    Color(0x38200D06),
                                    Color(0xB5120603)
                                )
                            )
                        )
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFF4A83A).copy(alpha = flicker), Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.25f),
                            radius = size.width * 0.65f
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.25f),
                        radius = size.width * 0.65f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFE06D22).copy(alpha = flicker * 0.85f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.62f),
                            radius = size.width * 0.7f
                        ),
                        center = Offset(size.width * 0.88f, size.height * 0.62f),
                        radius = size.width * 0.7f
                    )
                }
            }
            ShelfTheme.MAGIC_ACADEMY -> {
                AsyncImage(
                    model = R.drawable.img_theme_academy_1798636612424,
                    contentDescription = null,
                    placeholder = if (isPreview) painterResource(R.drawable.img_theme_academy_1798636612424) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.88f
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x9E0E0A1B),
                                    Color(0x401B1330),
                                    Color(0xAD0D0818)
                                )
                            )
                        )
                )
            }
            ShelfTheme.ELVEN_FOREST -> {
                AsyncImage(
                    model = R.drawable.img_theme_elven_1798636613285,
                    contentDescription = null,
                    placeholder = if (isPreview) painterResource(R.drawable.img_theme_elven_1798636613285) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.88f
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x92061411),
                                    Color(0x36102922),
                                    Color(0xA606120F)
                                )
                            )
                        )
                )
            }
            ShelfTheme.CYBER_ARCHIVE -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF070914),
                                Color(0xFF101630),
                                Color(0xFF1A102B),
                                Color(0xFF080A16)
                            )
                        )
                    )
                    // Ambient synthwave glow orbs
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x364CE0D2), Color.Transparent),
                            center = Offset(size.width * 0.2f, size.height * 0.18f),
                            radius = size.width * 0.72f
                        ),
                        center = Offset(size.width * 0.2f, size.height * 0.18f),
                        radius = size.width * 0.72f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0x28FF5E8A), Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.72f),
                            radius = size.width * 0.68f
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.72f),
                        radius = size.width * 0.68f
                    )
                    // Subtle cyber grid lines
                    val gridStep = 44.dp.toPx()
                    var x = 0f
                    while (x <= size.width) {
                        drawLine(
                            color = Color(0x144CE0D2),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 0.8.dp.toPx()
                        )
                        x += gridStep
                    }
                    var y = 0f
                    while (y <= size.height) {
                        drawLine(
                            color = Color(0x124CE0D2),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 0.8.dp.toPx()
                        )
                        y += gridStep
                    }
                }
            }
            ShelfTheme.WALNUT -> {
                AsyncImage(
                    model = R.drawable.img_walnut_shelf_bg_1798633021304,
                    contentDescription = null,
                    placeholder = if (isPreview) painterResource(R.drawable.img_walnut_shelf_bg_1798633021304) else null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    alpha = 0.9f
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x88140C07),
                                    Color(0x331A1009),
                                    Color(0x99120A06)
                                )
                            )
                        )
                )
            }
            ShelfTheme.EMERALD -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A211C),
                                Color(0xFF0F2D27),
                                Color(0xFF081915)
                            )
                        )
                    )
                    // Subtle art-deco gold diagonal filigree
                    val step = 76.dp.toPx()
                    var y = 0f
                    while (y < size.height + step) {
                        drawLine(
                            color = Color(0x16DFC178),
                            start = Offset(0f, y),
                            end = Offset(size.width, y - size.width * 0.15f),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += step
                    }
                }
            }
            ShelfTheme.PARCHMENT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFFF8F1E5),
                                    Color(0xFFF2E7D6),
                                    Color(0xFFEBDCC6)
                                )
                            )
                        )
                )
            }
        }

        if (custom.ambientParticles && palette.theme != ShelfTheme.PARCHMENT) {
            AmbientFloatingParticles(theme = palette.theme)
        }

        content()
    }
}

private data class ParticleSeed(
    val xFrac: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmp: Float,
    val phase: Float
)

@Composable
private fun AmbientFloatingParticles(theme: ShelfTheme) {
    val particles = remember {
        List(20) { i ->
            ParticleSeed(
                xFrac = ((i * 37 + 13) % 100) / 100f,
                yOffset = ((i * 53 + 7) % 100) / 100f,
                speed = 0.65f + ((i * 17) % 10) * 0.08f,
                radiusDp = 1.4f + (i % 3) * 0.9f,
                swayAmp = 10f + (i % 4) * 5f,
                phase = i * 0.85f
            )
        }
    }
    val infinite = rememberInfiniteTransition(label = "ambient_particles")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_t"
    )
    val baseColor = when (theme) {
        ShelfTheme.CHICKEN_CURRY -> Color(0xFFFFAE42)
        ShelfTheme.ELVEN_FOREST -> Color(0xFFDFF298)
        ShelfTheme.CYBER_ARCHIVE -> Color(0xFF4CE0D2)
        ShelfTheme.MAGIC_ACADEMY -> Color(0xFFF5D88A)
        ShelfTheme.CELESTIAL -> Color(0xFFE9C978)
        else -> Color(0xFFE2B86A)
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val yFrac = (p.yOffset - progress * p.speed + 2f) % 1f
            val sway = sin((progress * 2f * PI + p.phase)).toFloat() * p.swayAmp.dp.toPx()
            val x = (p.xFrac * size.width + sway).coerceIn(0f, size.width)
            val y = yFrac * size.height
            val fadeEdge = (1f - abs(yFrac - 0.5f) * 1.9f).coerceIn(0f, 1f)
            val twinkle = 0.45f + 0.55f * ((sin(progress * 6f * PI + p.phase * 2.1f) + 1.0) / 2.0).toFloat()
            val alpha = fadeEdge * twinkle * if (theme == ShelfTheme.CHICKEN_CURRY) 0.72f else 0.52f
            val r = p.radiusDp.dp.toPx()
            drawCircle(
                color = baseColor.copy(alpha = alpha * 0.35f),
                radius = r * 2.8f,
                center = Offset(x, y)
            )
            drawCircle(
                color = baseColor.copy(alpha = alpha),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun WoodenShelfLedge(modifier: Modifier = Modifier) {
    val palette = LocalPolkaPalette.current
    val custom = LocalPolkaCustomization.current
    Column(modifier = modifier.fillMaxWidth()) {
        // Subtle metallic/gold front lip highlight
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            palette.shelfTrim.copy(alpha = 0.2f),
                            palette.shelfTrim.copy(alpha = if (custom.shelfGlow) 0.95f else 0.7f),
                            palette.shelfTrim.copy(alpha = 0.2f)
                        )
                    )
                )
        )
        // Main top wooden plane (perspective ledge)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.shelfWoodTop, palette.shelfWoodFront)
                    )
                )
        )
        // Front edge with recessed grain sheen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.shelfWoodFront, palette.shelfWoodBottom)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(0.94f)
                    .height(1.dp)
                    .background(palette.shelfTrim.copy(alpha = 0.32f))
            )
        }
        // Soft drop shadow + optional magical under-shelf glow line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(15.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(palette.shelfShadow, Color.Transparent)
                    )
                )
        ) {
            if (custom.shelfGlow) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(0.86f)
                        .height(3.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    palette.accent.copy(alpha = 0.38f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookSpineView(
    item: LibraryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isSelectedForMove: Boolean = false
) {
    val palette = LocalPolkaPalette.current
    val custom = LocalPolkaCustomization.current
    val seed = abs(item.title.hashCode() + item.creator.hashCode())
    val spineHeight: Dp = (132 + (seed % 34)).dp
    val spineWidth: Dp = when {
        item.categoryEnum == MediaCategory.MOVIE || item.categoryEnum == MediaCategory.SERIES -> (34 + (seed % 6)).dp
        item.pageCount >= 700 -> 44.dp
        item.pageCount >= 400 -> 38.dp
        else -> (30 + (seed % 8)).dp
    }
    val baseColor = parseHexColor(item.spineColorHex, Color(0xFF7B2834))
    val textColor = parseHexColor(item.accentColorHex, WarmCream)

    val darker = Color(
        red = (baseColor.red * 0.62f).coerceIn(0f, 1f),
        green = (baseColor.green * 0.62f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 0.62f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val lighter = Color(
        red = (baseColor.red * 1.18f + 0.05f).coerceIn(0f, 1f),
        green = (baseColor.green * 1.18f + 0.05f).coerceIn(0f, 1f),
        blue = (baseColor.blue * 1.18f + 0.05f).coerceIn(0f, 1f),
        alpha = 1f
    )

    val liftScale by animateFloatAsState(
        targetValue = if (isSelectedForMove) 1.07f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "spine_lift"
    )
    val liftY by animateFloatAsState(
        targetValue = if (isSelectedForMove) -16f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "spine_y"
    )
    val liftRot by animateFloatAsState(
        targetValue = if (isSelectedForMove) -3.5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "spine_rot"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = liftScale
                scaleY = liftScale
                translationY = liftY
                rotationZ = liftRot
            }
            .width(spineWidth.coerceAtLeast(32.dp))
            .height(spineHeight)
            .shadow(
                elevation = if (isSelectedForMove) 18.dp else 6.dp,
                shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp),
                ambientColor = if (isSelectedForMove) palette.accent else Color.Black,
                spotColor = if (isSelectedForMove) palette.accent else Color.Black
            )
            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(darker, lighter, baseColor, darker)
                )
            )
            .border(
                width = if (isSelectedForMove) 2.dp else 0.5.dp,
                color = if (isSelectedForMove) palette.accent else textColor.copy(alpha = 0.25f),
                shape = RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("shelf_spine_${item.id}"),
        contentAlignment = Alignment.Center
    ) {
        // Category-specific spine ornament at top!
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            when (item.categoryEnum) {
                MediaCategory.MOVIE, MediaCategory.SERIES -> {
                    // Sleek Blu-ray / film strip dots on top
                    Box(Modifier.width(spineWidth - 6.dp).height(1.dp).background(textColor.copy(alpha = 0.45f)))
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(3) {
                            Box(
                                Modifier
                                    .size(3.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .background(textColor.copy(alpha = 0.65f))
                            )
                        }
                    }
                    Box(Modifier.width(spineWidth - 6.dp).height(1.dp).background(textColor.copy(alpha = 0.45f)))
                }
                MediaCategory.RECIPE -> {
                    Icon(
                        imageVector = Icons.Filled.RestaurantMenu,
                        contentDescription = null,
                        tint = textColor.copy(alpha = 0.72f),
                        modifier = Modifier.size(11.dp)
                    )
                    Box(Modifier.width(spineWidth - 8.dp).height(1.dp).background(textColor.copy(alpha = 0.4f)))
                }
                MediaCategory.BOOK -> {
                    Box(Modifier.width(spineWidth - 4.dp).height(1.dp).background(textColor.copy(alpha = 0.5f)))
                    Box(Modifier.width(spineWidth - 4.dp).height(1.5.dp).background(textColor.copy(alpha = 0.3f)))
                }
            }
        }

        // Bottom embossed rib + rating gem
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (custom.showRatingBadges && item.ratingInt > 0) {
                Text(
                    text = item.ratingInt.toString(),
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = ManropeFontFamily,
                    color = textColor.copy(alpha = 0.9f)
                )
            }
            Box(Modifier.width(spineWidth - 4.dp).height(1.dp).background(textColor.copy(alpha = 0.45f)))
        }

        // Vertical rotated title on spine
        Box(
            modifier = Modifier
                .verticalRotated()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = item.title,
                color = textColor,
                fontFamily = CormorantFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun Modifier.verticalRotated(): Modifier = this
    .layout { measurable, constraints ->
        val placeable = measurable.measure(
            constraints.copy(
                minWidth = constraints.minHeight,
                maxWidth = constraints.maxHeight,
                minHeight = constraints.minWidth,
                maxHeight = constraints.maxWidth
            )
        )
        layout(placeable.height, placeable.width) {
            placeable.place(
                x = -(placeable.width / 2 - placeable.height / 2),
                y = -(placeable.height / 2 - placeable.width / 2)
            )
        }
    }
    .rotate(-90f)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShelfCoverCard(
    item: LibraryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 104.dp,
    height: Dp = 152.dp,
    showRatingBadge: Boolean = true,
    showCategoryBadge: Boolean = false,
    isSelectedForMove: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val palette = LocalPolkaPalette.current
    val custom = LocalPolkaCustomization.current
    val isPreview = LocalInspectionMode.current
    val baseColor = parseHexColor(item.spineColorHex, Color(0xFF7B2834))
    val textColor = parseHexColor(item.accentColorHex, WarmCream)

    val liftScale by animateFloatAsState(
        targetValue = if (isSelectedForMove) 1.06f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cover_lift"
    )
    val liftY by animateFloatAsState(
        targetValue = if (isSelectedForMove) -14f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cover_y"
    )
    val liftRot by animateFloatAsState(
        targetValue = if (isSelectedForMove) -2.5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cover_rot"
    )

    val shape = RoundedCornerShape(topStart = 4.dp, topEnd = 8.dp, bottomEnd = 8.dp, bottomStart = 4.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = liftScale
                scaleY = liftScale
                translationY = liftY
                rotationZ = liftRot
            }
            .width(width)
            .height(height)
            .shadow(
                elevation = if (isSelectedForMove) 20.dp else 10.dp,
                shape = shape,
                ambientColor = if (isSelectedForMove) palette.accent else Color.Black,
                spotColor = if (isSelectedForMove) palette.accent else Color.Black
            )
            .clip(shape)
            .background(baseColor)
            .then(
                if (isSelectedForMove) Modifier.border(2.2.dp, palette.accent, shape) else Modifier
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("shelf_cover_${item.id}")
    ) {
        if (item.coverUrl.isNotBlank()) {
            AsyncImage(
                model = item.coverUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Soft bottom scrim only if needed for crisp edge
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0x66000000), Color.Transparent)
                        )
                    )
            )
        } else if (item.title.contains("Обломов", ignoreCase = true) ||
            (item.categoryEnum == MediaCategory.BOOK && item.featuredOnShelf && item.spineColorHex.equals("#B8632D", true))
        ) {
            // Showcase bespoke generated vintage Russian hardcover frame!
            AsyncImage(
                model = R.drawable.img_book_art_classic_1798633021338,
                contentDescription = item.title,
                placeholder = if (isPreview) painterResource(R.drawable.img_book_art_classic_1798633021338) else null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 22.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = Color(0xD8F8EFE0),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.border(0.8.dp, Color(0xAA7A3E1D), RoundedCornerShape(4.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (item.creator.isNotBlank()) {
                            Text(
                                text = item.creator,
                                color = Color(0xFF5A2A14),
                                fontSize = 8.sp,
                                fontFamily = ManropeFontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = item.title,
                            color = Color(0xFF2B140A),
                            fontSize = 13.sp,
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Ornate cloth-bound typographic cover fallback with gold border
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                baseColor.copy(alpha = 0.95f),
                                Color(
                                    (baseColor.red * 0.65f).coerceIn(0f, 1f),
                                    (baseColor.green * 0.65f).coerceIn(0f, 1f),
                                    (baseColor.blue * 0.65f).coerceIn(0f, 1f),
                                    1f
                                )
                            )
                        )
                    )
            ) {
                // Book hinge crease
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(7.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0x55000000), Color(0x22FFFFFF), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 10.dp, end = 7.dp, top = 8.dp, bottom = 8.dp)
                        .border(0.8.dp, textColor.copy(alpha = 0.48f), RoundedCornerShape(3.dp))
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = categoryIcon(item.categoryEnum),
                            contentDescription = null,
                            tint = textColor.copy(alpha = 0.72f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = item.title,
                            color = textColor,
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (width >= 110.dp) 17.sp else 14.sp,
                            lineHeight = if (width >= 110.dp) 19.sp else 16.sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = item.creator.ifBlank { item.genre },
                            color = textColor.copy(alpha = 0.8f),
                            fontFamily = ManropeFontFamily,
                            fontSize = 9.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Top-left category badge for mixed multi-category shelves on Home
        if (showCategoryBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC111622))
                    .border(0.6.dp, palette.accent.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(item.categoryEnum),
                    contentDescription = item.categoryEnum.titleRu,
                    tint = palette.accent,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        // Top-right rating pill matching Polka screenshot!
        if (showRatingBadge && custom.showRatingBadges && item.ratingInt > 0) {
            Surface(
                color = Color(0xD8151A26),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .border(0.6.dp, RatingGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = RatingGold,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = item.ratingInt.toString(),
                        color = WarmCream,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = ManropeFontFamily
                    )
                }
            }
        }

        // Progress ribbon for active items
        if (custom.showProgressBars && item.statusEnum == ItemStatus.ACTIVE && item.progressFraction > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color(0x66000000))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(item.progressFraction)
                        .background(palette.accent)
                )
            }
        }
    }
}

@Composable
fun Interactive3DBook(
    item: LibraryItem,
    modifier: Modifier = Modifier,
    coverWidth: Dp = 158.dp,
    coverHeight: Dp = 230.dp
) {
    var targetRotY by remember { mutableFloatStateOf(-18f) }
    var targetRotX by remember { mutableFloatStateOf(4f) }
    val rotY by animateFloatAsState(
        targetValue = targetRotY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "book_rot_y"
    )
    val rotX by animateFloatAsState(
        targetValue = targetRotX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "book_rot_x"
    )

    val spineColor = parseHexColor(item.spineColorHex, Color(0xFF7B2834))
    val darkerSpine = Color(
        (spineColor.red * 0.7f).coerceIn(0f, 1f),
        (spineColor.green * 0.7f).coerceIn(0f, 1f),
        (spineColor.blue * 0.7f).coerceIn(0f, 1f),
        1f
    )

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    targetRotY = (targetRotY + dragAmount.x * 0.35f).coerceIn(-48f, 32f)
                    targetRotX = (targetRotX - dragAmount.y * 0.25f).coerceIn(-18f, 18f)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Ground contact shadow
        Box(
            modifier = Modifier
                .width(coverWidth * 0.9f)
                .height(22.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0x99000000), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .padding(bottom = 12.dp)
                .graphicsLayer {
                    rotationY = rotY
                    rotationX = rotX
                    cameraDistance = 14f * density
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left visible 3D spine edge
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(coverHeight)
                    .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(darkerSpine, spineColor, darkerSpine)
                        )
                    )
            )
            // Front hardcover with dynamic specular sheen tied to 3D tilt angle
            Box {
                ShelfCoverCard(
                    item = item,
                    onClick = {
                        targetRotY = if (targetRotY < -5f) 14f else -20f
                    },
                    width = coverWidth,
                    height = coverHeight,
                    showRatingBadge = false
                )
                val sheenCenter = ((rotY + 48f) / 80f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .width(coverWidth)
                        .height(coverHeight)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 8.dp, bottomEnd = 8.dp, bottomStart = 4.dp))
                        .background(
                            Brush.linearGradient(
                                0f to Color.Transparent,
                                (sheenCenter - 0.22f).coerceIn(0f, 0.98f) to Color.Transparent,
                                sheenCenter.coerceIn(0.01f, 0.99f) to Color.White.copy(alpha = 0.20f),
                                (sheenCenter + 0.22f).coerceIn(0.02f, 1f) to Color.Transparent,
                                1f to Color.Transparent
                            )
                        )
                )
            }
            // Right cream page block edge
            Box(
                modifier = Modifier
                    .width(7.dp)
                    .height(coverHeight - 6.dp)
                    .clip(RoundedCornerShape(topEnd = 2.dp, bottomEnd = 2.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFE7DCC8), Color(0xFFFBF5E8), Color(0xFFCBBBA2))
                        )
                    )
            )
        }
    }
}

@Composable
fun Book3DPreviewDialog(
    item: LibraryItem,
    onDismiss: () -> Unit,
    onStatusChange: (ItemStatus) -> Unit,
    onToggleFeatured: () -> Unit,
    onOpenReader: () -> Unit,
    onEdit: () -> Unit
) {
    val palette = LocalPolkaPalette.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC090D16))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 20.dp, vertical = 32.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .background(Color(0x66000000), CircleShape)
                    .testTag("preview_close_button")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Закрыть", tint = WarmCream)
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false, onClick = {}),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Поверните обложку пальцем",
                    color = WarmCream.copy(alpha = 0.65f),
                    fontSize = 12.sp,
                    fontFamily = ManropeFontFamily
                )
                Spacer(Modifier.height(14.dp))
                Interactive3DBook(
                    item = item,
                    coverWidth = 166.dp,
                    coverHeight = 240.dp
                )
                Spacer(Modifier.height(22.dp))

                // Cream / warm sheet matching video frame 00:02!
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFFF6EFE2),
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(horizontal = 36.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color(0xFF231710),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.creator.isNotBlank()) {
                                    Text(
                                        text = item.creator,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF6B5648),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(
                                onClick = onEdit,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .background(Color(0xFFE7DBC8), CircleShape)
                                    .testTag("preview_edit_button")
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Редактировать",
                                    tint = Color(0xFF3E2B20),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // 3 status pill selector matching video 00:02!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFEAE0CF))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ItemStatus.entries.forEach { st ->
                                val selected = item.statusEnum == st
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(if (selected) BurgundyPrimary else Color.Transparent)
                                        .clickable { onStatusChange(st) }
                                        .testTag("preview_status_${st.name.lowercase()}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = st.labelRu(item.categoryEnum),
                                        color = if (selected) WarmCream else Color(0xFF4D3B2F),
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontFamily = ManropeFontFamily,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        lineHeight = 13.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = onToggleFeatured,
                            shape = RoundedCornerShape(14.dp),
                            border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                                brush = SolidColor(Color(0xFF8C745B).copy(alpha = 0.45f))
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("preview_toggle_featured")
                        ) {
                            Icon(
                                Icons.Filled.ViewCarousel,
                                contentDescription = null,
                                tint = Color(0xFF4A3628),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (item.featuredOnShelf) "Поставить корешком на полке" else "Поставить обложкой вперёд",
                                color = Color(0xFF3E2B20),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        Button(
                            onClick = onOpenReader,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BurgundyPrimary,
                                contentColor = WarmCream
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("preview_open_reader")
                        ) {
                            Text(
                                text = item.categoryEnum.readerButtonLabelRu(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = ManropeFontFamily
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        TextButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("preview_details_button")
                        ) {
                            Text(
                                text = "Оценка, цитаты и детали",
                                color = palette.accentSecondary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookOpenTransitionOverlay(
    item: LibraryItem,
    onAnimationFinished: () -> Unit
) {
    val openProgress = remember { Animatable(0f) }

    LaunchedEffect(item.id) {
        openProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
        )
        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDD0B111E)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(280.dp)
                .aspectRatio(0.68f),
            contentAlignment = Alignment.Center
        ) {
            // Cream title page revealed underneath (matching video 00:09!)
            Surface(
                shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp, topStart = 3.dp, bottomStart = 3.dp),
                color = Color(0xFFFBF5EA),
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .border(0.8.dp, Color(0x559B7850), RoundedCornerShape(4.dp))
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.creator.ifBlank { item.categoryEnum.titleRu },
                        fontFamily = LoraLabelFont,
                        fontSize = 14.sp,
                        color = Color(0xFF6B533F),
                        textAlign = TextAlign.Center
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = item.title,
                            fontFamily = CormorantFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            color = Color(0xFF23170F),
                            textAlign = TextAlign.Center
                        )
                        if (item.genre.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = item.genre.uppercase(),
                                fontFamily = ManropeFontFamily,
                                letterSpacing = 2.sp,
                                fontSize = 10.sp,
                                color = Color(0xFF8C6B4B),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Text(
                        text = "✦   ✦   ✦",
                        fontSize = 12.sp,
                        color = AntiqueGold,
                        fontStyle = FontStyle.Normal
                    )
                }
            }

            // Swinging front cover hinged on left edge
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        rotationY = -openProgress.value * 112f
                        cameraDistance = 16f * density
                        alpha = (1f - (openProgress.value - 0.7f).coerceAtLeast(0f) * 3.3f).coerceIn(0f, 1f)
                    }
            ) {
                ShelfCoverCard(
                    item = item,
                    onClick = {},
                    width = 280.dp,
                    height = 412.dp,
                    showRatingBadge = false
                )
            }
        }
    }
}

private val LoraLabelFont = CormorantFontFamily
