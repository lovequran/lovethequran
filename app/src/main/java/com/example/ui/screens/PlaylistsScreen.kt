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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.PlaylistUi
import com.example.data.model.QuranCatalog
import com.example.ui.components.GlassCard
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.EmeraldPeace
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

@Composable
fun PlaylistsScreen(
    playlists: List<PlaylistUi>,
    onPlayPlaylist: (PlaylistUi, Int) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onRenamePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onAddSurahToPlaylist: (String, Int) -> Unit,
    onRemoveSurahFromPlaylist: (String, Int) -> Unit,
    onMoveTrack: (String, Int, Int) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedPlaylistId by remember { mutableStateOf<String?>(null) }
    val selectedPlaylist = playlists.firstOrNull { it.id == selectedPlaylistId }

    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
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
                        text = "Playlists",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SoftWhite
                    )
                    Text(
                        text = "Curated spiritual collections & your saved lists",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftLavender
                    )
                }
                Button(
                    onClick = { showCreateDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = LuminousViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("create_playlist_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(bottom = bottomContentPadding),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(playlists, key = { it.id }) { pl ->
                    val accent = when (pl.categoryTag) {
                        "Personal" -> Color(0xFFFF6B8B)
                        "Rest", "Serenity" -> EmeraldPeace
                        "Ramadan", "Protection" -> SacredGold
                        else -> LuminousViolet
                    }

                    GlassCard(
                        onClick = { selectedPlaylistId = pl.id },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("playlist_card_${pl.id}")
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(86.dp)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                accent.copy(alpha = 0.45f),
                                                RoyalPurple.copy(alpha = 0.55f),
                                                DeepMidnightNavy
                                            )
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.35f),
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = pl.categoryTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onPlayPlaylist(pl, 0) },
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = "Play ${pl.title}",
                                        tint = SoftWhite
                                    )
                                }
                            }
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = pl.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SoftWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pl.tracks.size} Surahs",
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

    if (showCreateDialog) {
        CreateOrRenamePlaylistDialog(
            title = "Create Playlist",
            initialName = "",
            initialDescription = "",
            includeDescription = true,
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, desc ->
                onCreatePlaylist(name, desc)
                showCreateDialog = false
            }
        )
    }

    selectedPlaylist?.let { playlist ->
        PlaylistDetailSheet(
            playlist = playlist,
            onDismiss = { selectedPlaylistId = null },
            onPlayAll = { idx -> onPlayPlaylist(playlist, idx) },
            onRename = { newTitle -> onRenamePlaylist(playlist.id, newTitle) },
            onDelete = {
                onDeletePlaylist(playlist.id)
                selectedPlaylistId = null
            },
            onAddSurah = { surahNum -> onAddSurahToPlaylist(playlist.id, surahNum) },
            onRemoveSurah = { surahNum -> onRemoveSurahFromPlaylist(playlist.id, surahNum) },
            onMoveTrack = { from, to -> onMoveTrack(playlist.id, from, to) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistDetailSheet(
    playlist: PlaylistUi,
    onDismiss: () -> Unit,
    onPlayAll: (Int) -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onAddSurah: (Int) -> Unit,
    onRemoveSurah: (Int) -> Unit,
    onMoveTrack: (Int, Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showRenameDialog by remember { mutableStateOf(false) }
    var showAddSurahPicker by remember { mutableStateOf(false) }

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlist.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = SoftWhite
                    )
                    Text(
                        text = playlist.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGrey
                    )
                }
                IconButton(onClick = { showRenameDialog = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Rename playlist", tint = SoftLavender)
                }
                if (!playlist.isDefault) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete playlist", tint = ErrorRose)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onPlayAll(0) },
                    enabled = playlist.tracks.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = LuminousViolet),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Play All (${playlist.tracks.size})")
                }
                OutlinedButton(
                    onClick = { showAddSurahPicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = SoftLavender)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Surah", color = SoftWhite)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (playlist.tracks.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxWidth().height(160.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = MutedGrey, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No Surahs yet. Tap Add Surah to build this playlist.", color = MutedGrey)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(310.dp)
                ) {
                    itemsIndexed(playlist.tracks, key = { idx, item -> "${item.number}_$idx" }) { idx, surah ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = GlassSurface,
                            onClick = { onPlayAll(idx) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${surah.number}.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SoftLavender,
                                    modifier = Modifier.width(30.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(surah.englishName, style = MaterialTheme.typography.titleSmall, color = SoftWhite)
                                    Text(surah.englishTranslation, style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                                }
                                IconButton(
                                    onClick = { if (idx > 0) onMoveTrack(idx, idx - 1) },
                                    enabled = idx > 0
                                ) {
                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move Up", tint = if (idx > 0) SoftWhite else MutedGrey.copy(alpha = 0.3f), modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { if (idx < playlist.tracks.lastIndex) onMoveTrack(idx, idx + 1) },
                                    enabled = idx < playlist.tracks.lastIndex
                                ) {
                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move Down", tint = if (idx < playlist.tracks.lastIndex) SoftWhite else MutedGrey.copy(alpha = 0.3f), modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onRemoveSurah(surah.number) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Remove Surah", tint = ErrorRose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        CreateOrRenamePlaylistDialog(
            title = "Rename Playlist",
            initialName = playlist.title,
            initialDescription = "",
            includeDescription = false,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName, _ ->
                onRename(newName)
                showRenameDialog = false
            }
        )
    }

    if (showAddSurahPicker) {
        AddSurahToPlaylistDialog(
            existingNumbers = playlist.tracks.map { it.number }.toSet(),
            onDismiss = { showAddSurahPicker = false },
            onSelectSurah = { num ->
                onAddSurah(num)
                showAddSurahPicker = false
            }
        )
    }
}

@Composable
private fun CreateOrRenamePlaylistDialog(
    title: String,
    initialName: String,
    initialDescription: String,
    includeDescription: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var desc by remember { mutableStateOf(initialDescription) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name") },
                    singleLine = true
                )
                if (includeDescription) {
                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description (optional)") },
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, desc) },
                enabled = name.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddSurahToPlaylistDialog(
    existingNumbers: Set<Int>,
    onDismiss: () -> Unit,
    onSelectSurah: (Int) -> Unit
) {
    var filter by remember { mutableStateOf("") }
    val list = remember(filter, existingNumbers) {
        QuranCatalog.allSurahs.filter {
            it.number !in existingNumbers &&
                (filter.isBlank() || it.englishName.contains(filter, ignoreCase = true) || it.number.toString() == filter.trim())
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Surah to Playlist") },
        text = {
            Column {
                OutlinedTextField(
                    value = filter,
                    onValueChange = { filter = it },
                    label = { Text("Search Surah") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(260.dp)) {
                    items(list, key = { it.number }) { surah ->
                        Surface(
                            onClick = { onSelectSurah(surah.number) },
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            ) {
                                Text("${surah.number}. ${surah.englishName}", modifier = Modifier.weight(1f))
                                Text(surah.englishTranslation, style = MaterialTheme.typography.bodySmall, color = MutedGrey)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
