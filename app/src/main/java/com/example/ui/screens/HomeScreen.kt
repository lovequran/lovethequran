package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LastPlaybackSnapshot
import com.example.data.local.RecentlyPlayedEntity
import com.example.data.model.AudioCollection
import com.example.data.model.QuranCatalog
import com.example.data.model.ReadingPosition
import com.example.data.model.Reciter
import com.example.ui.components.GlassCard
import com.example.ui.components.ReciterAvatar
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.EmeraldPeace
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

@Composable
fun HomeScreen(
    currentReciter: Reciter,
    isCurrentReciterFav: Boolean,
    lastPlayback: LastPlaybackSnapshot,
    readingPosition: ReadingPosition,
    recentlyPlayed: List<RecentlyPlayedEntity>,
    popularReciters: List<Reciter>,
    favouriteReciterIds: Set<String>,
    onContinueListening: () -> Unit,
    onPlayReciterDefaultSurah: (Reciter) -> Unit,
    onToggleFavouriteReciter: (String) -> Unit,
    onSelectReciter: (Reciter) -> Unit,
    onOpenReciterDetails: (Reciter) -> Unit,
    onSeeAllReciters: () -> Unit,
    onPlaySurahWithReciter: (Int, String) -> Unit,
    onPlayCollection: (AudioCollection) -> Unit,
    onResumeReading: (Int) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val lastSurah = QuranCatalog.surahByNumber(lastPlayback.surahNumber)
    val lastReciterName = popularReciters.firstOrNull { it.id == lastPlayback.reciterId }?.name
        ?: currentReciter.name
    val readSurah = QuranCatalog.surahByNumber(readingPosition.surahNumber)

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        ) {
            // 1. Continue Listening Hero Card
            item {
                val progress = if (lastPlayback.durationMs > 0L) {
                    (lastPlayback.positionMs.toFloat() / lastPlayback.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f

                GlassCard(
                    glowBorder = true,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = RoyalPurple.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Headphones,
                                        contentDescription = null,
                                        tint = SoftLavender,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "CONTINUE LISTENING",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftLavender
                                    )
                                }
                            }
                            Text(
                                text = lastSurah.arabicName,
                                fontFamily = AmiriArabicFamily,
                                fontSize = 20.sp,
                                color = SacredGold
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "${lastSurah.number}. ${lastSurah.englishName}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = SoftWhite
                        )
                        Text(
                            text = "${lastSurah.englishTranslation} · $lastReciterName",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (lastPlayback.durationMs > 0L) {
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = LuminousViolet,
                                trackColor = Color.White.copy(alpha = 0.14f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = formatDurationMs(lastPlayback.positionMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGrey
                                )
                                Text(
                                    text = formatDurationMs(lastPlayback.durationMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedGrey
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = onContinueListening,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LuminousViolet,
                                    contentColor = SoftWhite
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_continue_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (lastPlayback.positionMs > 0L) "Continue" else "Start Listening",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            OutlinedButton(
                                onClick = { onResumeReading(readingPosition.surahNumber) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_resume_reading_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = SacredGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Read ${readSurah.englishName}",
                                    color = SoftWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // 2. Your Reciter Spotlight
            item {
                SectionHeader(
                    title = "Your Reciter",
                    actionLabel = "Change",
                    onAction = onSeeAllReciters
                )
                Spacer(modifier = Modifier.height(10.dp))
                GlassCard(
                    onClick = { onOpenReciterDetails(currentReciter) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_your_reciter_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        ReciterAvatar(
                            name = currentReciter.name,
                            photoUrl = currentReciter.photoUrl,
                            size = 76.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentReciter.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = SoftWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentReciter.country.isNotBlank()) {
                                Text(
                                    text = "${currentReciter.country} · ${currentReciter.recitationStyle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftLavender,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    text = currentReciter.recitationStyle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftLavender,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = RoyalPurple,
                                    onClick = { onPlayReciterDefaultSurah(currentReciter) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("your_reciter_play_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play Reciter",
                                            tint = SoftWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Play",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SoftWhite
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onToggleFavouriteReciter(currentReciter.id) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("your_reciter_fav_button")
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentReciterFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favourite Reciter",
                                        tint = if (isCurrentReciterFav) Color(0xFFFF6B8B) else SoftWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Recently Played
            if (recentlyPlayed.isNotEmpty()) {
                item {
                    SectionHeader(title = "Recently Played")
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentlyPlayed.take(10), key = { it.key }) { item ->
                            val surah = QuranCatalog.surahByNumber(item.surahNumber)
                            GlassCard(
                                onClick = { onPlaySurahWithReciter(item.surahNumber, item.reciterId) },
                                modifier = Modifier
                                    .width(176.dp)
                                    .testTag("recent_card_${item.surahNumber}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = RoyalPurple.copy(alpha = 0.65f)
                                        ) {
                                            Text(
                                                text = "${surah.number}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SoftWhite,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = surah.arabicName,
                                            fontFamily = AmiriArabicFamily,
                                            fontSize = 16.sp,
                                            color = SacredGold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = surah.englishName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = item.reciterName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedGrey,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Popular Reciters
            item {
                SectionHeader(
                    title = "Popular Reciters",
                    actionLabel = "All Reciters",
                    onAction = onSeeAllReciters
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(popularReciters, key = { it.id }) { reciter ->
                        val isFav = reciter.id in favouriteReciterIds
                        GlassCard(
                            onClick = { onOpenReciterDetails(reciter) },
                            modifier = Modifier
                                .width(154.dp)
                                .testTag("popular_reciter_${reciter.id}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    ReciterAvatar(
                                        name = reciter.name,
                                        photoUrl = reciter.photoUrl,
                                        size = 76.dp,
                                        modifier = Modifier.align(Alignment.Center)
                                    )
                                    IconButton(
                                        onClick = { onToggleFavouriteReciter(reciter.id) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Toggle favourite",
                                            tint = if (isFav) Color(0xFFFF6B8B) else MutedGrey,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = reciter.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SoftWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (reciter.country.isNotBlank()) {
                                    Text(
                                        text = reciter.country,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedGrey,
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = RoyalPurple.copy(alpha = 0.75f),
                                    onClick = {
                                        onSelectReciter(reciter)
                                        onPlayReciterDefaultSurah(reciter)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play",
                                            tint = SoftWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Listen",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = SoftWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Try Audio Stories & Curated Collections
            item {
                SectionHeader(title = "Try Audio Stories & Collections")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(QuranCatalog.audioCollections, key = { it.id }) { collection ->
                        AudioCollectionCard(
                            collection = collection,
                            onClick = { onPlayCollection(collection) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = SoftWhite
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftLavender
                )
            }
        }
    }
}

@Composable
private fun AudioCollectionCard(
    collection: AudioCollection,
    onClick: () -> Unit
) {
    val accentColor = when (collection.id) {
        "col_prophets" -> SacredGold
        "col_sleep" -> SoftLavender
        "col_duas_ruqiyah" -> EmeraldPeace
        else -> LuminousViolet
    }

    GlassCard(
        onClick = onClick,
        modifier = Modifier
            .width(230.dp)
            .testTag("collection_card_${collection.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.22f),
                            DeepMidnightNavy.copy(alpha = 0.65f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = collection.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = if (collection.id == "col_prophets") Icons.Rounded.AutoStories else Icons.Rounded.Spa,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = collection.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = collection.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = SoftWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${collection.surahNumbers.size} Surahs · Play All",
                        style = MaterialTheme.typography.labelMedium,
                        color = SoftLavender
                    )
                }
            }
        }
    }
}
