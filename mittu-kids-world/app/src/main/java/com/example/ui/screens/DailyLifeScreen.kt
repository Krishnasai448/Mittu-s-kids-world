package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Traffic
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.content.AnimalsAndDailyLifeContent
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.PlayfulButton
import com.example.ui.components.TopWorldBar
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowSoft
import com.example.ui.theme.RainbowGreen
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowYellow
import com.example.ui.theme.TealAdventure
import com.example.ui.theme.TealSoft
import com.example.ui.viewmodel.MittuUiState

@Composable
fun DailyLifeScreen(
    state: MittuUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var tab by remember { mutableIntStateOf(0) }
    var activeLight by remember { mutableIntStateOf(0) } // 0=red, 1=yellow, 2=green

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        TopWorldBar(
            title = AppStrings.dailyLife.get(lang),
            stars = state.availableStars,
            isMuted = state.settings.quietMode,
            accentColor = TealAdventure,
            onBack = onBack,
            onToggleMute = onToggleMute,
            onSpeakTitle = { onSpeak(AppStrings.dailyLife.get(lang), CompanionCharacter.BUNNY) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = tab == 0,
                onClick = { tab = 0 },
                label = { Text("Habits") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TealAdventure, selectedLabelColor = Color.White),
                modifier = Modifier.height(48.dp)
            )
            FilterChip(
                selected = tab == 1,
                onClick = { tab = 1 },
                label = { Text("Traffic Light") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TealAdventure, selectedLabelColor = Color.White),
                modifier = Modifier.height(48.dp)
            )
            FilterChip(
                selected = tab == 2,
                onClick = { tab = 2 },
                label = { Text("Safe / Unsafe") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TealAdventure, selectedLabelColor = Color.White),
                modifier = Modifier.height(48.dp)
            )
        }

        when (tab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AnimalsAndDailyLifeContent.dailyLessons, key = { it.id }) { lesson ->
                    val accent = Color(lesson.colorHex)
                    var doneStep by remember { mutableIntStateOf(0) }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(lesson.title.get(lang), style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                                PlayfulButton(
                                    text = "Listen",
                                    onClick = {
                                        onSpeak("${lesson.title.get(lang)}. ${lesson.tip.get(lang)}", CompanionCharacter.MITTU)
                                    },
                                    containerColor = accent,
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                            Text(lesson.tip.get(lang), style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                            lesson.steps.forEachIndexed { idx, step ->
                                val checked = idx < doneStep
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSfx(SoundEffect.TAP)
                                            if (idx + 1 > doneStep) doneStep = idx + 1
                                            onSpeak(step.get(lang), CompanionCharacter.MITTU)
                                            if (doneStep >= lesson.steps.size) {
                                                onSfx(SoundEffect.STAR)
                                                onComplete("daily_${lesson.id}", 2)
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (checked) MeadowGreen else Color.LightGray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(step.get(lang), style = MaterialTheme.typography.bodyLarge, color = CocoaInk)
                                }
                            }
                        }
                    }
                }
            }
            1 -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val meaning = when (activeLight) {
                    0 -> "RED — Stop right now and wait!"
                    1 -> "YELLOW — Slow down, get ready!"
                    else -> "GREEN — Look both ways and go safely!"
                }
                CharacterSpeechBubble(
                    character = CompanionCharacter.LEO,
                    message = meaning,
                    accentColor = TealAdventure,
                    onSpeak = { onSpeak(meaning, CompanionCharacter.LEO) }
                )
                Surface(
                    shape = RoundedCornerShape(36.dp),
                    color = Color(0xFF2B2B2B),
                    border = BorderStroke(4.dp, Color(0xFF555555)),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val lamps = listOf(
                            Triple(0, RainbowRed, "RED"),
                            Triple(1, RainbowYellow, "YELLOW"),
                            Triple(2, RainbowGreen, "GREEN")
                        )
                        lamps.forEach { (id, color, lbl) ->
                            val isOn = activeLight == id
                            Surface(
                                modifier = Modifier
                                    .size(78.dp)
                                    .clickable {
                                        activeLight = id
                                        onSfx(SoundEffect.TAP)
                                        val msg = when (id) {
                                            0 -> "Red means stop!"
                                            1 -> "Yellow means wait!"
                                            else -> "Green means go safely!"
                                        }
                                        onSpeak(msg, CompanionCharacter.LEO)
                                        onComplete("traffic_lamp_$id", 1)
                                    },
                                shape = CircleShape,
                                color = if (isOn) color else color.copy(alpha = 0.22f),
                                border = BorderStroke(3.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(lbl, color = if (isOn) CocoaInk else Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                Icon(Icons.Rounded.Traffic, contentDescription = null, tint = TealAdventure, modifier = Modifier.size(36.dp))
            }
            else -> SafetyQuizTab(state, onSpeak, onSfx, onComplete)
        }
    }
}

@Composable
private fun SafetyQuizTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var idx by remember { mutableIntStateOf(0) }
    val item = AnimalsAndDailyLifeContent.safetyQuizzes[idx % AnimalsAndDailyLifeContent.safetyQuizzes.size]
    var feedback by remember(idx) { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CharacterSpeechBubble(
            character = CompanionCharacter.MITTU,
            message = item.question.get(lang),
            accentColor = TealAdventure,
            onSpeak = { onSpeak(item.question.get(lang), CompanionCharacter.MITTU) }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(120.dp)
                    .clickable {
                        val right = item.isSafe
                        feedback = item.explanation.get(lang)
                        onSfx(if (right) SoundEffect.STAR else SoundEffect.WRONG)
                        onSpeak(item.explanation.get(lang), CompanionCharacter.MITTU)
                        if (right) onComplete("safe_q_$idx", 2)
                    },
                shape = RoundedCornerShape(24.dp),
                color = MeadowSoft,
                border = BorderStroke(3.dp, MeadowGreen)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = MeadowGreen, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("SAFE", fontWeight = FontWeight.ExtraBold, color = MeadowGreen)
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(120.dp)
                    .clickable {
                        val right = !item.isSafe
                        feedback = item.explanation.get(lang)
                        onSfx(if (right) SoundEffect.STAR else SoundEffect.WRONG)
                        onSpeak(item.explanation.get(lang), CompanionCharacter.MITTU)
                        if (right) onComplete("safe_q_$idx", 2)
                    },
                shape = RoundedCornerShape(24.dp),
                color = CoralSoft,
                border = BorderStroke(3.dp, CoralJoy)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = CoralJoy, modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("UNSAFE", fontWeight = FontWeight.ExtraBold, color = CoralJoy)
                }
            }
        }
        if (feedback != null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = TealSoft,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = feedback!!,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CocoaInk,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
        PlayfulButton(
            text = AppStrings.next.get(lang) + " →",
            onClick = { idx++ },
            containerColor = TealAdventure
        )
    }
}
