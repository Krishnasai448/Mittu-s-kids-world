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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Pets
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffect
import com.example.content.AnimalCategory
import com.example.content.AnimalsAndDailyLifeContent
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.PlayfulButton
import com.example.ui.components.TopWorldBar
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowSoft
import com.example.ui.viewmodel.MittuUiState

@Composable
fun AnimalKingdomScreen(
    state: MittuUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var selectedCategory by remember { mutableStateOf<AnimalCategory?>(null) }
    var quizMode by remember { mutableStateOf(false) }

    val filtered = remember(selectedCategory) {
        if (selectedCategory == null) AnimalsAndDailyLifeContent.animals
        else AnimalsAndDailyLifeContent.animals.filter { it.category == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        TopWorldBar(
            title = AppStrings.animalKingdom.get(lang),
            stars = state.availableStars,
            isMuted = state.settings.quietMode,
            accentColor = MeadowGreen,
            onBack = onBack,
            onToggleMute = onToggleMute,
            onSpeakTitle = { onSpeak(AppStrings.animalKingdom.get(lang), CompanionCharacter.LEO) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = !quizMode,
                onClick = { quizMode = false },
                label = { Text("Explore Animals", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MeadowGreen, selectedLabelColor = Color.White),
                modifier = Modifier.height(48.dp)
            )
            FilterChip(
                selected = quizMode,
                onClick = { quizMode = true },
                label = { Text("Sound Quiz", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MeadowGreen, selectedLabelColor = Color.White),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("animal_quiz_tab")
            )
        }

        if (quizMode) {
            AnimalSoundQuiz(state, onSpeak, onSfx, onComplete)
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All") },
                        modifier = Modifier.height(48.dp)
                    )
                }
                items(AnimalCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label.get(lang)) },
                        modifier = Modifier.height(48.dp)
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { animal ->
                    val accent = Color(animal.colorHex)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSfx(animal.sfx)
                                onSpeak("${animal.name.get(lang)}. ${animal.fact.get(lang)}", CompanionCharacter.LEO)
                                onComplete("animal_${animal.id}", 1)
                            }
                            .testTag("animal_card_${animal.id}"),
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Pets, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = animal.name.get(lang),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CocoaInk
                                )
                                Text(
                                    text = "${animal.category.label.get(lang)} • ${animal.habitat.get(lang)} • ${animal.soundWord}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = animal.fact.get(lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CocoaMuted
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = accent,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Play sound", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimalSoundQuiz(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    val pool = remember { AnimalsAndDailyLifeContent.animals.take(10) }
    var idx by remember { mutableIntStateOf(0) }
    val target = pool[idx % pool.size]
    val options = remember(idx) {
        (pool.filter { it.id != target.id }.shuffled().take(2) + target).shuffled()
    }
    var chosenId by remember(idx) { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CharacterSpeechBubble(
                character = CompanionCharacter.LEO,
                message = "Tap Play Sound, then guess which animal says '${target.soundWord}'!",
                accentColor = MeadowGreen,
                onSpeak = { onSpeak("Who says ${target.soundWord}?", CompanionCharacter.LEO) }
            )
        }
        item {
            PlayfulButton(
                text = "Play Sound",
                onClick = { onSfx(target.sfx) },
                containerColor = MeadowGreen,
                testTag = "animal_play_quiz_sound"
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { opt ->
                    val isPicked = chosenId == opt.id
                    val right = opt.id == target.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .clickable {
                                chosenId = opt.id
                                if (right) {
                                    onSfx(SoundEffect.STAR)
                                    onSpeak("${AppStrings.correct.get(lang)} ${target.name.get(lang)}", CompanionCharacter.LEO)
                                    onComplete("animal_quiz_${target.id}", 2)
                                } else {
                                    onSfx(SoundEffect.WRONG)
                                    onSpeak(AppStrings.tryAgain.get(lang), CompanionCharacter.LEO)
                                }
                            },
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isPicked && right -> MeadowGreen
                            isPicked && !right -> CoralJoy
                            else -> MeadowSoft
                        },
                        border = BorderStroke(2.dp, MeadowGreen.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Hearing, contentDescription = null, tint = if (isPicked) Color.White else MeadowGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                opt.name.get(lang),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isPicked) Color.White else CocoaInk
                            )
                        }
                    }
                }
            }
        }
        item {
            PlayfulButton(
                text = AppStrings.next.get(lang) + " →",
                onClick = { idx++ },
                containerColor = MeadowGreen
            )
        }
    }
}
