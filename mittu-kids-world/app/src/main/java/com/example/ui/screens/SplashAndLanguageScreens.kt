package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.content.AppStrings
import com.example.core.model.AppLanguage
import com.example.ui.components.MascotAvatar
import com.example.ui.components.PlayfulButton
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
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunshineSoft
import com.example.ui.theme.SunshineYellow
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    language: AppLanguage,
    isMuted: Boolean,
    onPlayWelcome: () -> Unit,
    onToggleMute: () -> Unit,
    onFinished: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    val mittuScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.35f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "mittuScale"
    )
    val inf = rememberInfiniteTransition(label = "cloudDrift")
    val drift by inf.animateFloat(
        initialValue = -16f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift"
    )

    LaunchedEffect(Unit) {
        entered = true
        onPlayWelcome()
        delay(3800L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFA6E3FF), SkyBlueLight, CreamBackground)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Animated rainbow arch & clouds
        Canvas(modifier = Modifier.fillMaxSize()) {
            val arcW = size.width * 0.92f
            val arcTop = size.height * 0.14f
            val left = (size.width - arcW) / 2f
            val colors = listOf(RainbowRed, RainbowOrange, RainbowYellow, RainbowGreen, RainbowBlue, RainbowViolet)
            colors.forEachIndexed { idx, c ->
                val inset = idx * 14f
                drawArc(
                    color = c.copy(alpha = 0.72f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(left + inset, arcTop + inset),
                    size = Size(arcW - inset * 2f, arcW - inset * 2f),
                    style = Stroke(width = 14f)
                )
            }
            // Fluffy clouds
            val cy1 = size.height * 0.12f
            drawCircle(Color.White.copy(alpha = 0.9f), 42f, Offset(size.width * 0.18f + drift, cy1))
            drawCircle(Color.White.copy(alpha = 0.9f), 54f, Offset(size.width * 0.28f + drift, cy1 - 8f))
            drawCircle(Color.White.copy(alpha = 0.9f), 38f, Offset(size.width * 0.36f + drift, cy1 + 4f))

            val cy2 = size.height * 0.20f
            drawCircle(Color.White.copy(alpha = 0.85f), 36f, Offset(size.width * 0.72f - drift, cy2))
            drawCircle(Color.White.copy(alpha = 0.85f), 48f, Offset(size.width * 0.82f - drift, cy2 - 8f))
        }

        // Top controls: mute & skip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.9f))
                    .testTag("splash_mute_button")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Mute",
                    tint = if (isMuted) Color.Gray else SkyBluePrimary
                )
            }
            TextButton(
                onClick = onFinished,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("splash_skip_button")
            ) {
                Text(
                    text = AppStrings.skip.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = SkyBlueDeep
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Star,
                    contentDescription = null,
                    tint = SunshineYellow,
                    modifier = Modifier
                        .size(34.dp)
                        .offset(x = (-92).dp, y = (-72).dp)
                )
                Icon(
                    Icons.Rounded.Star,
                    contentDescription = null,
                    tint = RainbowOrange,
                    modifier = Modifier
                        .size(28.dp)
                        .offset(x = 92.dp, y = (-64).dp)
                )
                MascotAvatar(
                    resId = R.drawable.img_mittu_mascot,
                    contentDescription = "Mittu",
                    size = 178.dp,
                    borderColor = Color.White,
                    modifier = Modifier.scale(mittuScale)
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = AppStrings.appTitle.get(language),
                style = MaterialTheme.typography.displayLarge,
                color = SkyBlueDeep,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = SunshineSoft,
                border = BorderStroke(2.dp, SunshineYellow)
            ) {
                Text(
                    text = AppStrings.tagline.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = CocoaInk,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = AppStrings.welcomeGreeting.get(language),
                style = MaterialTheme.typography.bodyLarge,
                color = CocoaMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Spacer(modifier = Modifier.height(28.dp))
            PlayfulButton(
                text = AppStrings.startPlaying.get(language),
                onClick = onFinished,
                containerColor = MeadowGreen,
                testTag = "splash_start_button",
                modifier = Modifier.fillMaxWidth(0.72f)
            )
        }
    }
}

@Composable
fun LanguageSelectionScreen(
    selectedLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onConfirm: () -> Unit
) {
    val cardColors = mapOf(
        AppLanguage.ENGLISH to Pair(Color(0xFFDDF4FF), SkyBluePrimary),
        AppLanguage.TELUGU to Pair(Color(0xFFFFF4C8), RainbowOrange),
        AppLanguage.TAMIL to Pair(Color(0xFFDDF8E6), MeadowGreen),
        AppLanguage.HINDI to Pair(Color(0xFFFFE4F0), RainbowRed)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MascotAvatar(
            resId = R.drawable.img_mittu_mascot,
            contentDescription = "Mittu",
            size = 98.dp,
            borderColor = SkyBluePrimary
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = AppStrings.chooseLanguage.get(selectedLanguage),
            style = MaterialTheme.typography.displayMedium,
            color = CocoaInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "English • తెలుగు • தமிழ் • हिन्दी",
            style = MaterialTheme.typography.bodyMedium,
            color = CocoaMuted
        )
        Spacer(modifier = Modifier.height(22.dp))

        AppLanguage.entries.forEach { lang ->
            val (bg, accent) = cardColors[lang] ?: (SkyBlueLight to SkyBluePrimary)
            val isSelected = selectedLanguage == lang
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp)
                    .clickable { onSelectLanguage(lang) }
                    .testTag("lang_option_${lang.code}"),
                shape = RoundedCornerShape(24.dp),
                color = if (isSelected) bg else Color.White,
                border = BorderStroke(if (isSelected) 3.dp else 1.5.dp, if (isSelected) accent else Color(0xFFEBDCC2)),
                shadowElevation = if (isSelected) 4.dp else 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = lang.code.uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.nativeLabel,
                            style = MaterialTheme.typography.headlineMedium,
                            color = CocoaInk
                        )
                        Text(
                            text = lang.englishLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CocoaMuted
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = accent,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        PlayfulButton(
            text = AppStrings.continueText.get(selectedLanguage),
            onClick = onConfirm,
            containerColor = SkyBluePrimary,
            modifier = Modifier.fillMaxWidth(),
            testTag = "lang_continue_button"
        )
    }
}
