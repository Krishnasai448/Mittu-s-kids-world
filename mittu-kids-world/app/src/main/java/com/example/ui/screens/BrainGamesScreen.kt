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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEffect
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.PlayfulButton
import com.example.ui.components.ShapeGraphic
import com.example.ui.components.TopWorldBar
import com.example.ui.theme.BerryLavender
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowSoft
import com.example.ui.theme.PeachSoft
import com.example.ui.theme.PeachWarm
import com.example.ui.theme.RainbowBlue
import com.example.ui.theme.RainbowGreen
import com.example.ui.theme.RainbowOrange
import com.example.ui.theme.RainbowRed
import com.example.ui.theme.RainbowYellow
import com.example.ui.theme.SunshineAmber
import com.example.ui.viewmodel.MittuUiState
import kotlinx.coroutines.delay

@Composable
fun BrainGamesScreen(
    state: MittuUiState,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val lang = state.settings.language
    var tab by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        TopWorldBar(
            title = AppStrings.brainGames.get(lang),
            stars = state.availableStars,
            isMuted = state.settings.quietMode,
            accentColor = BerryLavender,
            onBack = onBack,
            onToggleMute = onToggleMute,
            onSpeakTitle = { onSpeak(AppStrings.brainGames.get(lang), CompanionCharacter.LEO) }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Memory", "Maze", "Sort", "Missing").forEachIndexed { idx, label ->
                FilterChip(
                    selected = tab == idx,
                    onClick = { onSfx(SoundEffect.TAP); tab = idx },
                    label = { Text(label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BerryLavender, selectedLabelColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("games_tab_$idx")
                )
            }
        }

        when (tab) {
            0 -> MemoryMatchGame(onSpeak, onSfx, onComplete)
            1 -> BunnyMazeGame(onSpeak, onSfx, onComplete)
            2 -> SortingGame(onSpeak, onSfx, onComplete)
            else -> MissingObjectGame(onSpeak, onSfx, onComplete)
        }
    }
}

private data class MemCard(val id: Int, val shape: String, val color: Color)

@Composable
private fun MemoryMatchGame(
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    var gameSeed by remember { mutableIntStateOf(0) }
    val cards = remember(gameSeed) {
        val pairs = listOf(
            "circle" to RainbowRed,
            "square" to RainbowBlue,
            "triangle" to RainbowYellow,
            "star" to BerryLavender,
            "diamond" to RainbowGreen,
            "rectangle" to RainbowOrange
        )
        (pairs + pairs).shuffled().mapIndexed { idx, (s, c) -> MemCard(idx, s, c) }
    }
    val matched = remember(gameSeed) { mutableStateListOf<Int>() }
    var firstPick by remember(gameSeed) { mutableStateOf<Int?>(null) }
    var secondPick by remember(gameSeed) { mutableStateOf<Int?>(null) }
    var moves by remember(gameSeed) { mutableIntStateOf(0) }

    LaunchedEffect(firstPick, secondPick) {
        val f = firstPick
        val s = secondPick
        if (f != null && s != null) {
            delay(650L)
            if (cards[f].shape == cards[s].shape) {
                matched.add(f)
                matched.add(s)
                onSfx(SoundEffect.CORRECT)
                if (matched.size == cards.size) {
                    onSfx(SoundEffect.STAR)
                    onSpeak("Amazing memory! You matched all pairs!", CompanionCharacter.LEO)
                    onComplete("memory_$gameSeed", 3)
                }
            } else {
                onSfx(SoundEffect.WRONG)
            }
            firstPick = null
            secondPick = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Match the Shape Pairs! • Moves: $moves", style = MaterialTheme.typography.titleMedium, color = CocoaInk)
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(cards) { idx, card ->
                val revealed = idx in matched || idx == firstPick || idx == secondPick
                Surface(
                    modifier = Modifier
                        .height(92.dp)
                        .clickable {
                            if (revealed || secondPick != null) return@clickable
                            onSfx(SoundEffect.TAP)
                            if (firstPick == null) {
                                firstPick = idx
                            } else {
                                secondPick = idx
                                moves++
                            }
                        }
                        .testTag("mem_card_$idx"),
                    shape = RoundedCornerShape(20.dp),
                    color = if (idx in matched) MeadowSoft else if (revealed) Color.White else BerrySoft,
                    border = BorderStroke(2.5.dp, if (revealed) card.color else BerryLavender)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (revealed) {
                            ShapeGraphic(card.shape, card.color, modifier = Modifier.size(52.dp))
                        } else {
                            Icon(Icons.Rounded.QuestionMark, contentDescription = "Hidden card", tint = BerryLavender, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }
        }
        PlayfulButton(
            text = "New Game",
            onClick = { gameSeed++ },
            containerColor = BerryLavender
        )
    }
}

@Composable
private fun BunnyMazeGame(
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    // 5x5 grid: 0 = path, 1 = wall
    val grid = remember {
        listOf(
            listOf(0, 0, 1, 0, 0),
            listOf(1, 0, 1, 0, 1),
            listOf(0, 0, 0, 0, 0),
            listOf(0, 1, 1, 1, 0),
            listOf(0, 0, 0, 1, 0)
        )
    }
    var row by remember { mutableIntStateOf(0) }
    var col by remember { mutableIntStateOf(0) }
    val won = row == 4 && col == 4

    fun tryMove(dr: Int, dc: Int) {
        val nr = row + dr
        val nc = col + dc
        if (nr in 0..4 && nc in 0..4 && grid[nr][nc] == 0) {
            row = nr; col = nc
            onSfx(SoundEffect.TAP)
            if (nr == 4 && nc == 4) {
                onSfx(SoundEffect.STAR)
                onSpeak("Yay! You helped Bunny reach the garden!", CompanionCharacter.BUNNY)
                onComplete("maze_1", 3)
            }
        } else {
            onSfx(SoundEffect.WRONG)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (won) "Hooray! Bunny reached the Goal!" else "Guide Leo to the Green Flag!",
            style = MaterialTheme.typography.titleLarge,
            color = if (won) MeadowGreen else CocoaInk
        )
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (r in 0..4) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (c in 0..4) {
                        val isWall = grid[r][c] == 1
                        val isPlayer = r == row && c == col
                        val isGoal = r == 4 && c == 4
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isWall -> Color(0xFF9C89B8)
                                isPlayer -> BerryLavender
                                isGoal -> MeadowSoft
                                else -> CreamBackground
                            },
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isPlayer) Icon(Icons.Rounded.Pets, contentDescription = "Player", tint = Color.White)
                                else if (isGoal) Icon(Icons.Rounded.Flag, contentDescription = "Goal", tint = MeadowGreen)
                            }
                        }
                    }
                }
            }
        }
        // D-pad controls (large child-friendly touch targets)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(
                onClick = { tryMove(-1, 0) },
                modifier = Modifier.size(56.dp).clip(CircleShape).background(BerrySoft)
            ) { Icon(Icons.Rounded.ArrowUpward, contentDescription = "Up", tint = BerryLavender) }
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                IconButton(
                    onClick = { tryMove(0, -1) },
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(BerrySoft)
                ) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Left", tint = BerryLavender) }
                IconButton(
                    onClick = { tryMove(0, 1) },
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(BerrySoft)
                ) { Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Right", tint = BerryLavender) }
            }
            IconButton(
                onClick = { tryMove(1, 0) },
                modifier = Modifier.size(56.dp).clip(CircleShape).background(BerrySoft)
            ) { Icon(Icons.Rounded.ArrowDownward, contentDescription = "Down", tint = BerryLavender) }
        }
        if (won) {
            PlayfulButton("Play Again", onClick = { row = 0; col = 0 }, containerColor = MeadowGreen)
        }
    }
}

@Composable
private fun SortingGame(
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val items = remember {
        listOf(
            Triple("Apple", "FRUIT", true),
            Triple("Carrot", "VEG", false),
            Triple("Mango", "FRUIT", true),
            Triple("Spinach", "VEG", false),
            Triple("Banana", "FRUIT", true),
            Triple("Potato", "VEG", false)
        )
    }
    var idx by remember { mutableIntStateOf(0) }
    val current = items[idx % items.size]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CharacterSpeechBubble(
            character = CompanionCharacter.BUNNY,
            message = "Sort '${current.first}': Is it a Fruit or a Vegetable?",
            accentColor = BerryLavender,
            onSpeak = { onSpeak("Is ${current.first} a fruit or a vegetable?", CompanionCharacter.BUNNY) }
        )
        Surface(
            shape = CircleShape,
            color = PeachSoft,
            border = BorderStroke(3.dp, PeachWarm),
            modifier = Modifier.size(120.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(current.first, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = CocoaInk)
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            PlayfulButton(
                text = "Fruit",
                onClick = {
                    if (current.third) {
                        onSfx(SoundEffect.STAR); onComplete("sort_${current.first}", 1); idx++
                    } else onSfx(SoundEffect.WRONG)
                },
                containerColor = RainbowRed,
                modifier = Modifier.weight(1f)
            )
            PlayfulButton(
                text = "Vegetable",
                onClick = {
                    if (!current.third) {
                        onSfx(SoundEffect.STAR); onComplete("sort_${current.first}", 1); idx++
                    } else onSfx(SoundEffect.WRONG)
                },
                containerColor = MeadowGreen,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MissingObjectGame(
    onSpeak: (String, CompanionCharacter) -> Unit,
    onSfx: (SoundEffect) -> Unit,
    onComplete: (String, Int) -> Unit
) {
    val all = listOf("Circle", "Square", "Triangle", "Star")
    val colors = listOf(RainbowRed, RainbowBlue, RainbowYellow, BerryLavender)
    var round by remember { mutableIntStateOf(0) }
    val missingIdx = round % 4
    var showAll by remember(round) { mutableStateOf(true) }

    LaunchedEffect(round) {
        delay(2200L)
        showAll = false
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                if (showAll) "Remember these 4 shapes!" else "Which shape went missing?",
                style = MaterialTheme.typography.titleLarge,
                color = CocoaInk
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                all.forEachIndexed { idx, shape ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(2.dp, BerryLavender.copy(alpha = 0.4f)),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (showAll || idx != missingIdx) {
                                ShapeGraphic(shape, colors[idx], modifier = Modifier.size(46.dp))
                            } else {
                                Text("?", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = CoralJoy)
                            }
                        }
                    }
                }
            }
        }
        if (!showAll) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    all.forEachIndexed { idx, shape ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .clickable {
                                    if (idx == missingIdx) {
                                        onSfx(SoundEffect.STAR)
                                        onSpeak("You found the missing $shape!", CompanionCharacter.LEO)
                                        onComplete("missing_$round", 2)
                                        round++
                                    } else {
                                        onSfx(SoundEffect.WRONG)
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = BerrySoft
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(shape, fontWeight = FontWeight.Bold, color = CocoaInk)
                            }
                        }
                    }
                }
            }
        }
    }
}
