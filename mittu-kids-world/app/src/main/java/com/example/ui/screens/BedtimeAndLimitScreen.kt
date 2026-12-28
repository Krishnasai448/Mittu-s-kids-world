package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.content.AppStrings
import com.example.core.model.AppLanguage
import com.example.ui.components.MascotAvatar
import com.example.ui.components.PlayfulButton
import com.example.ui.theme.NightSkyBottom
import com.example.ui.theme.NightSkyTop
import com.example.ui.theme.SunshineYellow

@Composable
fun RestAndLimitScreen(
    isBedtime: Boolean,
    language: AppLanguage,
    onParentUnlock: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    if (isBedtime) listOf(NightSkyTop, NightSkyBottom)
                    else listOf(Color(0xFF2B6CB0), Color(0xFF1F9D8A))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (isBedtime) Icons.Rounded.Bedtime else Icons.Rounded.WbSunny,
            contentDescription = null,
            tint = SunshineYellow,
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        MascotAvatar(
            resId = R.drawable.img_mittu_mascot,
            contentDescription = "Mittu resting",
            size = 128.dp,
            borderColor = SunshineYellow
        )
        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = if (isBedtime) AppStrings.bedtimeTitle.get(language) else AppStrings.limitTitle.get(language),
            style = MaterialTheme.typography.displayMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (isBedtime) AppStrings.bedtimeBody.get(language) else AppStrings.limitBody.get(language),
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White.copy(alpha = 0.9f),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        PlayfulButton(
            text = AppStrings.parentOverride.get(language),
            onClick = onParentUnlock,
            containerColor = SunshineYellow,
            contentColor = Color(0xFF2B241D)
        )
    }
}
