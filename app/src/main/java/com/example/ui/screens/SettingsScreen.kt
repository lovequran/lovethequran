package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.AudioQuality
import com.example.data.model.BackgroundTheme
import com.example.data.model.Reciter
import com.example.data.model.TranslationOption
import com.example.ui.components.GlassCard
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.EmeraldPeace
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PurpleGlowBorder
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    reciters: List<Reciter>,
    onBack: () -> Unit,
    onSelectBackground: (BackgroundTheme) -> Unit,
    onToggleAnimations: (Boolean) -> Unit,
    onToggleReaderLightMode: (Boolean) -> Unit,
    onChangeArabicFontSize: (Float) -> Unit,
    onSelectTranslation: (TranslationOption) -> Unit,
    onSelectDefaultReciter: (Reciter) -> Unit,
    onSelectPlaybackSpeed: (Float) -> Unit,
    onSelectAudioQuality: (AudioQuality) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onResetLocalData: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    var showResetConfirm by remember { mutableStateOf(false) }

    val speedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
    val languages = listOf("English", "Arabic", "French", "Urdu", "Malay")

    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = SoftWhite)
                    }
                    Column {
                        Text("Settings", style = MaterialTheme.typography.headlineLarge, color = SoftWhite)
                        Text("LOVE QURAN · 100% Free & Local", style = MaterialTheme.typography.bodySmall, color = SoftLavender)
                    }
                }
            }

            // Scenic Background Theme Picker
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Scenic Background Theme", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(BackgroundTheme.entries, key = { it.key }) { theme ->
                                val selected = settings.backgroundTheme == theme
                                val swatchColors = when (theme) {
                                    BackgroundTheme.MOUNTAIN_MIST -> listOf(RoyalPurple, DeepMidnightNavy)
                                    BackgroundTheme.MADINAH_ATMOSPHERE -> listOf(SacredGold, RoyalPurple)
                                    BackgroundTheme.NIGHT_SKY -> listOf(Color(0xFF1A1446), Color(0xFF050505))
                                    BackgroundTheme.RAINY_MOUNTAINS -> listOf(Color(0xFF283E51), Color(0xFF0A1224))
                                    BackgroundTheme.PEACEFUL_NATURE -> listOf(EmeraldPeace, Color(0xFF082028))
                                    BackgroundTheme.DARK_MINIMAL -> listOf(Color(0xFF080D2D), Color(0xFF050505))
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = GlassSurface,
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) LuminousViolet else GlassBorder
                                    ),
                                    onClick = { onSelectBackground(theme) },
                                    modifier = Modifier
                                        .width(142.dp)
                                        .testTag("bg_theme_${theme.key}")
                                ) {
                                    Column {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                                .background(Brush.linearGradient(swatchColors))
                                        )
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(theme.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                            Text(theme.subtitle, style = MaterialTheme.typography.labelSmall, color = MutedGrey, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Scenic Motion & Particles", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                Text("Turn off for reduced motion or battery saving", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                            }
                            Switch(
                                checked = settings.animationsEnabled,
                                onCheckedChange = onToggleAnimations,
                                colors = SwitchDefaults.colors(checkedTrackColor = LuminousViolet),
                                modifier = Modifier.testTag("settings_animations_switch")
                            )
                        }
                    }
                }
            }

            // Reader Preferences
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Quran Reader Preferences", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Light Paper Reading Mode", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                Text("Warm daylight paper background inside Quran Reader", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                            }
                            Switch(
                                checked = settings.readerLightMode,
                                onCheckedChange = onToggleReaderLightMode,
                                colors = SwitchDefaults.colors(checkedTrackColor = LuminousViolet)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Arabic Font Size: ${settings.arabicFontSizeSp.toInt()}sp",
                            style = MaterialTheme.typography.titleSmall,
                            color = SoftWhite
                        )
                        Slider(
                            value = settings.arabicFontSizeSp,
                            onValueChange = onChangeArabicFontSize,
                            valueRange = 18f..42f,
                            colors = SliderDefaults.colors(thumbColor = LuminousViolet, activeTrackColor = LuminousViolet)
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Quran Translation", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TranslationOption.entries.forEach { option ->
                                FilterChip(
                                    selected = settings.translationOption == option,
                                    onClick = { onSelectTranslation(option) },
                                    label = { Text(option.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalPurple,
                                        selectedLabelColor = SoftWhite
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Audio & Reciter Preferences
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Audio & Playback", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Default Reciter", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(reciters.take(18), key = { it.id }) { reciter ->
                                FilterChip(
                                    selected = settings.defaultReciterId == reciter.id,
                                    onClick = { onSelectDefaultReciter(reciter) },
                                    label = { Text(reciter.name) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalPurple,
                                        selectedLabelColor = SoftWhite
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Default Playback Speed", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            speedOptions.forEach { spd ->
                                FilterChip(
                                    selected = settings.defaultPlaybackSpeed == spd,
                                    onClick = { onSelectPlaybackSpeed(spd) },
                                    label = { Text("${spd}x") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalPurple,
                                        selectedLabelColor = SoftWhite
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Verse Audio Quality", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AudioQuality.entries.forEach { quality ->
                                FilterChip(
                                    selected = settings.audioQuality == quality,
                                    onClick = { onSelectAudioQuality(quality) },
                                    label = { Text(quality.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalPurple,
                                        selectedLabelColor = SoftWhite
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Interface Language", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            languages.forEach { lang ->
                                FilterChip(
                                    selected = settings.appLanguage == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = { Text(lang) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = RoyalPurple,
                                        selectedLabelColor = SoftWhite
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Reset Local Data
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Local Device Data", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                        Text(
                            text = "LOVE QURAN stores all playlists, favourites, bookmarks, and insights privately on your device with zero accounts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGrey
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(1.dp, ErrorRose),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = ErrorRose)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reset Local Data", color = ErrorRose)
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Local Data?") },
            text = { Text("This clears favourites, custom playlists, listening insights, and saved preferences on this device.") },
            confirmButton = {
                Button(
                    onClick = {
                        onResetLocalData()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRose)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
