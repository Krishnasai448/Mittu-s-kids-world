package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.model.AppLanguage
import com.example.data.local.PinSecurity
import com.example.ui.components.PlayfulButton
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CoralJoy
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineSoft
import com.example.ui.viewmodel.MittuUiState
import com.example.ui.viewmodel.MittuViewModel

@Composable
fun ParentDashboardScreen(
    state: MittuUiState,
    viewModel: MittuViewModel,
    onBack: () -> Unit,
    onToggleLockTask: (Boolean) -> Unit
) {
    var unlocked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = CocoaInk)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Parent Dashboard", style = MaterialTheme.typography.headlineMedium, color = CocoaInk)
        }

        if (!unlocked) {
            ParentPinGate(
                hasPin = state.settings.hasParentPin,
                onCreatePin = { pin ->
                    val ok = viewModel.saveParentPin(pin)
                    if (ok) unlocked = true
                    ok
                },
                onVerifyPin = { pin ->
                    val ok = viewModel.verifyParentPin(pin)
                    if (ok) unlocked = true
                    ok
                }
            )
        } else {
            ParentSettingsContent(state, viewModel, onToggleLockTask)
        }
    }
}

@Composable
private fun ParentPinGate(
    hasPin: Boolean,
    onCreatePin: (String) -> Boolean,
    onVerifyPin: (String) -> Boolean
) {
    val challengeA = remember { 7 }
    val challengeB = remember { 5 }
    var mathPassed by remember { mutableStateOf(false) }
    var mathInput by remember { mutableStateOf("") }
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = SunshineSoft,
            modifier = Modifier.size(72.dp)
        ) {
            androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = SunshineAmber, modifier = Modifier.size(36.dp))
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            if (!mathPassed) "Parent Check" else if (hasPin) "Enter Parent PIN" else "Create 4-Digit Parent PIN",
            style = MaterialTheme.typography.headlineMedium,
            color = CocoaInk
        )
        Spacer(modifier = Modifier.height(10.dp))
        if (!mathPassed) {
            Text("Please solve: What is $challengeA + $challengeB ?", style = MaterialTheme.typography.bodyLarge, color = CocoaMuted)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = mathInput,
                onValueChange = { mathInput = it.filter(Char::isDigit).take(3); errorMsg = null },
                label = { Text("Answer") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.75f).testTag("parent_math_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            PlayfulButton(
                text = "Continue",
                onClick = {
                    if (mathInput.toIntOrNull() == challengeA + challengeB) {
                        mathPassed = true
                        errorMsg = null
                    } else {
                        errorMsg = "Try again!"
                    }
                },
                containerColor = SkyBluePrimary,
                testTag = "parent_math_submit"
            )
        } else {
            Text(
                if (hasPin) "Enter your 4-digit PIN to open parent controls." else "Choose a 4-digit PIN to protect settings and screen-time rules.",
                style = MaterialTheme.typography.bodyMedium,
                color = CocoaMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = pinInput,
                onValueChange = { pinInput = it.filter(Char::isDigit).take(4); errorMsg = null },
                label = { Text("4-Digit PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(0.75f).testTag("parent_pin_input")
            )
            Spacer(modifier = Modifier.height(12.dp))
            PlayfulButton(
                text = if (hasPin) "Unlock" else "Save & Open",
                onClick = {
                    if (!PinSecurity.isValidFormat(pinInput)) {
                        errorMsg = "Enter exactly 4 digits."
                    } else {
                        val ok = if (hasPin) onVerifyPin(pinInput) else onCreatePin(pinInput)
                        if (!ok) errorMsg = "Incorrect PIN. Please try again."
                    }
                },
                containerColor = MeadowGreen,
                testTag = "parent_pin_submit"
            )
        }
        if (errorMsg != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(errorMsg!!, color = CoralJoy, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ParentSettingsContent(
    state: MittuUiState,
    viewModel: MittuViewModel,
    onToggleLockTask: (Boolean) -> Unit
) {
    val s = state.settings
    var nickname by remember(s.childNickname) { mutableStateOf(s.childNickname) }
    var showResetDialog by remember { mutableStateOf(false) }

    val worldCounts = remember(state.progress) {
        state.progress.groupingBy { it.worldKey }.eachCount()
    }
    val todayLog = state.usageLogs.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Local Progress Report
        item {
            SectionCard("Local Progress Report (Privacy-First)") {
                Text("Today's Usage: ${state.todayUsageMinutes} min  •  Daily Limit: ${if (s.dailyLimitMinutes <= 0) "Off" else "${s.dailyLimitMinutes} min"}", style = MaterialTheme.typography.bodyLarge, color = CocoaInk)
                Text("Total Stars Earned: ${state.totalStarsEarned}  •  Activities Done: ${state.progress.size}", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                Text("Songs Played: ${todayLog?.songsPlayed ?: 0}  •  Stories Read: ${todayLog?.storiesCompleted ?: 0}  •  Drawings Saved: ${state.savedDrawings.size}", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                Spacer(modifier = Modifier.height(6.dp))
                listOf(
                    "ABC Garden" to (worldCounts["abc"] ?: 0),
                    "Number Land" to (worldCounts["math"] ?: 0),
                    "Animal Kingdom" to (worldCounts["animals"] ?: 0),
                    "Brain Games" to (worldCounts["games"] ?: 0),
                    "Class 1" to (worldCounts["class1"] ?: 0)
                ).forEach { (label, count) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(120.dp))
                        LinearProgressIndicator(
                            progress = { (count / 10f).coerceIn(0f, 1f) },
                            color = SkyBluePrimary,
                            trackColor = SkyBlueLight,
                            modifier = Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("$count", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Child Profile (Optional nickname only)
        item {
            SectionCard("Child Profile") {
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it.take(18) },
                    label = { Text("Nickname (Optional — stays on device)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PlayfulButton("Save Nickname", onClick = { viewModel.setChildNickname(nickname) }, containerColor = SkyBluePrimary)
            }
        }

        // Language Settings
        item {
            SectionCard("Language") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = s.language == lang,
                            onClick = { viewModel.setLanguage(lang) },
                            label = { Text(lang.nativeLabel, maxLines = 1) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        )
                    }
                }
            }
        }

        // Audio Controls
        item {
            SectionCard("Audio & Volume Controls") {
                ToggleRow("Background Music", s.musicEnabled) { viewModel.setMusicEnabled(it) }
                ToggleRow("Character Voices (TTS)", s.voiceEnabled) { viewModel.setVoiceEnabled(it) }
                ToggleRow("Sound Effects", s.sfxEnabled) { viewModel.setSfxEnabled(it) }
                ToggleRow("Quiet Mode", s.quietMode) { viewModel.setQuietMode(it) }

                Text("Music Volume: ${(s.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(value = s.musicVolume, onValueChange = { viewModel.setMusicVolume(it) })

                Text("Voice Volume: ${(s.voiceVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(value = s.voiceVolume, onValueChange = { viewModel.setVoiceVolume(it) })

                Text("SFX Volume: ${(s.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium)
                Slider(value = s.sfxVolume, onValueChange = { viewModel.setSfxVolume(it) })

                Text("Parent Max Volume Cap: ${(s.maxParentVolume * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Slider(value = s.maxParentVolume, valueRange = 0.2f..1f, onValueChange = { viewModel.setMaxParentVolume(it) })
            }
        }

        // Screen Time & Bedtime
        item {
            SectionCard("Healthy Screen Time & Bedtime") {
                Text("Daily Limit", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 30, 45, 60, 0).forEach { mins ->
                        FilterChip(
                            selected = s.dailyLimitMinutes == mins,
                            onClick = { viewModel.setDailyLimitMinutes(mins) },
                            label = { Text(if (mins == 0) "Off" else "${mins}m") },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
                ToggleRow("Bedtime Rest Screen (9 PM – 6 AM)", s.bedtimeEnabled) {
                    viewModel.setBedtime(it, 21, 6)
                }
            }
        }

        // Child-Safe Mode & Honest Android Limitations
        item {
            SectionCard("Child-Safe Mode & Important Android Note") {
                ToggleRow("Immersive Child Mode (App Pinning)", s.childModeEnabled) { enabled ->
                    viewModel.setChildModeEnabled(enabled)
                    onToggleLockTask(enabled)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = SkyBluePrimary)
                    Text(
                        "Android Security Note: A normal app cannot silently block YouTube or other installed apps. To keep your phone strictly on Mittu Kids World, use Android App Pinning (Settings → Security → App Pinning) or Google Family Link. For dedicated tablets, Android Lock Task Mode requires Device Owner provisioning (see PARENT_GUIDE.md).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CocoaMuted
                    )
                }
            }
        }

        // Audio License Attribution
        item {
            SectionCard("Audio Licenses & Privacy") {
                Text("• Original Songs & SFX: Procedural offline synthesis created exclusively for Mittu Kids World (Royalty-free, zero copyrighted audio).", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                Text("• Traditional Rhymes: Public-domain folk verses & melodies (Twinkle Twinkle Little Star, Chandamama Rave, Nila Nila Odi Vaa, Chanda Mama Door Ke).", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                Text("• Voice & Privacy: Zero ads, zero tracking, zero cloud uploads. Optional microphone use stays on-device and is never saved.", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
            }
        }

        // Reset Data
        item {
            PlayfulButton(
                text = "Reset All Child Progress",
                onClick = { showResetDialog = true },
                containerColor = CoralJoy,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Progress?") },
            text = { Text("This deletes all earned stars, garden flowers, saved drawings, and daily logs on this device.") },
            confirmButton = {
                TextButton(onClick = { viewModel.resetAllProgress(); showResetDialog = false }) {
                    Text("Reset", color = CoralJoy, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.5.dp, Color(0xFFEBDCC2))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = CocoaInk)
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = CocoaInk, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
