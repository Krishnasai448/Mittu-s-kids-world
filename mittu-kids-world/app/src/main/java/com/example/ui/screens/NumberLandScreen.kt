package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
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
import com.example.content.AbcAndMathContent
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.PlayfulButton
import com.example.ui.components.ShapeGraphic
import com.example.ui.components.TopWorldBar
import com.example.ui.components.TracingPad
import com.example.ui.theme.BerryLavender
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.PeachSoft
import com.example.ui.theme.PeachWarm
import com.example.ui.theme.SunshineAmber
import com.example.ui.viewmodel.MittuUiState

@Composable
fun NumberLandScreen(
    state: MittuUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("1–100", "Count & +/-", "Shapes", "Trace")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        TopWorldBar(
            title = AppStrings.numberLand.get(lang),
            stars = state.availableStars,
            isMuted = state.settings.quietMode,
            accentColor = PeachWarm,
            onBack = onBack,
            onToggleMute = onToggleMute,
            onSpeakTitle = { onSpeak(AppStrings.numberLand.get(lang), CompanionCharacter.BUNNY) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = tab == idx,
                    onClick = {
                        onSfx(SoundEffect.TAP)
                        tab = idx
                    },
                    label = { Text(label, fontWeight = FontWeight.Bold, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PeachWarm,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("math_tab_$idx")
                )
            }
        }

        when (tab) {
            0 -> NumbersGridTab(state, onSpeak, onSfx, onComplete)
            1 -> MathQuizTab(state, onSpeak, onSfx, onComplete)
            2 -> ShapesAndPatternsTab(state, onSpeak, onSfx, onComplete)
            else -> NumberTraceTab(onSpeak, onSfx, onComplete)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumbersGridTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var selected by remember { mutableIntStateOf(1) }
    val word = AbcAndMathContent.numberWords[selected]?.get(lang) ?: selected.toString()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = PeachSoft,
            border = BorderStroke(2.dp, PeachWarm)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = PeachWarm,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(selected.toString(), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(word, style = MaterialTheme.typography.headlineMedium, color = CocoaInk)
                    if (selected <= 20) {
                        Spacer(modifier = Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(selected) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineAmber, modifier = Modifier.size(16.dp))
                            }
                        }
                    } else {
                        Text("Tap any number 1 to 100!", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 54.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items((1..100).toList()) { num ->
                val isSel = num == selected
                Surface(
                    modifier = Modifier
                        .height(50.dp)
                        .clickable {
                            selected = num
                            onSfx(SoundEffect.TAP)
                            val lbl = AbcAndMathContent.numberWords[num]?.get(lang) ?: num.toString()
                            onSpeak(lbl, CompanionCharacter.BUNNY)
                            if (num % 5 == 0) onComplete("num_$num", 1)
                        }
                        .testTag("num_cell_$num"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSel) PeachWarm else Color.White,
                    border = BorderStroke(1.5.dp, if (isSel) PeachWarm else Color(0xFFEBDCC2))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            num.toString(),
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) Color.White else CocoaInk
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MathQuizTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var round by remember { mutableIntStateOf(0) }
    val mode = round % 3 // 0 = Counting, 1 = Addition, 2 = Subtraction/Compare
    val a = remember(round) { ((round * 3) % 6) + 2 }
    val b = remember(round) { ((round * 2) % 4) + 1 }
    val answer = when (mode) {
        0 -> a
        1 -> a + b
        else -> (a + 3) - b
    }
    val questionText = when (mode) {
        0 -> "Count the glowing stars!"
        1 -> "Bunny adds: $a + $b = ?"
        else -> "Subtract: ${a + 3} - $b = ?"
    }
    val options = remember(round) {
        listOf(answer, answer + 1, (answer - 1).coerceAtLeast(1)).distinct().let { base ->
            if (base.size < 3) (base + (answer + 2)).distinct() else base
        }.shuffled()
    }
    var picked by remember(round) { mutableStateOf<Int?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CharacterSpeechBubble(
                character = CompanionCharacter.BUNNY,
                message = questionText,
                accentColor = PeachWarm,
                onSpeak = { onSpeak(questionText, CompanionCharacter.BUNNY) }
            )
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, PeachWarm.copy(alpha = 0.4f))
            ) {
                FlowRow(
                    modifier = Modifier.padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val countToShow = if (mode == 0) a else if (mode == 1) a + b else a + 3
                    repeat(countToShow) { idx ->
                        val crossed = mode == 2 && idx >= (countToShow - b)
                        Icon(
                            Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (crossed) Color.LightGray else SunshineAmber,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                options.forEach { opt ->
                    val isPicked = picked == opt
                    val right = opt == answer
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(82.dp)
                            .clickable {
                                picked = opt
                                if (right) {
                                    onSfx(SoundEffect.STAR)
                                    onSpeak("${AppStrings.correct.get(lang)} $answer!", CompanionCharacter.BUNNY)
                                    onComplete("math_q_$round", 2)
                                } else {
                                    onSfx(SoundEffect.WRONG)
                                    onSpeak(AppStrings.tryAgain.get(lang), CompanionCharacter.BUNNY)
                                }
                            }
                            .testTag("math_opt_$opt"),
                        shape = RoundedCornerShape(22.dp),
                        color = when {
                            isPicked && right -> MeadowGreen
                            isPicked && !right -> CoralJoy
                            else -> PeachSoft
                        },
                        border = BorderStroke(2.dp, PeachWarm)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                opt.toString(),
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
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
                onClick = { round++ },
                containerColor = PeachWarm,
                testTag = "math_next_button"
            )
        }
    }
}

@Composable
private fun ShapesAndPatternsTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var patIdx by remember { mutableIntStateOf(0) }
    val pattern = AbcAndMathContent.patternQuestions[patIdx]
    var solved by remember(patIdx) { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Tap Shapes to Learn!", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AbcAndMathContent.shapes.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        row.forEach { s ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(112.dp)
                                    .clickable {
                                        onSfx(SoundEffect.TAP)
                                        onSpeak(s.name.get(lang), CompanionCharacter.BUNNY)
                                        onComplete("shape_${s.id}", 1)
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White,
                                border = BorderStroke(2.dp, Color(s.colorHex).copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    ShapeGraphic(s.id, Color(s.colorHex), modifier = Modifier.size(54.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(s.name.get(lang), style = MaterialTheme.typography.labelLarge, color = CocoaInk, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, BerryLavender.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Complete the Pattern!", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pattern.sequence.forEach { shape ->
                            ShapeGraphic(shape, Color(pattern.colorHex), modifier = Modifier.size(36.dp))
                        }
                        Text("?", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = BerryLavender)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pattern.options.forEach { opt ->
                            val isRight = opt == pattern.answer
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(66.dp)
                                    .clickable {
                                        if (isRight) {
                                            solved = true
                                            onSfx(SoundEffect.STAR)
                                            onSpeak("Pattern complete!", CompanionCharacter.BUNNY)
                                            onComplete("pattern_$patIdx", 2)
                                        } else {
                                            onSfx(SoundEffect.WRONG)
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = if (solved && isRight) MeadowGreen.copy(alpha = 0.25f) else PeachSoft
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    ShapeGraphic(opt, Color(pattern.colorHex), modifier = Modifier.size(38.dp))
                                }
                            }
                        }
                    }
                    if (solved) {
                        PlayfulButton(
                            text = "Next Pattern →",
                            onClick = { patIdx = (patIdx + 1) % AbcAndMathContent.patternQuestions.size },
                            containerColor = MeadowGreen,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberTraceTab(
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    var num by remember { mutableIntStateOf(1) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Trace Number $num!", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
        TracingPad(
            guideText = num.toString(),
            accentColor = PeachWarm,
            onTracedEnough = {
                onSfx(SoundEffect.STAR)
                onSpeak("Super tracing $num!", CompanionCharacter.BUNNY)
                onComplete("trace_num_$num", 2)
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PlayfulButton(
                text = "← Prev",
                onClick = { num = if (num <= 0) 9 else num - 1 },
                containerColor = Color.White,
                contentColor = CocoaInk,
                modifier = Modifier.weight(1f)
            )
            PlayfulButton(
                text = "Next →",
                onClick = { num = (num + 1) % 10 },
                containerColor = PeachWarm,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
