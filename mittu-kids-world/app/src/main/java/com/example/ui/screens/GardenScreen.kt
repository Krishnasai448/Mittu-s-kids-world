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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.content.AppStrings
import com.example.core.model.FlowerType
import com.example.data.local.MittuRepository
import com.example.ui.components.RainbowStrip
import com.example.ui.components.StarBadgePill
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CocoaMuted
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.MeadowDeep
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowSoft
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunshineAmber
import com.example.ui.theme.SunshineSoft
import com.example.ui.theme.SunshineYellow
import com.example.ui.viewmodel.MittuUiState
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GardenScreen(
    state: MittuUiState,
    onPlantFlower: (FlowerType) -> Unit,
    onWaterFlower: (Long) -> Unit
) {
    val lang = state.settings.language
    val unlockedSet = state.badges.filter { it.unlocked }.map { it.badgeId }.toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(AppStrings.navGarden.get(lang) + " & Rewards", style = MaterialTheme.typography.headlineLarge, color = CocoaInk)
                    Text("Use stars to plant seeds, water & grow!", style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                }
                StarBadgePill(state.availableStars)
            }
        }

        // Plant seed selector
        item {
            Text("Plant a Seed", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(FlowerType.entries) { f ->
                    val canAfford = state.availableStars >= f.costStars
                    Surface(
                        modifier = Modifier
                            .width(114.dp)
                            .clickable(enabled = canAfford) { onPlantFlower(f) }
                            .testTag("plant_${f.id}"),
                        shape = RoundedCornerShape(22.dp),
                        color = if (canAfford) Color.White else Color(0xFFF3EFE6),
                        border = BorderStroke(2.dp, if (canAfford) Color(f.petalColorHex) else Color.LightGray)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlowerGraphic(stage = 3, petalColor = Color(f.petalColorHex), centerColor = Color(f.centerColorHex), modifier = Modifier.size(48.dp))
                            Text(f.label.get(lang), style = MaterialTheme.typography.labelLarge, color = CocoaInk, maxLines = 1)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = SunshineAmber, modifier = Modifier.size(16.dp))
                                Text("${f.costStars}", fontWeight = FontWeight.Bold, color = CocoaInk)
                            }
                        }
                    }
                }
            }
        }

        // Personal Garden Bed
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MeadowSoft,
                border = BorderStroke(2.dp, MeadowGreen.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("My Magical Garden (${state.gardenFlowers.size} plants)", style = MaterialTheme.typography.titleLarge, color = MeadowDeep)
                    if (state.gardenFlowers.isEmpty()) {
                        Text(
                            "Complete learning activities to earn stars, then plant your first seed above!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CocoaMuted
                        )
                    } else {
                        state.gardenFlowers.chunked(3).forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                row.forEach { flower ->
                                    val ft = FlowerType.fromId(flower.flowerTypeId)
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(132.dp)
                                            .clickable(enabled = !flower.bloomed) { onWaterFlower(flower.id) },
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.White,
                                        border = BorderStroke(2.dp, if (flower.bloomed) SunshineYellow else SkyBluePrimary.copy(alpha = 0.5f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            FlowerGraphic(
                                                stage = flower.stage,
                                                petalColor = Color(ft.petalColorHex),
                                                centerColor = Color(ft.centerColorHex),
                                                modifier = Modifier.size(64.dp)
                                            )
                                            if (flower.bloomed) {
                                                Text("Bloomed!", style = MaterialTheme.typography.labelMedium, color = MeadowGreen)
                                            } else {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Rounded.WaterDrop, contentDescription = "Water", tint = SkyBluePrimary, modifier = Modifier.size(16.dp))
                                                    Text("Water ${flower.stage}/3", style = MaterialTheme.typography.labelMedium, color = SkyBluePrimary)
                                                }
                                            }
                                        }
                                    }
                                }
                                repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }

        // Achievement Badges
        item {
            Text("Stickers & Badges", style = MaterialTheme.typography.titleLarge, color = CocoaInk)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MittuRepository.BADGE_DEFINITIONS.forEach { def ->
                    val unlocked = def.id in unlockedSet
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (unlocked) SunshineSoft else Color.White,
                        border = BorderStroke(1.5.dp, if (unlocked) SunshineAmber else Color(0xFFEBDCC2))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (unlocked) SunshineYellow else Color(0xFFE8E2D6),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (unlocked) CocoaInk else Color.Gray
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(def.title.get(lang), style = MaterialTheme.typography.titleMedium, color = CocoaInk)
                                Text(def.description.get(lang), style = MaterialTheme.typography.bodyMedium, color = CocoaMuted)
                            }
                            if (unlocked) {
                                Text("Earned!", color = MeadowGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Superstar Certificate Preview
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = Color.White,
                border = BorderStroke(3.dp, SunshineYellow),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RainbowStrip()
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SunshineAmber, modifier = Modifier.size(44.dp))
                    Text("Certificate of Joyful Learning", style = MaterialTheme.typography.titleLarge, color = CocoaInk, textAlign = TextAlign.Center)
                    val childName = state.settings.childNickname.ifBlank { "Little Superstar" }
                    Text(
                        "Awarded to $childName for earning ${state.totalStarsEarned} stars and completing ${state.progress.size} learning activities in Mittu Kids World!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = CocoaMuted,
                        textAlign = TextAlign.Center
                    )
                    RainbowStrip()
                }
            }
        }
    }
}

@Composable
private fun FlowerGraphic(
    stage: Int,
    petalColor: Color,
    centerColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val bottom = size.height * 0.92f
        // Soil mound
        drawOval(Color(0xFF8D6E63), topLeft = Offset(cx - size.width * 0.30f, bottom - 16f), size = androidx.compose.ui.geometry.Size(size.width * 0.60f, 18f))
        if (stage <= 0) {
            drawCircle(Color(0xFF5D4037), radius = 10f, center = Offset(cx, bottom - 18f))
        } else {
            val stemTop = when (stage) {
                1 -> size.height * 0.62f
                2 -> size.height * 0.44f
                else -> size.height * 0.36f
            }
            drawLine(MeadowGreen, Offset(cx, bottom - 10f), Offset(cx, stemTop), strokeWidth = 8f, cap = StrokeCap.Round)
            drawCircle(MeadowGreen, radius = 9f, center = Offset(cx - 12f, (bottom + stemTop) / 2f))
            if (stage >= 2) {
                drawCircle(MeadowGreen, radius = 9f, center = Offset(cx + 12f, (bottom + stemTop) / 2f - 4f))
            }
            if (stage >= 3) {
                val r = minOf(size.width, size.height) * 0.16f
                for (i in 0 until 6) {
                    val angle = i * Math.PI / 3.0
                    val px = (cx + r * 1.1f * cos(angle)).toFloat()
                    val py = (stemTop + r * 1.1f * sin(angle)).toFloat()
                    drawCircle(petalColor, radius = r * 0.72f, center = Offset(px, py))
                }
                drawCircle(centerColor, radius = r * 0.62f, center = Offset(cx, stemTop))
            } else if (stage == 2) {
                drawCircle(petalColor.copy(alpha = 0.85f), radius = 10f, center = Offset(cx, stemTop))
            }
        }
    }
}
