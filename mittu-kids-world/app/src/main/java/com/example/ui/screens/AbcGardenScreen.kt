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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.audio.SoundEffect
import com.example.audio.VoiceListenState
import com.example.content.AbcAndMathContent
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.core.model.WorldId
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.OptionalVoiceQuizButton
import com.example.ui.components.PlayfulButton
import com.example.ui.components.TopWorldBar
import com.example.ui.components.TracingPad
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunshineSoft
import com.example.ui.viewmodel.MittuUiState

@Composable
fun AbcGardenScreen(
    state: MittuUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit,
    onStartVoice: ((String) -> Unit) -> Unit,
    onClearVoice: () -> Unit
) {
    val lang = state.settings.language
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("A–Z", "Spell", "Quiz", "Trace")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        TopWorldBar(
            title = AppStrings.abcGarden.get(lang),
            stars = state.availableStars,
            isMuted = state.settings.quietMode,
            accentColor = SkyBluePrimary,
            onBack = onBack,
            onToggleMute = onToggleMute,
            onSpeakTitle = { onSpeak(AppStrings.abcGarden.get(lang), CompanionCharacter.MITTU) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = tab == idx,
                    onClick = {
                        onSfx(SoundEffect.TAP)
                        tab = idx
                        onClearVoice()
                    },
                    label = { Text(label, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SkyBluePrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("abc_tab_$idx")
                )
            }
        }

        when (tab) {
            0 -> AbcLearnTab(state, onSpeak, onSfx, onComplete, onStartVoice)
            1 -> AbcSpellTab(state, onSpeak, onSfx, onComplete)
            2 -> AbcQuizTab(state, onSpeak, onSfx, onComplete)
            else -> AbcTraceTab(state, onSpeak, onSfx, onComplete)
        }
    }
}

@Composable
private fun AbcLearnTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit,
    onStartVoice: ((String) -> Unit) -> Unit
) {
    val lang = state.settings.language
    var selectedIndex by remember { mutableIntStateOf(0) }
    val item = AbcAndMathContent.letters[selectedIndex]
    val accent = Color(item.colorHex)
    var voiceFeedback by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(AbcAndMathContent.letters) { idx, letter ->
                    val isSel = idx == selectedIndex
                    Surface(
                        modifier = Modifier
                            .size(54.dp)
                            .clickable {
                                onSfx(SoundEffect.TAP)
                                selectedIndex = idx
                                voiceFeedback = null
                                onSpeak("${letter.upper}. ${letter.word}. ${letter.meaning.get(lang)}", CompanionCharacter.MITTU)
                                onComplete("letter_${letter.upper}", 1)
                            }
                            .testTag("abc_letter_${letter.upper}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isSel) Color(letter.colorHex) else Color.White,
                        border = BorderStroke(2.dp, Color(letter.colorHex).copy(alpha = if (isSel) 1f else 0.45f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = letter.upper.toString(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSel) Color.White else CocoaInk
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(30.dp),
                color = Color.White,
                border = BorderStroke(3.dp, accent.copy(alpha = 0.5f)),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = accent.copy(alpha = 0.14f),
                        modifier = Modifier.size(132.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${item.upper}${item.lower}",
                                fontSize = 60.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = item.word,
                        style = MaterialTheme.typography.displayMedium,
                        color = CocoaInk
                    )
                    Text(
                        text = "/${item.phonetic}/  •  ${item.meaning.get(lang)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = accent
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = item.sentence.get(lang),
                        style = MaterialTheme.typography.bodyLarge,
                        color = CocoaMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PlayfulButton(
                            text = AppStrings.listen.get(lang),
                            onClick = {
                                onSpeak("${item.upper} is for ${item.word}. ${item.sentence.get(lang)}", CompanionCharacter.MITTU)
                            },
                            containerColor = accent,
                            testTag = "abc_listen_button"
                        )
                        OptionalVoiceQuizButton(
                            label = "Say '${item.word}'",
                            isListening = state.voiceListenState is VoiceListenState.Listening,
                            onStartListen = {
                                onStartVoice { heard ->
                                    if (heard.contains(item.word, ignoreCase = true) ||
                                        heard.equals(item.upper.toString(), ignoreCase = true)
                                    ) {
                                        onSfx(SoundEffect.STAR)
                                        voiceFeedback = "Yay! You said ${item.word}!"
                                        onComplete("voice_${item.upper}", 2)
                                    } else {
                                        voiceFeedback = "I heard '$heard'. Try saying ${item.word}!"
                                    }
                                }
                            }
                        )
                    }
                    if (voiceFeedback != null || state.voiceListenState is VoiceListenState.Unavailable) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val msg = voiceFeedback ?: (state.voiceListenState as? VoiceListenState.Unavailable)?.reason.orEmpty()
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SkyBluePrimary,
                            textAlign = TextAlign.Center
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
                PlayfulButton(
                    text = "← Prev",
                    onClick = {
                        onSfx(SoundEffect.TAP)
                        selectedIndex = (selectedIndex - 1 + AbcAndMathContent.letters.size) % AbcAndMathContent.letters.size
                    },
                    containerColor = Color.White,
                    contentColor = CocoaInk,
                    modifier = Modifier.weight(1f),
                    testTag = "abc_prev_button"
                )
                PlayfulButton(
                    text = AppStrings.next.get(lang) + " →",
                    onClick = {
                        onSfx(SoundEffect.TAP)
                        selectedIndex = (selectedIndex + 1) % AbcAndMathContent.letters.size
                    },
                    containerColor = MeadowGreen,
                    modifier = Modifier.weight(1f),
                    testTag = "abc_next_button"
                )
            }
        }
    }
}

@Composable
private fun AbcSpellTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var wordIdx by remember { mutableIntStateOf(0) }
    val item = AbcAndMathContent.spellingWords[wordIdx]
    val typed = remember(wordIdx) { mutableStateListOf<Char>() }
    val letterPool = remember(wordIdx) {
        (item.word.toList() + listOf('A', 'E', 'O', 'M')).distinct().shuffled()
    }
    var solved by remember(wordIdx) { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CharacterSpeechBubble(
                character = CompanionCharacter.MITTU,
                message = "Spell: ${item.hint.get(lang)}",
                accentColor = SkyBluePrimary,
                onSpeak = { onSpeak("Spell ${item.word}. ${item.hint.get(lang)}", CompanionCharacter.MITTU) }
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                item.word.forEachIndexed { idx, _ ->
                    val ch = typed.getOrNull(idx)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (solved) MeadowGreen else Color.White,
                        border = BorderStroke(3.dp, if (solved) MeadowGreen else SkyBluePrimary),
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ch?.toString() ?: "_",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (solved) Color.White else CocoaInk
                            )
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                letterPool.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { ch ->
                            Surface(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clickable(enabled = !solved) {
                                        onSfx(SoundEffect.TAP)
                                        if (typed.size < item.word.length) {
                                            typed.add(ch)
                                            val current = typed.joinToString("")
                                            if (current.length == item.word.length) {
                                                if (current == item.word) {
                                                    solved = true
                                                    onSfx(SoundEffect.STAR)
                                                    onSpeak("Excellent! ${item.word}!", CompanionCharacter.MITTU)
                                                    onComplete("spell_${item.word}", 3)
                                                } else {
                                                    onSfx(SoundEffect.WRONG)
                                                    typed.clear()
                                                }
                                            }
                                        }
                                    }
                                    .testTag("spell_key_$ch"),
                                shape = RoundedCornerShape(18.dp),
                                color = SkyBlueLight,
                                border = BorderStroke(2.dp, SkyBluePrimary.copy(alpha = 0.5f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(ch.toString(), fontSize = 26.sp, fontWeight = FontWeight.Bold, color = CocoaInk)
                                }
                            }
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                IconButton(
                    onClick = { if (typed.isNotEmpty()) typed.removeAt(typed.lastIndex) },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(SunshineSoft)
                ) {
                    Icon(Icons.Rounded.Backspace, contentDescription = "Backspace", tint = CocoaInk)
                }
                PlayfulButton(
                    text = AppStrings.next.get(lang),
                    onClick = {
                        wordIdx = (wordIdx + 1) % AbcAndMathContent.spellingWords.size
                    },
                    containerColor = if (solved) MeadowGreen else SkyBluePrimary,
                    testTag = "spell_next_button"
                )
            }
        }
    }
}

@Composable
private fun AbcQuizTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var qIdx by remember { mutableIntStateOf(0) }
    val target = AbcAndMathContent.letters[(qIdx * 3) % AbcAndMathContent.letters.size]
    val options = remember(qIdx) {
        val distractors = AbcAndMathContent.letters.filter { it.upper != target.upper }.shuffled().take(2)
        (distractors + target).shuffled()
    }
    var selected by remember(qIdx) { mutableStateOf<Char?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            val prompt = "Which letter starts the word '${target.word}' (${target.meaning.get(lang)})?"
            CharacterSpeechBubble(
                character = CompanionCharacter.MITTU,
                message = prompt,
                accentColor = SkyBluePrimary,
                onSpeak = { onSpeak(prompt, CompanionCharacter.MITTU) }
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                options.forEach { opt ->
                    val isPicked = selected == opt.upper
                    val isRight = opt.upper == target.upper
                    val bg = when {
                        isPicked && isRight -> MeadowGreen
                        isPicked && !isRight -> CoralJoy
                        else -> Color.White
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp)
                            .clickable {
                                selected = opt.upper
                                if (isRight) {
                                    onSfx(SoundEffect.STAR)
                                    onSpeak("${AppStrings.correct.get(lang)} ${target.upper} is for ${target.word}", CompanionCharacter.MITTU)
                                    onComplete("quiz_${target.upper}", 2)
                                } else {
                                    onSfx(SoundEffect.WRONG)
                                    onSpeak(AppStrings.tryAgain.get(lang), CompanionCharacter.MITTU)
                                }
                            }
                            .testTag("abc_quiz_opt_${opt.upper}"),
                        shape = RoundedCornerShape(24.dp),
                        color = bg,
                        border = BorderStroke(3.dp, Color(opt.colorHex).copy(alpha = 0.6f)),
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "${opt.upper}${opt.lower}",
                                fontSize = 36.sp,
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
                onClick = { qIdx++ },
                containerColor = SkyBluePrimary,
                testTag = "abc_quiz_next"
            )
        }
    }
}

@Composable
private fun AbcTraceTab(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    var idx by remember { mutableIntStateOf(0) }
    val letter = AbcAndMathContent.letters[idx]
    var traced by remember(idx) { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Trace '${letter.upper}' with your finger!",
            style = MaterialTheme.typography.titleLarge,
            color = CocoaInk
        )
        TracingPad(
            guideText = letter.upper.toString(),
            accentColor = Color(letter.colorHex),
            onTracedEnough = {
                if (!traced) {
                    traced = true
                    onSfx(SoundEffect.STAR)
                    onSpeak("Lovely tracing ${letter.upper}!", CompanionCharacter.MITTU)
                    onComplete("trace_${letter.upper}", 2)
                }
            }
        )
        if (traced) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MeadowGreen)
                Text("Great tracing! +2 stars", color = MeadowGreen, fontWeight = FontWeight.Bold)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PlayfulButton(
                text = "← Prev",
                onClick = { idx = (idx - 1 + AbcAndMathContent.letters.size) % AbcAndMathContent.letters.size },
                containerColor = Color.White,
                contentColor = CocoaInk,
                modifier = Modifier.weight(1f)
            )
            PlayfulButton(
                text = "Next →",
                onClick = { idx = (idx + 1) % AbcAndMathContent.letters.size },
                containerColor = MeadowGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
