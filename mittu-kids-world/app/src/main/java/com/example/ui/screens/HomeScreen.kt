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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.data.local.MittuRepository
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.MascotAvatar
import com.example.ui.components.StarBadgePill
import com.example.ui.theme.BerryLavender
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CoralSoft
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowSoft
import com.example.ui.theme.PeachSoft
import com.example.ui.theme.PeachWarm
import com.example.ui.theme.RoseBlossom
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineSoft
import com.example.ui.theme.TealAdventure
import com.example.ui.theme.TealSoft
import com.example.ui.viewmodel.MittuUiState

private data class WorldCardModel(
    val tag: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val mascot: CompanionCharacter,
    val bgColor: Color,
    val accentColor: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    state: MittuUiState,
    onOpenWorld: (String) -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenParent: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeakGreeting: () -> Unit
) {
    val lang = state.settings.language
    val worlds = listOf(
        WorldCardModel(
            "world_abc", AppStrings.abcGarden.get(lang), AppStrings.abcSub.get(lang),
            Icons.AutoMirrored.Rounded.MenuBook, CompanionCharacter.MITTU,
            SkyBlueLight, SkyBluePrimary
        ) { onOpenWorld("abc") },
        WorldCardModel(
            "world_math", AppStrings.numberLand.get(lang), AppStrings.numberSub.get(lang),
            Icons.Rounded.Calculate, CompanionCharacter.BUNNY,
            PeachSoft, PeachWarm
        ) { onOpenWorld("math") },
        WorldCardModel(
            "world_animals", AppStrings.animalKingdom.get(lang), AppStrings.animalSub.get(lang),
            Icons.Rounded.Pets, CompanionCharacter.LEO,
            MeadowSoft, MeadowGreen
        ) { onOpenWorld("animals") },
        WorldCardModel(
            "world_creative", AppStrings.creativeWorld.get(lang), AppStrings.creativeSub.get(lang),
            Icons.Rounded.Brush, CompanionCharacter.MITTU,
            RoseSoft, RoseBlossom
        ) { onOpenWorld("creative") },
        WorldCardModel(
            "world_games", AppStrings.brainGames.get(lang), AppStrings.brainSub.get(lang),
            Icons.Rounded.Extension, CompanionCharacter.LEO,
            BerrySoft, BerryLavender
        ) { onOpenWorld("games") },
        WorldCardModel(
            "world_daily", AppStrings.dailyLife.get(lang), AppStrings.dailySub.get(lang),
            Icons.Rounded.SelfImprovement, CompanionCharacter.BUNNY,
            TealSoft, TealAdventure
        ) { onOpenWorld("daily") }
    )

    val completedMissions = state.missions.count { it.completed }
    val totalMissions = state.missions.size.coerceAtLeast(1)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AppStrings.appTitle.get(lang),
                        style = MaterialTheme.typography.headlineLarge,
                        color = SkyBlueDeep,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = AppStrings.tagline.get(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = CocoaMuted
                    )
                }
                StarBadgePill(
                    stars = state.availableStars,
                    modifier = Modifier.testTag("home_stars_pill"),
                    onClick = { onOpenWorld("garden") }
                )
                IconButton(
                    onClick = onOpenLanguage,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_language_button")
                ) {
                    Icon(Icons.Rounded.Translate, contentDescription = "Language", tint = SkyBluePrimary)
                }
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_mute_button")
                ) {
                    Icon(
                        imageVector = if (state.settings.quietMode) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Sound",
                        tint = if (state.settings.quietMode) Color.Gray else MeadowGreen
                    )
                }
                IconButton(
                    onClick = onOpenParent,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_parent_button")
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = "Parent Dashboard", tint = SunshineAmber)
                }
            }
        }

        // Hero Banner
        item {
            val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_world_banner) else null
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_world_banner,
                    contentDescription = "Magical learning world",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.42f))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-10).dp)
                ) {
                    MascotAvatar(R.drawable.img_mittu_mascot, "Mittu", size = 48.dp)
                    MascotAvatar(R.drawable.img_bunny_mascot, "Bunny", size = 48.dp)
                    MascotAvatar(R.drawable.img_leo_mascot, "Leo", size = 48.dp)
                    Spacer(modifier = Modifier.width(18.dp))
                    Text(
                        text = if (state.settings.childNickname.isNotBlank())
                            "Hi, ${state.settings.childNickname}!"
                        else
                            AppStrings.startPlaying.get(lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Character Welcome Bubble
        item {
            CharacterSpeechBubble(
                character = CompanionCharacter.MITTU,
                message = AppStrings.welcomeGreeting.get(lang),
                accentColor = SkyBluePrimary,
                onSpeak = onSpeakGreeting
            )
        }

        // Six Interactive Worlds Grid (2 per row)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                worlds.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { world ->
                            WorldTileCard(
                                model = world,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Class 1 quick banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenWorld("class1") }
                    .testTag("home_class1_banner"),
                shape = RoundedCornerShape(24.dp),
                color = CoralSoft,
                border = BorderStroke(2.dp, CoralJoy.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CoralJoy,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = AppStrings.navClass1.get(lang) + " • School Zone",
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk
                        )
                        Text(
                            text = "English • Math • EVS • General Knowledge",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CocoaMuted
                        )
                    }
                }
            }
        }

        // Daily Mission Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SunshineSoft,
                border = BorderStroke(2.dp, SunshineAmber.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = AppStrings.dailyMission.get(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = CocoaInk
                        )
                        Text(
                            text = "$completedMissions / $totalMissions",
                            style = MaterialTheme.typography.titleMedium,
                            color = SunshineAmber,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { completedMissions.toFloat() / totalMissions.toFloat() },
                        color = MeadowGreen,
                        trackColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (completedMissions >= totalMissions && state.missions.isNotEmpty()) {
                        Text(
                            text = AppStrings.missionComplete.get(lang),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MeadowGreen,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        state.missions.take(3).forEach { mission ->
                            val def = MittuRepository.DAILY_MISSION_DEFINITIONS.firstOrNull { it.id == mission.missionId }
                            if (def != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable { onOpenWorld(def.worldKey) },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (mission.completed) MeadowGreen else Color.LightGray,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = def.title.get(lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CocoaInk,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${mission.currentCount}/${mission.targetCount}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CocoaMuted
                                    )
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
private fun WorldTileCard(
    model: WorldCardModel,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(166.dp)
            .clickable(onClick = model.onClick)
            .testTag(model.tag),
        shape = RoundedCornerShape(26.dp),
        color = model.bgColor,
        border = BorderStroke(2.dp, model.accentColor.copy(alpha = 0.45f)),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = model.accentColor,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = model.icon,
                            contentDescription = model.title,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                MascotAvatar(
                    resId = model.mascot.avatarRes,
                    contentDescription = model.mascot.id,
                    size = 42.dp,
                    borderColor = Color.White
                )
            }
            Column {
                Text(
                    text = model.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = CocoaInk,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = model.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CocoaMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
