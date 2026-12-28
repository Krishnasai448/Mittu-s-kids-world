package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.content.AppStrings
import com.example.content.Class1Content
import com.example.content.Class1Subject
import com.example.core.model.CompanionCharacter
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.StarBadgePill
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.viewmodel.MittuUiState

@Composable
fun Class1Screen(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var subject by remember { mutableStateOf(Class1Subject.ENGLISH) }
    var level by remember { mutableIntStateOf(0) } // 0=All, 1=Easy, 2=Medium
    val answered = remember { mutableStateMapOf<String, Int>() }

    val list = remember(subject, level) {
        Class1Content.questions.filter { it.subject == subject && (level == 0 || it.level == level) }
    }
    val subjectColor = Color(subject.colorHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(AppStrings.navClass1.get(lang) + " Learning", style = MaterialTheme.typography.headlineLarge, color = CocoaInk)
            StarBadgePill(state.availableStars)
        }

        // Subject chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Class1Subject.entries.forEach { s ->
                FilterChip(
                    selected = subject == s,
                    onClick = { onSfx(SoundEffect.TAP); subject = s },
                    label = { Text(if (s == Class1Subject.GK) "GK" else if (s == Class1Subject.MATH) "Math" else s.title.get(lang), maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(s.colorHex),
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("class1_${s.id}")
                )
            }
        }

        // Difficulty toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0 to "All Levels", 1 to "Level 1 • Easy", 2 to "Level 2 • Medium").forEach { (lv, lbl) ->
                FilterChip(
                    selected = level == lv,
                    onClick = { level = lv },
                    label = { Text(lbl) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                CharacterSpeechBubble(
                    character = if (subject == Class1Subject.MATH) CompanionCharacter.BUNNY else CompanionCharacter.MITTU,
                    message = "${subject.title.get(lang)} — Tap an answer to earn stars!",
                    accentColor = subjectColor,
                    onSpeak = { onSpeak("${subject.title.get(lang)} quiz. Tap the right answer!", CompanionCharacter.MITTU) }
                )
            }
            items(list, key = { it.id }) { q ->
                val picked = answered[q.id]
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, subjectColor.copy(alpha = 0.45f)),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${q.topic.get(lang)} • Level ${q.level}", style = MaterialTheme.typography.labelLarge, color = subjectColor)
                            Text(
                                "Listen",
                                color = SkyBluePrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { onSpeak(q.question.get(lang), CompanionCharacter.MITTU) }
                                    .padding(horizontal = 8.dp)
                            )
                        }
                        Text(q.question.get(lang), style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            q.options.forEachIndexed { idx, opt ->
                                val isPicked = picked == idx
                                val right = idx == q.answerIndex
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clickable {
                                            answered[q.id] = idx
                                            if (right) {
                                                onSfx(SoundEffect.STAR)
                                                onSpeak(AppStrings.correct.get(lang), CompanionCharacter.MITTU)
                                                onComplete("c1_${q.id}", 2)
                                            } else {
                                                onSfx(SoundEffect.WRONG)
                                                onSpeak(AppStrings.tryAgain.get(lang), CompanionCharacter.MITTU)
                                            }
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = when {
                                        isPicked && right -> MeadowGreen
                                        isPicked && !right -> CoralJoy
                                        else -> subjectColor.copy(alpha = 0.12f)
                                    },
                                    border = BorderStroke(1.5.dp, subjectColor.copy(alpha = 0.45f))
                                ) {
                                    androidx.compose.foundation.layout.Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                        Text(
                                            text = opt.get(lang),
                                            color = if (isPicked) Color.White else CocoaInk,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        if (picked != null && picked != q.answerIndex) {
                            Text(AppStrings.tryAgain.get(lang), color = CoralJoy, style = MaterialTheme.typography.bodyMedium)
                        } else if (picked == q.answerIndex) {
                            Text(AppStrings.correct.get(lang) + " +2 ★", color = MeadowGreen, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}
