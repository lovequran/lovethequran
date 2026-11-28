package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.PlaylistUi
import com.example.data.model.Reciter
import com.example.data.model.SurahMeta
import com.example.ui.SearchUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.ReciterAvatar
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    searchState: SearchUiState,
    reciters: List<Reciter>,
    surahs: List<SurahMeta>,
    playlists: List<PlaylistUi>,
    recentSearches: List<String>,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onCommitRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onPlaySurah: (Int) -> Unit,
    onOpenSurahInReader: (Int) -> Unit,
    onSelectAndOpenReciter: (Reciter) -> Unit,
    onPlayPlaylist: (PlaylistUi) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val query = searchState.query.trim()
    val matchingReciters = remember(query, reciters) {
        if (query.isBlank()) emptyList()
        else reciters.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.country.contains(query, ignoreCase = true)
        }.take(8)
    }
    val matchingSurahs = remember(query, surahs) {
        if (query.isBlank()) emptyList()
        else surahs.filter {
            it.englishName.contains(query, ignoreCase = true) ||
                it.englishTranslation.contains(query, ignoreCase = true) ||
                it.arabicName.contains(query) ||
                it.number.toString() == query
        }.take(8)
    }
    val matchingPlaylists = remember(query, playlists) {
        if (query.isBlank()) emptyList()
        else playlists.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
        }.take(6)
    }

    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = SoftWhite)
                }
                OutlinedTextField(
                    value = searchState.query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search reciters, Surahs, verses, playlists...", color = MutedGrey) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SoftLavender) },
                    trailingIcon = {
                        if (searchState.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = MutedGrey)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuminousViolet,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = SoftWhite,
                        unfocusedTextColor = SoftWhite,
                        focusedContainerColor = GlassSurface,
                        unfocusedContainerColor = GlassSurface
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("global_search_input")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = bottomContentPadding),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (query.isBlank()) {
                    if (recentSearches.isNotEmpty()) {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Recent Searches", style = MaterialTheme.typography.titleMedium, color = SoftWhite)
                                TextButton(onClick = onClearRecentSearches) {
                                    Text("Clear", color = SoftLavender)
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                recentSearches.forEach { term ->
                                    AssistChip(
                                        onClick = { onQueryChange(term) },
                                        leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                        label = { Text(term) }
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Text(
                            text = "Try searching for \"Alafasy\", \"Ar-Rahman\", \"Sleep\", or any verse keyword like \"mercy\" or \"light\".",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedGrey
                        )
                    }
                } else {
                    if (matchingReciters.isNotEmpty()) {
                        item { Text("Reciters", style = MaterialTheme.typography.titleMedium, color = SoftLavender) }
                        items(matchingReciters, key = { "r_${it.id}" }) { reciter ->
                            GlassCard(
                                cornerRadius = 16.dp,
                                onClick = {
                                    onCommitRecentSearch(query)
                                    onSelectAndOpenReciter(reciter)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                                    ReciterAvatar(name = reciter.name, photoUrl = reciter.photoUrl, size = 44.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(reciter.name, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                        Text(reciter.recitationStyle, style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                                    }
                                }
                            }
                        }
                    }

                    if (matchingSurahs.isNotEmpty()) {
                        item { Text("Surahs", style = MaterialTheme.typography.titleMedium, color = SoftLavender) }
                        items(matchingSurahs, key = { "s_${it.number}" }) { surah ->
                            GlassCard(
                                cornerRadius = 16.dp,
                                onClick = {
                                    onCommitRecentSearch(query)
                                    onPlaySurah(surah.number)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${surah.number}. ${surah.englishName}", style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                        Text("${surah.englishTranslation} · ${surah.ayahCount} Ayahs", style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                                    }
                                    IconButton(onClick = {
                                        onCommitRecentSearch(query)
                                        onOpenSurahInReader(surah.number)
                                    }) {
                                        Icon(Icons.Rounded.MenuBook, contentDescription = "Read Surah", tint = SacredGold)
                                    }
                                    IconButton(onClick = {
                                        onCommitRecentSearch(query)
                                        onPlaySurah(surah.number)
                                    }) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Surah", tint = SoftWhite)
                                    }
                                }
                            }
                        }
                    }

                    if (matchingPlaylists.isNotEmpty()) {
                        item { Text("Playlists", style = MaterialTheme.typography.titleMedium, color = SoftLavender) }
                        items(matchingPlaylists, key = { "p_${it.id}" }) { pl ->
                            GlassCard(
                                cornerRadius = 16.dp,
                                onClick = {
                                    onCommitRecentSearch(query)
                                    onPlayPlaylist(pl)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.title, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                        Text("${pl.tracks.size} Surahs · ${pl.description}", style = MaterialTheme.typography.bodySmall, color = MutedGrey, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Playlist", tint = SoftWhite)
                                }
                            }
                        }
                    }

                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Quran Verses & Translations", style = MaterialTheme.typography.titleMedium, color = SoftLavender)
                            if (searchState.isSearchingVerses) {
                                Spacer(modifier = Modifier.width(8.dp))
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = SoftLavender)
                            }
                        }
                    }

                    if (searchState.verseMatches.isNotEmpty()) {
                        items(searchState.verseMatches, key = { "v_${it.surahNumber}_${it.ayahNumberInSurah}" }) { match ->
                            GlassCard(
                                cornerRadius = 16.dp,
                                onClick = {
                                    onCommitRecentSearch(query)
                                    onOpenSurahInReader(match.surahNumber)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${match.surahNameEnglish} ${match.surahNumber}:${match.ayahNumberInSurah}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = SacredGold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = match.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SoftWhite,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else if (!searchState.isSearchingVerses && query.length >= 3) {
                        item {
                            Text(
                                text = searchState.verseSearchError ?: "No matching verses found for \"$query\".",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedGrey
                            )
                        }
                    }
                }
            }
        }
    }
}
