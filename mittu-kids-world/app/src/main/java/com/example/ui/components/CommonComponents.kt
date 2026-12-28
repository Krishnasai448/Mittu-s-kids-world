package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.core.model.CompanionCharacter
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RainbowBlue
import com.example.ui.theme.RainbowGreen
import com.example.ui.theme.RainbowIndigo
import com.example.ui.theme.RainbowOrange
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowViolet
import com.example.ui.theme.RainbowYellow
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineSoft
import com.example.ui.theme.SunshineYellow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MascotAvatar(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    borderColor: Color = Color.White
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(3.dp, borderColor, CircleShape)
    )
}

@Composable
fun StarBadgePill(
    stars: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(50),
        color = SunshineSoft,
        border = BorderStroke(2.dp, SunshineYellow)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Stars",
                tint = SunshineAmber,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = CocoaInk,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun TopWorldBar(
    title: String,
    stars: Int,
    isMuted: Boolean,
    accentColor: Color,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeakTitle: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White)
                .testTag("world_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = accentColor
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = CocoaInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (onSpeakTitle != null) {
            IconButton(
                onClick = onSpeakTitle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("world_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = accentColor
                )
            }
        }
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier
                .size(48.dp)
                .testTag("world_mute_button")
        ) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Mute toggle",
                tint = if (isMuted) Color.Gray else MeadowGreen
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        StarBadgePill(stars = stars)
    }
}

@Composable
fun CharacterSpeechBubble(
    character: CompanionCharacter,
    message: String,
    accentColor: Color = SkyBluePrimary,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.35f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MascotAvatar(
                resId = character.avatarRes,
                contentDescription = character.id,
                size = 56.dp,
                borderColor = accentColor.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = CocoaInk,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = onSpeak,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f))
                    .testTag("bubble_speak_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen",
                    tint = accentColor
                )
            }
        }
    }
}

@Composable
fun RainbowStrip(modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        RainbowRed, RainbowOrange, RainbowYellow,
                        RainbowGreen, RainbowBlue, RainbowIndigo, RainbowViolet
                    )
                )
            )
    )
}

@Composable
fun PlayfulButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = SkyBluePrimary,
    contentColor: Color = Color.White,
    testTag: String = "playful_button"
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 0.dp),
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CelebrationToast(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = message != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (message != null) {
            val scale by animateFloatAsState(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "celebrateScale"
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = SunshineYellow,
                shadowElevation = 6.dp,
                border = BorderStroke(3.dp, Color.White),
                modifier = Modifier
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                    .scale(scale)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CocoaInk)
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleMedium,
                        color = CocoaInk,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun OptionalVoiceQuizButton(
    label: String,
    isListening: Boolean,
    onStartListen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onStartListen()
    }

    Button(
        onClick = {
            val hasPerm = ContextCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                onStartListen()
            } else {
                launcher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isListening) RainbowRed else RainbowIndigo
        ),
        modifier = modifier
            .height(48.dp)
            .testTag("optional_mic_button")
    ) {
        Icon(Icons.Rounded.Mic, contentDescription = "Microphone", modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isListening) "Listening..." else label,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun TracingPad(
    guideText: String,
    accentColor: Color,
    onTracedEnough: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strokes = remember(guideText) { mutableStateListOf<List<Offset>>() }
    val currentPoints = remember(guideText) { mutableStateListOf<Offset>() }
    val rainbow = listOf(RainbowRed, RainbowOrange, RainbowYellow, RainbowGreen, RainbowBlue, RainbowViolet)

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White)
                .border(3.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
        ) {
            // Faint big guide character
            Text(
                text = guideText,
                fontSize = 150.sp,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor.copy(alpha = 0.16f),
                modifier = Modifier.align(Alignment.Center)
            )
            // Dotted midline for handwriting
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(guideText) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                currentPoints.clear()
                                currentPoints.add(offset)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                currentPoints.add(change.position)
                            },
                            onDragEnd = {
                                if (currentPoints.size > 4) {
                                    strokes.add(currentPoints.toList())
                                    if (strokes.sumOf { it.size } > 16) {
                                        onTracedEnough()
                                    }
                                }
                                currentPoints.clear()
                            }
                        )
                    }
            ) {
                drawLine(
                    color = Color(0xFFEBDCC2),
                    start = Offset(24f, size.height / 2f),
                    end = Offset(size.width - 24f, size.height / 2f),
                    strokeWidth = 3f
                )
                strokes.forEachIndexed { idx, pts ->
                    if (pts.size > 1) {
                        val path = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            pts.drop(1).forEach { lineTo(it.x, it.y) }
                        }
                        drawPath(
                            path = path,
                            color = rainbow[idx % rainbow.size],
                            style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
                if (currentPoints.size > 1) {
                    val path = Path().apply {
                        moveTo(currentPoints.first().x, currentPoints.first().y)
                        currentPoints.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path = path,
                        color = accentColor,
                        style = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
            IconButton(
                onClick = {
                    strokes.clear()
                    currentPoints.clear()
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(SunshineSoft)
                    .testTag("tracing_clear_button")
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = "Clear tracing", tint = CocoaInk)
            }
        }
    }
}

@Composable
fun ShapeGraphic(
    shapeName: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = minOf(w, h) * 0.12f
        val cx = w / 2f
        val cy = h / 2f
        val r = (minOf(w, h) / 2f) - pad

        when (shapeName.lowercase()) {
            "circle" -> drawCircle(color = color, radius = r, center = Offset(cx, cy))
            "square" -> drawRoundRect(
                color = color,
                topLeft = Offset(cx - r, cy - r),
                size = Size(r * 2f, r * 2f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            "rectangle" -> drawRoundRect(
                color = color,
                topLeft = Offset(pad, cy - r * 0.65f),
                size = Size(w - pad * 2f, r * 1.3f),
                cornerRadius = CornerRadius(12f, 12f)
            )
            "triangle" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy + r * 0.85f)
                    lineTo(cx - r, cy + r * 0.85f)
                    close()
                }
                drawPath(p, color = color)
            }
            "diamond" -> {
                val p = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.85f, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r * 0.85f, cy)
                    close()
                }
                drawPath(p, color = color)
            }
            "star" -> {
                val p = Path()
                for (i in 0 until 10) {
                    val angle = -PI / 2.0 + i * PI / 5.0
                    val rad = if (i % 2 == 0) r else r * 0.45f
                    val x = (cx + rad * cos(angle)).toFloat()
                    val y = (cy + rad * sin(angle)).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, color = color)
            }
            else -> drawCircle(color = color, radius = r, center = Offset(cx, cy))
        }
    }
}
