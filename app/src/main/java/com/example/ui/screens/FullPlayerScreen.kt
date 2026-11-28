package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BackgroundTheme
import com.example.data.model.PlayerUiState
import com.example.data.model.RepeatModeState
import com.example.ui.components.GlassCard
import com.example.ui.components.ReciterAvatar
import com.example.ui.components.ScenicBackground
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.DeepMidnightNavy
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayerScreen(
    playerState: PlayerUiState,
    backgroundTheme: BackgroundTheme,
    animationsEnabled: Boolean,
    isFavouriteSurah: Boolean,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleFavouriteSurah: (Int) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onJumpToQueueIndex: (Int) -> Unit,
    onRemoveFromQueue: (Int) -> Unit,
    onClearError: () -> Unit
) {
    BackHandler { onDismiss() }

    val track = playerState.currentTrack
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showQueueSheet by remember { mutableStateOf(false) }
    val speedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    Box(modifier = Modifier.fillMaxSize()) {
        ScenicBackground(
            theme = backgroundTheme,
            animationsEnabled = animationsEnabled,
            overlayStrength = 0.48f
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Top bar with LOVE QURAN branding & minimize
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_dismiss")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize Player",
                        tint = SoftWhite,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "LOVE QURAN",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftLavender,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = backgroundTheme.title,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedGrey
                    )
                }
                IconButton(
                    onClick = { showQueueSheet = true },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("full_player_queue")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Playback Queue",
                        tint = SoftWhite
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.7f))

            if (track != null) {
                ReciterAvatar(
                    name = track.reciterName,
                    photoUrl = track.reciterPhotoUrl,
                    size = 176.dp
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = track.surahNameArabic,
                    fontFamily = AmiriArabicFamily,
                    fontSize = 30.sp,
                    color = SacredGold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (track.isSingleAyah && track.ayahNumberInSurah != null) {
                        "${track.surahNumber}. ${track.surahNameEnglish} · Ayah ${track.ayahNumberInSurah}"
                    } else {
                        "${track.surahNumber}. ${track.surahNameEnglish}"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = SoftWhite,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = track.reciterName,
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftLavender,
                    textAlign = TextAlign.Center
                )
            }

            if (playerState.errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ErrorRose.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.5f)),
                    onClick = onClearError
                ) {
                    Text(
                        text = playerState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.7f))

            // Seek Bar & Time
            val duration = playerState.durationMs.coerceAtLeast(1L)
            val position = playerState.positionMs.coerceIn(0L, duration)
            val remaining = (playerState.durationMs - position).coerceAtLeast(0L)

            GlassCard(cornerRadius = 26.dp, glowBorder = true, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                    Slider(
                        value = if (playerState.durationMs > 0L) position.toFloat() / duration.toFloat() else 0f,
                        onValueChange = { frac ->
                            if (playerState.durationMs > 0L) {
                                onSeekTo((frac * duration).toLong())
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = SoftWhite,
                            activeTrackColor = LuminousViolet,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(formatDurationMs(position), style = MaterialTheme.typography.labelMedium, color = SoftWhite)
                        Text("-${formatDurationMs(remaining)}", style = MaterialTheme.typography.labelMedium, color = MutedGrey)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Primary Playback Controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        IconButton(
                            onClick = onToggleShuffle,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (playerState.shuffleEnabled) LuminousViolet else MutedGrey
                            )
                        }
                        IconButton(
                            onClick = onPrevious,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous Surah",
                                tint = SoftWhite,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = LuminousViolet,
                            border = BorderStroke(1.5.dp, PurpleGlowBorder),
                            onClick = onTogglePlayPause,
                            modifier = Modifier
                                .size(70.dp)
                                .testTag("full_player_play_pause")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (playerState.isBuffering) {
                                    CircularProgressIndicator(color = SoftWhite, strokeWidth = 3.dp, modifier = Modifier.size(30.dp))
                                } else {
                                    Icon(
                                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                                        tint = SoftWhite,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onNext,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next Surah",
                                tint = SoftWhite,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        IconButton(
                            onClick = onCycleRepeat,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            val repeatIcon = if (playerState.repeatMode == RepeatModeState.REPEAT_ONE) {
                                Icons.Rounded.RepeatOne
                            } else Icons.Rounded.Repeat
                            Icon(
                                imageVector = repeatIcon,
                                contentDescription = "Repeat Mode",
                                tint = if (playerState.repeatMode != RepeatModeState.OFF) LuminousViolet else MutedGrey
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Speed & Favourite Footer
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RoyalPurple.copy(alpha = 0.55f),
                                border = BorderStroke(1.dp, GlassBorder),
                                onClick = { showSpeedMenu = true }
                            ) {
                                Text(
                                    text = "${playerState.playbackSpeed}x Speed",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SoftWhite,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showSpeedMenu,
                                onDismissRequest = { showSpeedMenu = false }
                            ) {
                                speedOptions.forEach { spd ->
                                    DropdownMenuItem(
                                        text = { Text("${spd}x") },
                                        onClick = {
                                            showSpeedMenu = false
                                            onSelectSpeed(spd)
                                        }
                                    )
                                }
                            }
                        }

                        if (track != null) {
                            IconButton(
                                onClick = { onToggleFavouriteSurah(track.surahNumber) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (isFavouriteSurah) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Favourite Surah",
                                    tint = if (isFavouriteSurah) Color(0xFFFF6B8B) else SoftWhite
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showQueueSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueSheet = false },
            sheetState = sheetState,
            containerColor = DeepMidnightNavy,
            contentColor = SoftWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Up Next (${playerState.queue.size})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SoftWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(340.dp)
                ) {
                    itemsIndexed(playerState.queue) { idx, item ->
                        val isCurrent = idx == playerState.currentIndex
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isCurrent) RoyalPurple.copy(alpha = 0.65f) else GlassSurface,
                            onClick = { onJumpToQueueIndex(idx) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.surahNumber}. ${item.surahNameEnglish}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCurrent) SacredGold else SoftWhite
                                    )
                                    Text(item.reciterName, style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                                }
                                if (playerState.queue.size > 1) {
                                    IconButton(onClick = { onRemoveFromQueue(idx) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove from queue", tint = MutedGrey)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
