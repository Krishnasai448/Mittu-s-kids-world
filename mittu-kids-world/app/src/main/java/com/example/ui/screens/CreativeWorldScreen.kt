package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Paint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoFixOff
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.audio.SoundEffect
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.data.local.SavedDrawingEntity
import com.example.ui.components.PlayfulButton
import com.example.ui.components.TopWorldBar
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RainbowBlue
import com.example.ui.theme.RainbowGreen
import com.example.ui.theme.RainbowOrange
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowViolet
import com.example.ui.theme.RainbowYellow
import com.example.ui.theme.RoseBlossom
import com.example.ui.theme.RoseSoft
import com.example.ui.viewmodel.MittuUiState
import java.io.File
import kotlin.math.hypot

private data class DrawStroke(val points: List<Offset>, val color: Color, val width: Float)

@Composable
fun CreativeWorldScreen(
    state: MittuUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onSaveBitmap: (Bitmap, String, String) -> Unit,
    onDeleteDrawing: (SavedDrawingEntity) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var tab by remember { mutableIntStateOf(0) } // 0=Draw/Colour, 1=Dots, 2=Gallery

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        TopWorldBar(
            title = AppStrings.creativeWorld.get(lang),
            stars = state.availableStars,
            isMuted = state.settings.quietMode,
            accentColor = RoseBlossom,
            onBack = onBack,
            onToggleMute = onToggleMute,
            onSpeakTitle = { onSpeak(AppStrings.creativeWorld.get(lang), CompanionCharacter.MITTU) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Draw & Colour", "Join Dots", "Gallery (${state.savedDrawings.size})").forEachIndexed { idx, label ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { onSfx(SoundEffect.TAP); tab = idx },
                    label = { Text(label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RoseBlossom, selectedLabelColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("creative_tab_$idx")
                )
            }
        }

        when (tab) {
            0 -> DrawingCanvasTab(onSfx, onSaveBitmap)
            1 -> JoinTheDotsTab(onSpeak, onSfx, onComplete)
            else -> SavedGalleryTab(state.savedDrawings, onDeleteDrawing)
        }
    }
}

@Composable
private fun DrawingCanvasTab(
    onSfx: (SoundEffect) -> Unit,
    onSaveBitmap: (Bitmap, String, String) -> Unit
) {
    val palette = listOf(
        RainbowRed, RainbowOrange, RainbowYellow, RainbowGreen,
        RainbowBlue, RainbowViolet, RoseBlossom, Color(0xFF795548), CocoaInk
    )
    val templates = listOf("blank" to "Blank", "house" to "House", "flower" to "Flower", "fish" to "Fish", "card" to "Card")

    var activeColor by remember { mutableStateOf(RainbowBlue) }
    var isEraser by remember { mutableStateOf(false) }
    var brushSize by remember { mutableFloatStateOf(16f) }
    var activeTemplate by remember { mutableStateOf("blank") }
    var canvasSize by remember { mutableStateOf(IntSize(600, 600)) }

    val strokes = remember { mutableStateListOf<DrawStroke>() }
    val redoStack = remember { mutableStateListOf<DrawStroke>() }
    val currentPoints = remember { mutableStateListOf<Offset>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Template picker
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(templates) { (id, label) ->
                FilterChip(
                    selected = activeTemplate == id,
                    onClick = { onSfx(SoundEffect.TAP); activeTemplate = id },
                    label = { Text(label) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        // Drawing board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .border(3.dp, RoseBlossom.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
                .onSizeChanged { canvasSize = it }
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(activeColor, brushSize, isEraser) {
                        detectDragGestures(
                            onDragStart = { off ->
                                currentPoints.clear()
                                currentPoints.add(off)
                                redoStack.clear()
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints.add(change.position)
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    strokes.add(
                                        DrawStroke(
                                            currentPoints.toList(),
                                            if (isEraser) Color.White else activeColor,
                                            if (isEraser) brushSize * 2f else brushSize
                                        )
                                    )
                                }
                                currentPoints.clear()
                            }
                        )
                    }
            ) {
                strokes.forEach { st ->
                    drawStrokePath(st.points, st.color, st.width)
                }
                if (currentPoints.isNotEmpty()) {
                    drawStrokePath(
                        currentPoints,
                        if (isEraser) Color.White else activeColor,
                        if (isEraser) brushSize * 2f else brushSize
                    )
                }
                // Crisp coloring outline overlay
                drawTemplateOutline(activeTemplate)
            }
            if (activeTemplate == "card") {
                Text(
                    text = "For Someone Special!",
                    color = RoseBlossom,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp)
                )
            }
        }

        // Colour palette
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            items(palette) { color ->
                val sel = !isEraser && activeColor == color
                Box(
                    modifier = Modifier
                        .size(if (sel) 48.dp else 44.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(if (sel) 4.dp else 2.dp, if (sel) CocoaInk else Color.White, CircleShape)
                        .clickable { isEraser = false; activeColor = color; onSfx(SoundEffect.TAP) }
                )
            }
        }

        // Tools row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { isEraser = !isEraser },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isEraser) RoseBlossom else RoseSoft)
                ) {
                    Icon(Icons.Rounded.AutoFixOff, contentDescription = "Eraser", tint = if (isEraser) Color.White else CocoaInk)
                }
                IconButton(
                    onClick = {
                        if (strokes.isNotEmpty()) redoStack.add(strokes.removeAt(strokes.lastIndex))
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo")
                }
                IconButton(
                    onClick = {
                        if (redoStack.isNotEmpty()) strokes.add(redoStack.removeAt(redoStack.lastIndex))
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo")
                }
                IconButton(
                    onClick = { strokes.clear(); redoStack.clear(); currentPoints.clear() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Clear")
                }
                // Brush toggle
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    border = BorderStroke(1.5.dp, Color(0xFFEBDCC2)),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { brushSize = when { brushSize < 14f -> 16f; brushSize < 24f -> 28f; else -> 10f } }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(if (brushSize < 14f) "S" else if (brushSize < 24f) "M" else "L", fontWeight = FontWeight.Bold)
                    }
                }
            }
            PlayfulButton(
                text = "Save",
                onClick = {
                    val bmp = renderDrawingBitmap(canvasSize.width.coerceAtLeast(300), canvasSize.height.coerceAtLeast(300), strokes)
                    onSaveBitmap(bmp, "Mittu Art (${activeTemplate})", activeTemplate)
                },
                containerColor = MeadowGreen,
                testTag = "creative_save_button"
            )
        }
    }
}

private fun DrawScope.drawStrokePath(points: List<Offset>, color: Color, strokeWidth: Float) {
    if (points.size == 1) {
        drawCircle(color = color, radius = strokeWidth / 2f, center = points.first())
    } else {
        val path = Path().apply {
            moveTo(points.first().x, points.first().y)
            points.drop(1).forEach { lineTo(it.x, it.y) }
        }
        drawPath(path, color = color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawTemplateOutline(template: String) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val outline = Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val ink = Color(0xFF3D3D3D).copy(alpha = 0.72f)

    when (template) {
        "house" -> {
            drawRect(ink, Offset(cx - w * 0.25f, cy), Size(w * 0.5f, h * 0.3f), style = outline)
            val roof = Path().apply {
                moveTo(cx, cy - h * 0.24f)
                lineTo(cx + w * 0.30f, cy)
                lineTo(cx - w * 0.30f, cy)
                close()
            }
            drawPath(roof, ink, style = outline)
            drawRect(ink, Offset(cx - w * 0.06f, cy + h * 0.14f), Size(w * 0.12f, h * 0.16f), style = outline)
        }
        "flower" -> {
            val r = minOf(w, h) * 0.12f
            for (i in 0 until 6) {
                val angle = i * Math.PI / 3.0
                val px = (cx + r * 1.45f * kotlin.math.cos(angle)).toFloat()
                val py = (cy - h * 0.06f + r * 1.45f * kotlin.math.sin(angle)).toFloat()
                drawCircle(ink, r * 0.85f, Offset(px, py), style = outline)
            }
            drawCircle(ink, r * 0.75f, Offset(cx, cy - h * 0.06f), style = outline)
            drawLine(ink, Offset(cx, cy + h * 0.14f), Offset(cx, h * 0.86f), strokeWidth = 8f)
        }
        "fish" -> {
            drawOval(ink, Offset(cx - w * 0.24f, cy - h * 0.16f), Size(w * 0.48f, h * 0.32f), style = outline)
            val tail = Path().apply {
                moveTo(cx + w * 0.24f, cy)
                lineTo(cx + w * 0.38f, cy - h * 0.14f)
                lineTo(cx + w * 0.38f, cy + h * 0.14f)
                close()
            }
            drawPath(tail, ink, style = outline)
            drawCircle(ink, 12f, Offset(cx - w * 0.12f, cy - h * 0.04f))
        }
        "card" -> {
            drawRoundRect(
                color = RoseBlossom.copy(alpha = 0.65f),
                topLeft = Offset(24f, 24f),
                size = Size(w - 48f, h - 48f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(32f, 32f),
                style = Stroke(width = 10f)
            )
        }
    }
}

private fun renderDrawingBitmap(width: Int, height: Int, strokes: List<DrawStroke>): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.WHITE)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    strokes.forEach { st ->
        paint.color = st.color.toArgb()
        paint.strokeWidth = st.width
        if (st.points.size == 1) {
            paint.style = Paint.Style.FILL
            canvas.drawCircle(st.points.first().x, st.points.first().y, st.width / 2f, paint)
            paint.style = Paint.Style.STROKE
        } else {
            val p = android.graphics.Path()
            p.moveTo(st.points.first().x, st.points.first().y)
            st.points.drop(1).forEach { p.lineTo(it.x, it.y) }
            canvas.drawPath(p, paint)
        }
    }
    return bmp
}

@Composable
private fun JoinTheDotsTab(
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    // Normalized coordinates (0..1) forming a cheerful 5-point Star (1..10)
    val dots = remember {
        listOf(
            Offset(0.50f, 0.12f),
            Offset(0.61f, 0.37f),
            Offset(0.88f, 0.39f),
            Offset(0.67f, 0.56f),
            Offset(0.74f, 0.84f),
            Offset(0.50f, 0.68f),
            Offset(0.26f, 0.84f),
            Offset(0.33f, 0.56f),
            Offset(0.12f, 0.39f),
            Offset(0.39f, 0.37f)
        )
    }
    var connectedCount by remember { mutableIntStateOf(0) }
    val finished = connectedCount >= dots.size

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (finished) "You drew a sparkling STAR!" else "Tap dot #${connectedCount + 1} next!",
            style = MaterialTheme.typography.titleLarge,
            color = if (finished) MeadowGreen else CocoaInk
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(Color.White)
                .border(3.dp, RainbowYellow, RoundedCornerShape(26.dp))
        ) {
            androidx.compose.foundation.layout.BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val boxW = maxWidth
                val boxH = maxHeight
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (i in 0 until (connectedCount - 1).coerceAtLeast(0)) {
                        val a = Offset(dots[i].x * size.width, dots[i].y * size.height)
                        val b = Offset(dots[i + 1].x * size.width, dots[i + 1].y * size.height)
                        drawLine(RainbowOrange, a, b, strokeWidth = 10f, cap = StrokeCap.Round)
                    }
                    if (finished) {
                        val last = Offset(dots.last().x * size.width, dots.last().y * size.height)
                        val first = Offset(dots.first().x * size.width, dots.first().y * size.height)
                        drawLine(RainbowOrange, last, first, strokeWidth = 10f, cap = StrokeCap.Round)
                    }
                }
                dots.forEachIndexed { idx, norm ->
                    val isDone = idx < connectedCount
                    val isNext = idx == connectedCount
                    Surface(
                        modifier = Modifier
                            .padding(start = (boxW * norm.x) - 24.dp, top = (boxH * norm.y) - 24.dp)
                            .size(48.dp)
                            .clickable {
                                if (idx == connectedCount) {
                                    connectedCount++
                                    onSfx(SoundEffect.TAP)
                                    if (connectedCount >= dots.size) {
                                        onSfx(SoundEffect.STAR)
                                        onSpeak("Hooray! You connected the star!", CompanionCharacter.MITTU)
                                        onComplete("dots_star", 3)
                                    }
                                } else if (!isDone) {
                                    onSfx(SoundEffect.WRONG)
                                }
                            },
                        shape = CircleShape,
                        color = when {
                            isDone -> MeadowGreen
                            isNext -> RainbowYellow
                            else -> Color(0xFFEBDCC2)
                        },
                        border = BorderStroke(2.dp, Color.White)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${idx + 1}", fontWeight = FontWeight.ExtraBold, color = CocoaInk)
                        }
                    }
                }
            }
        }
        PlayfulButton(
            text = "Reset Dots",
            onClick = { connectedCount = 0 },
            containerColor = RoseBlossom
        )
    }
}

@Composable
private fun SavedGalleryTab(
    drawings: List<SavedDrawingEntity>,
    onDeleteDrawing: (SavedDrawingEntity) -> Unit
) {
    if (drawings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(
                "No saved artwork yet. Draw something colorful and tap Save!",
                style = MaterialTheme.typography.titleMedium,
                color = CocoaMuted
            )
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(drawings, key = { it.id }) { art ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, RoseSoft)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = File(art.filePath),
                            contentDescription = art.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(78.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color(0xFFEBDCC2), RoundedCornerShape(16.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(art.title, style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                            Text("Saved privately on device", style = MaterialTheme.typography.labelMedium, color = CocoaMuted)
                        }
                        IconButton(onClick = { onDeleteDrawing(art) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete drawing", tint = RoseBlossom)
                        }
                    }
                }
            }
        }
    }
}
