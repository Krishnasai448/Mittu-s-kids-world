package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.MelodyTrack
import com.example.content.AppStrings
import com.example.content.StoriesAndSongsContent
import com.example.core.model.CompanionCharacter
import com.example.ui.components.StarBadgePill
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.viewmodel.MittuUiState

@Composable
fun SongsScreen(
    state: MittuUiState,
    onPlaySong: (String, MelodyTrack) -> Unit,
    onSpeakLyrics: (String, CompanionCharacter) -> Unit
) {
    val lang = state.settings.language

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
            Text(AppStrings.navSongs.get(lang) + " & Rhymes", style = MaterialTheme.typography.headlineLarge, color = CocoaInk)
            StarBadgePill(state.availableStars)
        }
        if (state.settings.quietMode || !state.settings.musicEnabled) {
            Surface(
                color = Color(0xFFFFF4C8),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(
                    "Music is muted right now. Tap the speaker icon on Home or turn Music ON in Parent Dashboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CocoaInk,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(StoriesAndSongsContent.songs, key = { it.id }) { song ->
                val accent = Color(song.colorHex)
                val playing = state.activeSongId == song.id
                val lines = song.lyrics.get(lang).split("\n")
                val activeLineIdx = if (playing) (state.activeSongLineRatio * lines.size).toInt().coerceIn(0, lines.lastIndex) else -1

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.White,
                    border = BorderStroke(if (playing) 3.dp else 2.dp, accent.copy(alpha = if (playing) 1f else 0.45f)),
                    shadowElevation = if (playing) 4.dp else 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.16f),
                                modifier = Modifier.size(52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(song.title.get(lang), style = MaterialTheme.typography.titleLarge, color = CocoaInk)
                                Text(song.category.get(lang), style = MaterialTheme.typography.labelMedium, color = accent)
                            }
                            IconButton(
                                onClick = { onSpeakLyrics(song.lyrics.get(lang), CompanionCharacter.MITTU) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Read lyrics", tint = SkyBluePrimary)
                            }
                            IconButton(
                                onClick = { onPlaySong(song.id, song.melody) },
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(if (playing) MeadowGreen else accent)
                                    .testTag("song_play_${song.id}")
                            ) {
                                Icon(
                                    imageVector = if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playing) "Stop" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        if (playing) {
                            LinearProgressIndicator(
                                progress = { state.activeSongLineRatio.coerceIn(0f, 1f) },
                                color = accent,
                                trackColor = accent.copy(alpha = 0.18f),
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            lines.forEachIndexed { idx, line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (idx == activeLineIdx) accent else CocoaInk,
                                    fontWeight = if (idx == activeLineIdx) FontWeight.ExtraBold else FontWeight.Medium
                                )
                            }
                        }
                        Text(
                            text = song.licenseNote,
                            style = MaterialTheme.typography.labelMedium,
                            color = CocoaMuted
                        )
                    }
                }
            }
        }
    }
}
