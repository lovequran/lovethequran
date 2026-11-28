package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QuranCatalog
import com.example.data.model.Reciter
import com.example.ui.components.GlassCard
import com.example.ui.components.ReciterAvatar
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

private enum class ReciterFilter(val label: String) {
    ALL("All"),
    POPULAR("Popular"),
    FAVOURITES("Favourites"),
    HAFS("Hafs"),
    WARSH("Warsh")
}

@Composable
fun RecitersScreen(
    reciters: List<Reciter>,
    isLoadingLive: Boolean,
    selectedReciterId: String,
    favouriteReciterIds: Set<String>,
    onSelectReciter: (Reciter) -> Unit,
    onToggleFavouriteReciter: (String) -> Unit,
    onPlaySurahForReciter: (Int, Reciter) -> Unit,
    bottomContentPadding: Dp,
    initialDetailReciter: Reciter? = null,
    onClearInitialDetail: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(ReciterFilter.ALL) }
    var detailReciter by remember(initialDetailReciter) { mutableStateOf(initialDetailReciter) }

    val filteredReciters = remember(reciters, searchQuery, activeFilter, favouriteReciterIds) {
        reciters.filter { r ->
            val matchesQuery = searchQuery.isBlank() ||
                r.name.contains(searchQuery, ignoreCase = true) ||
                r.country.contains(searchQuery, ignoreCase = true) ||
                r.recitationStyle.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (activeFilter) {
                ReciterFilter.ALL -> true
                ReciterFilter.POPULAR -> r.isPopular
                ReciterFilter.FAVOURITES -> r.id in favouriteReciterIds
                ReciterFilter.HAFS -> r.recitationStyle.contains("Hafs", ignoreCase = true)
                ReciterFilter.WARSH -> r.recitationStyle.contains("Warsh", ignoreCase = true)
            }
            matchesQuery && matchesFilter
        }
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Quran Reciters",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SoftWhite
                    )
                    Text(
                        text = "${reciters.size} authentic reciters available",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftLavender
                    )
                }
                if (isLoadingLive) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = SoftLavender,
                        strokeWidth = 2.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search reciters by name, country, style...", color = MutedGrey) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SoftLavender) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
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
                    .fillMaxWidth()
                    .testTag("reciters_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ReciterFilter.entries) { filter ->
                    val selected = activeFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { activeFilter = filter },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalPurple,
                            selectedLabelColor = SoftWhite,
                            containerColor = GlassSurface,
                            labelColor = MutedGrey
                        ),
                        modifier = Modifier.testTag("reciter_filter_${filter.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredReciters.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(bottom = bottomContentPadding)
                ) {
                    Text(
                        text = if (activeFilter == ReciterFilter.FAVOURITES) {
                            "No favourite reciters yet. Tap the heart on any reciter to save them."
                        } else {
                            "No reciters matched \"$searchQuery\"."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedGrey
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = bottomContentPadding),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredReciters, key = { it.id }) { reciter ->
                        val isFav = reciter.id in favouriteReciterIds
                        val isDefault = reciter.id == selectedReciterId
                        ReciterListRow(
                            reciter = reciter,
                            isSelected = isDefault,
                            isFavourite = isFav,
                            onClick = { detailReciter = reciter },
                            onPlay = {
                                onSelectReciter(reciter)
                                val firstSurah = reciter.availableSurahs.firstOrNull() ?: 1
                                onPlaySurahForReciter(firstSurah, reciter)
                            },
                            onToggleFav = { onToggleFavouriteReciter(reciter.id) }
                        )
                    }
                }
            }
        }
    }

    detailReciter?.let { reciter ->
        ReciterDetailSheet(
            reciter = reciter,
            isSelected = reciter.id == selectedReciterId,
            isFavourite = reciter.id in favouriteReciterIds,
            onDismiss = {
                detailReciter = null
                onClearInitialDetail()
            },
            onSetAsDefault = { onSelectReciter(reciter) },
            onToggleFav = { onToggleFavouriteReciter(reciter.id) },
            onPlaySurah = { surahNum ->
                onSelectReciter(reciter)
                onPlaySurahForReciter(surahNum, reciter)
            }
        )
    }
}

@Composable
private fun ReciterListRow(
    reciter: Reciter,
    isSelected: Boolean,
    isFavourite: Boolean,
    onClick: () -> Unit,
    onPlay: () -> Unit,
    onToggleFav: () -> Unit
) {
    GlassCard(
        glowBorder = isSelected,
        cornerRadius = 18.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reciter_row_${reciter.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            ReciterAvatar(
                name = reciter.name,
                photoUrl = reciter.photoUrl,
                size = 56.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = reciter.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Active Reciter",
                            tint = SoftLavender,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                val metaText = buildString {
                    if (reciter.country.isNotBlank()) append("${reciter.country} · ")
                    append(reciter.recitationStyle)
                    append(" · ${reciter.availableSurahs.size} Surahs")
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGrey,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleFav,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favourite Reciter",
                    tint = if (isFavourite) Color(0xFFFF6B8B) else MutedGrey
                )
            }
            IconButton(
                onClick = onPlay,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play ${reciter.name}",
                    tint = SoftWhite
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReciterDetailSheet(
    reciter: Reciter,
    isSelected: Boolean,
    isFavourite: Boolean,
    onDismiss: () -> Unit,
    onSetAsDefault: () -> Unit,
    onToggleFav: () -> Unit,
    onPlaySurah: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var surahFilter by remember { mutableStateOf("") }
    val availableSurahMetas = remember(reciter.id, surahFilter) {
        val list = reciter.availableSurahs.ifEmpty { (1..114).toList() }
            .map { QuranCatalog.surahByNumber(it) }
        if (surahFilter.isBlank()) list
        else list.filter {
            it.englishName.contains(surahFilter, ignoreCase = true) ||
                it.number.toString() == surahFilter.trim()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                ReciterAvatar(
                    name = reciter.name,
                    photoUrl = reciter.photoUrl,
                    size = 76.dp
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reciter.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoftWhite
                    )
                    if (reciter.country.isNotBlank()) {
                        Text(
                            text = reciter.country,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SacredGold
                        )
                    }
                    Text(
                        text = reciter.recitationStyle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftLavender
                    )
                }
            }

            if (reciter.biography.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = reciter.biography,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedGrey
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = { onPlaySurah(reciter.availableSurahs.firstOrNull() ?: 1) },
                    colors = ButtonDefaults.buttonColors(containerColor = LuminousViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play Al-Fatihah")
                }
                OutlinedButton(
                    onClick = onSetAsDefault,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = if (isSelected) "Active Reciter" else "Set Active",
                        color = if (isSelected) SoftLavender else SoftWhite
                    )
                }
                IconButton(
                    onClick = onToggleFav,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favourite",
                        tint = if (isFavourite) Color(0xFFFF6B8B) else SoftWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = surahFilter,
                onValueChange = { surahFilter = it },
                placeholder = { Text("Filter ${availableSurahMetas.size} available Surahs...", color = MutedGrey) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuminousViolet,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor = SoftWhite,
                    unfocusedTextColor = SoftWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(290.dp)
            ) {
                items(availableSurahMetas, key = { it.number }) { surah ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GlassSurface,
                        onClick = { onPlaySurah(surah.number) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "${surah.number}.",
                                style = MaterialTheme.typography.labelLarge,
                                color = SoftLavender,
                                modifier = Modifier.width(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = surah.englishName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SoftWhite
                                )
                                Text(
                                    text = "${surah.englishTranslation} · ${surah.ayahCount} Ayahs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedGrey
                                )
                            }
                            Text(
                                text = surah.arabicName,
                                fontFamily = AmiriArabicFamily,
                                fontSize = 18.sp,
                                color = SacredGold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play ${surah.englishName}",
                                tint = SoftWhite
                            )
                        }
                    }
                }
            }
        }
    }
}
