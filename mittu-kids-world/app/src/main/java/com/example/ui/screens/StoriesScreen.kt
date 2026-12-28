package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEffect
import com.example.content.AppStrings
import com.example.content.StoriesAndSongsContent
import com.example.content.StoryItem
import com.example.core.model.CompanionCharacter
import com.example.ui.components.MascotAvatar
import com.example.ui.components.PlayfulButton
import com.example.ui.components.StarBadgePill
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RainbowOrange
import com.example.ui.theme.RainbowYellow
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunshineSoft
import com.example.ui.viewmodel.MittuUiState

@Composable
fun StoriesScreen(
    state: MittuUiState,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onStartStoryMusic: () -> Unit,
    onStopMusic: () -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var openStory by remember { mutableStateOf<StoryItem?>(null) }

    if (openStory != null) {
        StoryReaderView(
            story = openStory!!,
            state = state,
            onClose = {
                onStopMusic()
                openStory = null
            },
            onSpeak = onSpeak,
            onSfx = onSfx,
            onStartMusic = onStartStoryMusic,
            onComplete = onComplete
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(AppStrings.navStories.get(lang), style = MaterialTheme.typography.headlineLarge, color = CocoaInk)
            StarBadgePill(state.availableStars)
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(StoriesAndSongsContent.stories, key = { it.id }) { story ->
                val accent = Color(story.coverColorHex)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSfx(SoundEffect.TAP)
                            openStory = story
                            onStartStoryMusic()
                            onSpeak(story.title.get(lang), story.pages.first().speaker)
                        }
                        .testTag("story_card_${story.id}"),
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    border = BorderStroke(2.dp, accent.copy(alpha = 0.5f)),
                    shadowElevation = 3.dp
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = accent.copy(alpha = 0.16f),
                            modifier = Modifier.size(68.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(story.title.get(lang), style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(story.moral.get(lang), style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                            Text("${story.pages.size} pages • Quiz inside", style = MaterialTheme.typography.labelMedium, color = accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryReaderView(
    story: StoryItem,
    state: MittuUiState,
    onClose: () -> Unit,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onStartMusic: () -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var pageIdx by remember(story.id) { mutableIntStateOf(0) }
    val onQuiz = pageIdx >= story.pages.size
    var answered by remember(story.id) { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CocoaInk)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(story.title.get(lang), style = MaterialTheme.typography.titleLarge, color = CocoaInk, modifier = Modifier.weight(1f))
            IconButton(onClick = onStartMusic, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Rounded.MusicNote, contentDescription = "Story music", tint = SkyBluePrimary)
            }
        }

        if (!onQuiz) {
            val page = story.pages[pageIdx]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(listOf(Color(page.bgTopHex), Color(page.bgBottomHex))))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Sun
                    drawCircle(RainbowYellow, radius = 44f, center = Offset(size.width * 0.82f, size.height * 0.24f))
                    // Hills
                    drawCircle(Color(0xFF81C784), radius = size.width * 0.55f, center = Offset(size.width * 0.25f, size.height * 1.25f))
                    drawCircle(Color(0xFF66BB6A), radius = size.width * 0.52f, center = Offset(size.width * 0.78f, size.height * 1.28f))
                    // Clouds
                    drawCircle(Color.White.copy(alpha = 0.85f), 28f, Offset(size.width * 0.2f, size.height * 0.22f))
                    drawCircle(Color.White.copy(alpha = 0.85f), 34f, Offset(size.width * 0.26f, size.height * 0.20f))
                }
                MascotAvatar(
                    resId = page.speaker.avatarRes,
                    contentDescription = page.speaker.id,
                    size = 112.dp,
                    borderColor = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                ) {
                    Text(
                        "Page ${pageIdx + 1} / ${story.pages.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = CocoaInk,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(2.dp, Color(story.coverColorHex).copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(page.text.get(lang), style = MaterialTheme.typography.headlineMedium, color = CocoaInk)
                    PlayfulButton(
                        text = "Read Aloud",
                        onClick = { onSpeak(page.text.get(lang), page.speaker) },
                        containerColor = Color(story.coverColorHex),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PlayfulButton(
                    text = "← Prev",
                    onClick = { if (pageIdx > 0) pageIdx-- },
                    containerColor = Color.White,
                    contentColor = CocoaInk,
                    modifier = Modifier.weight(1f)
                )
                PlayfulButton(
                    text = if (pageIdx == story.pages.lastIndex) "Quiz →" else "Next →",
                    onClick = {
                        pageIdx++
                        if (pageIdx < story.pages.size) {
                            val next = story.pages[pageIdx]
                            onSpeak(next.text.get(lang), next.speaker)
                        } else {
                            onSpeak(story.quizQuestion.get(lang), CompanionCharacter.MITTU)
                        }
                    },
                    containerColor = MeadowGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = SunshineSoft,
                border = BorderStroke(2.dp, RainbowOrange),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Moral: ${story.moral.get(lang)}", style = MaterialTheme.typography.titleLarge, color = CocoaInk, textAlign = TextAlign.Center)
                    Text(story.quizQuestion.get(lang), style = MaterialTheme.typography.headlineMedium, color = CocoaInk)
                    story.quizOptions.forEachIndexed { idx, opt ->
                        val picked = answered == idx
                        val right = idx == story.quizAnswerIndex
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clickable {
                                    answered = idx
                                    if (right) {
                                        onSfx(SoundEffect.STAR)
                                        onSpeak(AppStrings.correct.get(lang), CompanionCharacter.MITTU)
                                        onComplete("story_${story.id}", 3)
                                    } else {
                                        onSfx(SoundEffect.WRONG)
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                picked && right -> MeadowGreen
                                picked && !right -> CoralJoy
                                else -> Color.White
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(opt.get(lang), color = if (picked) Color.White else CocoaInk, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    PlayfulButton("Done", onClick = onClose, containerColor = SkyBluePrimary, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
