package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.R
import com.example.data.model.PlayerUiState
import com.example.ui.theme.CormorantGaramondFamily
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PurpleGlowBorder
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

@Composable
fun LoveQuranWordmark(
    showTagline: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        LoveQuranEmblem(size = 34.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "LOVE QURAN",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = 1.6.sp,
                color = SoftWhite
            )
            if (showTagline) {
                Text(
                    text = "Connect with the Words of Allah.",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftLavender
                )
            }
        }
    }
}

@Composable
fun LoveQuranEmblem(size: Dp = 36.dp, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(RoyalPurple, DeepMidnightNavy)
                )
            )
            .border(1.dp, PurpleGlowBorder, RoundedCornerShape(10.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            // Open Quran silhouette
            val leftPage = Path().apply {
                moveTo(w * 0.5f, h * 0.78f)
                quadraticTo(w * 0.25f, h * 0.68f, w * 0.08f, h * 0.76f)
                lineTo(w * 0.08f, h * 0.28f)
                quadraticTo(w * 0.28f, h * 0.20f, w * 0.5f, h * 0.34f)
            }
            val rightPage = Path().apply {
                moveTo(w * 0.5f, h * 0.78f)
                quadraticTo(w * 0.75f, h * 0.68f, w * 0.92f, h * 0.76f)
                lineTo(w * 0.92f, h * 0.28f)
                quadraticTo(w * 0.72f, h * 0.20f, w * 0.5f, h * 0.34f)
            }
            drawPath(leftPage, color = SoftWhite, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
            drawPath(rightPage, color = SoftWhite, style = Stroke(width = 2.6f, cap = StrokeCap.Round))
            drawLine(
                color = SacredGold,
                start = Offset(w * 0.5f, h * 0.34f),
                end = Offset(w * 0.5f, h * 0.80f),
                strokeWidth = 2.2f
            )
            // Crescent accent above
            drawCircle(
                color = SacredGold,
                radius = w * 0.07f,
                center = Offset(w * 0.5f, h * 0.14f)
            )
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glowBorder: Boolean = false,
    cornerRadius: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (glowBorder) PurpleGlowBorder else GlassBorder
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        GlassSurface,
                        Color(0xA6080D2D)
                    )
                )
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(content = content)
    }
}

@Composable
fun ReciterAvatar(
    name: String,
    photoUrl: String?,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val initials = remember(name) {
        name.split(" ")
            .filter { it.isNotBlank() && !it.equals("Al", true) && !it.startsWith("Al-", true) }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { name.take(2).uppercase() }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(RoyalPurple, DeepMidnightNavy)
                )
            )
            .border(1.2.dp, PurpleGlowBorder, CircleShape)
    ) {
        if (!photoUrl.isNullOrBlank()) {
            var failed by remember(photoUrl) { mutableStateOf(false) }
            if (!failed) {
                SubcomposeAsyncImage(
                    model = photoUrl,
                    contentDescription = "$name portrait",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                ) {
                    when (painter.state) {
                        is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
                        is AsyncImagePainter.State.Error -> {
                            failed = true
                            ReciterMonogramPlaceholder(initials = initials, size = size)
                        }
                        else -> ReciterMonogramPlaceholder(initials = initials, size = size)
                    }
                }
            } else {
                ReciterMonogramPlaceholder(initials = initials, size = size)
            }
        } else {
            ReciterMonogramPlaceholder(initials = initials, size = size)
        }
    }
}

@Composable
private fun ReciterMonogramPlaceholder(initials: String, size: Dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(RoyalPurple.copy(alpha = 0.85f), DeepMidnightNavy)
                )
            )
    ) {
        Text(
            text = initials,
            fontFamily = CormorantGaramondFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.34f).sp,
            color = SacredGold
        )
    }
}

@Composable
fun MiniPlayerBar(
    playerState: PlayerUiState,
    onOpenFullPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = playerState.currentTrack ?: return
    val progress = if (playerState.durationMs > 0L) {
        (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    GlassCard(
        glowBorder = true,
        cornerRadius = 20.dp,
        onClick = onOpenFullPlayer,
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_player_bar")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                ReciterAvatar(
                    name = track.reciterName,
                    photoUrl = track.reciterPhotoUrl,
                    size = 44.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (track.isSingleAyah && track.ayahNumberInSurah != null) {
                            "${track.surahNameEnglish} · Ayah ${track.ayahNumberInSurah}"
                        } else {
                            "${track.surahNumber}. ${track.surahNameEnglish}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = SoftWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.reciterName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (playerState.isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = SoftLavender,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mini_player_play_pause")
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pause" else "Play",
                        tint = SoftWhite
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mini_player_next")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next Surah",
                        tint = SoftWhite
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = LuminousViolet,
                trackColor = Color.White.copy(alpha = 0.12f)
            )
        }
    }
}

@Composable
fun BrandSplashScreen(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepMidnightNavy, Color(0xFF0A0620), Color(0xFF050505))
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(32.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_app_icon_fg),
                contentDescription = "LOVE QURAN Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, PurpleGlowBorder, RoundedCornerShape(24.dp))
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "LOVE QURAN",
                fontFamily = CormorantGaramondFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                letterSpacing = 3.sp,
                color = SoftWhite
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Connect with the Words of Allah.",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftLavender
            )
        }
    }
}

fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}
