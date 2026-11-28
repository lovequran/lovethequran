package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.ListeningStatEntity
import com.example.data.local.PlayCountEntity
import com.example.data.local.RecentlyPlayedEntity
import com.example.data.model.QuranCatalog
import com.example.data.model.ReadingPosition
import com.example.data.model.Reciter
import com.example.ui.components.GlassCard
import com.example.ui.components.ReciterAvatar
import com.example.ui.theme.EmeraldPeace
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

@Composable
fun InsightsScreen(
    listeningStats: List<ListeningStatEntity>,
    playCounts: List<PlayCountEntity>,
    recentlyPlayed: List<RecentlyPlayedEntity>,
    favouriteReciters: List<Reciter>,
    favouriteSurahNumbers: Set<Int>,
    readingPosition: ReadingPosition,
    onPlaySurah: (Int) -> Unit,
    onOpenReciter: (Reciter) -> Unit,
    onOpenReader: (Int) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val totalSeconds = listeningStats.sumOf { it.totalSeconds }
    val mostPlayedReciter = playCounts.firstOrNull { it.type == "RECITER" }
    val mostPlayedSurah = playCounts.firstOrNull { it.type == "SURAH" }
    val readingSurah = QuranCatalog.surahByNumber(readingPosition.surahNumber)
    val juzProgress = (readingPosition.juzNumber / 30f).coerceIn(0f, 1f)

    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 10.dp,
                bottom = bottomContentPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
        ) {
            item {
                Text(
                    text = "Listening Insights",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SoftWhite
                )
                Text(
                    text = "Your personal spiritual journey · Saved privately on device",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftLavender
                )
            }

            // Summary KPIs
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InsightMetricCard(
                        icon = Icons.Rounded.Schedule,
                        title = "Total Listening",
                        value = formatListeningTime(totalSeconds),
                        accent = LuminousViolet,
                        modifier = Modifier.weight(1f)
                    )
                    InsightMetricCard(
                        icon = Icons.Rounded.Mic,
                        title = "Top Reciter",
                        value = mostPlayedReciter?.label ?: "None yet",
                        accent = SacredGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    InsightMetricCard(
                        icon = Icons.Rounded.AutoGraph,
                        title = "Most Played Surah",
                        value = mostPlayedSurah?.let { "${it.refId}. ${it.label}" } ?: "None yet",
                        accent = EmeraldPeace,
                        modifier = Modifier.weight(1f)
                    )
                    InsightMetricCard(
                        icon = Icons.Rounded.Favorite,
                        title = "Saved Favourites",
                        value = "${favouriteSurahNumbers.size} Surahs · ${favouriteReciters.size} Reciters",
                        accent = Color(0xFFFF6B8B),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Reading Progress Card
            item {
                GlassCard(
                    onClick = { onOpenReader(readingPosition.surahNumber) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = SacredGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Reading Progress", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                            }
                            Text(
                                text = "Juz ${readingPosition.juzNumber} / 30",
                                style = MaterialTheme.typography.labelLarge,
                                color = SacredGold
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { juzProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = SacredGold,
                            trackColor = Color.White.copy(alpha = 0.14f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Currently at ${readingSurah.englishName}, Ayah ${readingPosition.ayahNumber} (Page ${readingPosition.pageNumber})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGrey
                        )
                    }
                }
            }

            // Activity Bar Chart
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Recent Listening Activity",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftWhite
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val chartStats = listeningStats.take(7).reversed()
                        if (chartStats.isEmpty()) {
                            Text(
                                text = "Play any Surah to begin charting your daily listening rhythm.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGrey
                            )
                        } else {
                            val maxSecs = (chartStats.maxOfOrNull { it.totalSeconds } ?: 1L).coerceAtLeast(60L)
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                            ) {
                                val count = chartStats.size
                                val slotW = size.width / count
                                val barW = (slotW * 0.45f).coerceAtMost(42f)
                                chartStats.forEachIndexed { i, stat ->
                                    val ratio = (stat.totalSeconds.toFloat() / maxSecs.toFloat()).coerceIn(0.08f, 1f)
                                    val barH = size.height * ratio
                                    val x = i * slotW + (slotW - barW) / 2f
                                    drawRoundRect(
                                        color = LuminousViolet,
                                        topLeft = Offset(x, size.height - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceAround,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                chartStats.forEach { stat ->
                                    Text(
                                        text = stat.dayKey.takeLast(5),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedGrey
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Favourite Reciters
            if (favouriteReciters.isNotEmpty()) {
                item {
                    Text("Favourite Reciters", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(favouriteReciters, key = { it.id }) { reciter ->
                            GlassCard(
                                onClick = { onOpenReciter(reciter) },
                                modifier = Modifier.width(136.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    ReciterAvatar(name = reciter.name, photoUrl = reciter.photoUrl, size = 58.dp)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = reciter.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SoftWhite,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Favourite Surahs
            if (favouriteSurahNumbers.isNotEmpty()) {
                item {
                    Text("Favourite Surahs", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(favouriteSurahNumbers.toList(), key = { it }) { num ->
                            val surah = QuranCatalog.surahByNumber(num)
                            GlassCard(
                                onClick = { onPlaySurah(num) },
                                modifier = Modifier.width(150.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${surah.number}. ${surah.englishName}", style = MaterialTheme.typography.titleSmall, color = SoftWhite, maxLines = 1)
                                        Text(surah.englishTranslation, style = MaterialTheme.typography.bodySmall, color = MutedGrey, maxLines = 1)
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = SoftLavender)
                                }
                            }
                        }
                    }
                }
            }

            // Recently Played History
            if (recentlyPlayed.isNotEmpty()) {
                item {
                    Text("Recent Sessions", style = MaterialTheme.typography.titleLarge, color = SoftWhite)
                }
                items(recentlyPlayed.take(6), key = { it.key }) { item ->
                    val surah = QuranCatalog.surahByNumber(item.surahNumber)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        onClick = { onPlaySurah(item.surahNumber) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text("${surah.number}. ${surah.englishName}", style = MaterialTheme.typography.titleSmall, color = SoftWhite, modifier = Modifier.weight(1f))
                            Text(item.reciterName, style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightMetricCard(
    icon: ImageVector,
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(cornerRadius = 18.dp, modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.2f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.labelMedium, color = MutedGrey)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = SoftWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatListeningTime(totalSeconds: Long): String {
    if (totalSeconds < 60L) return "${totalSeconds}s"
    val mins = totalSeconds / 60L
    val hours = mins / 60L
    return if (hours > 0L) "${hours}h ${mins % 60L}m" else "${mins}m"
}
