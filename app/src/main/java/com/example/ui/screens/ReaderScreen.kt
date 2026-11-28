package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ReadingBookmarkEntity
import com.example.data.model.AppSettings
import com.example.data.model.AyahItem
import com.example.data.model.QuranCatalog
import com.example.data.model.ReadingPosition
import com.example.data.model.SurahMeta
import com.example.data.model.TranslationOption
import com.example.ui.ReaderMode
import com.example.ui.ReaderUiState
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmiriArabicFamily
import com.example.ui.theme.DeepMidnightNavy
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LuminousViolet
import com.example.ui.theme.MutedGrey
import com.example.ui.theme.PurpleGlowBorder
import com.example.ui.theme.ReaderInkLight
import com.example.ui.theme.ReaderPaperCardLight
import com.example.ui.theme.ReaderPaperLight
import com.example.ui.theme.ReaderSecondaryLight
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SacredGold
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftWhite

@Composable
fun ReaderScreen(
    readerState: ReaderUiState,
    surahs: List<SurahMeta>,
    settings: AppSettings,
    readingPosition: ReadingPosition,
    bookmarks: List<ReadingBookmarkEntity>,
    activePlayingAyahGlobal: Int?,
    onOpenSurah: (Int) -> Unit,
    onOpenJuz: (Int) -> Unit,
    onOpenPage: (Int) -> Unit,
    onCloseReader: () -> Unit,
    onPlayFullSurah: (Int) -> Unit,
    onPlayAyah: (AyahItem, List<AyahItem>) -> Unit,
    onToggleBookmark: (AyahItem) -> Unit,
    onSaveReadingMarker: (AyahItem) -> Unit,
    onToggleReaderLightMode: (Boolean) -> Unit,
    onChangeArabicFontSize: (Float) -> Unit,
    onChangeTranslation: (TranslationOption) -> Unit,
    onShowMessage: (String) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    if (readerState.isInReadingView) {
        BackHandler { onCloseReader() }
        QuranReadingView(
            readerState = readerState,
            settings = settings,
            bookmarkedGlobals = bookmarks.map { it.globalAyahNumber }.toSet(),
            activePlayingAyahGlobal = activePlayingAyahGlobal,
            onBack = onCloseReader,
            onOpenSurah = onOpenSurah,
            onOpenJuz = onOpenJuz,
            onOpenPage = onOpenPage,
            onPlayFullSurah = onPlayFullSurah,
            onPlayAyah = onPlayAyah,
            onToggleBookmark = onToggleBookmark,
            onSaveReadingMarker = onSaveReadingMarker,
            onToggleReaderLightMode = onToggleReaderLightMode,
            onChangeArabicFontSize = onChangeArabicFontSize,
            onChangeTranslation = onChangeTranslation,
            onShowMessage = onShowMessage,
            bottomContentPadding = bottomContentPadding,
            modifier = modifier
        )
    } else {
        QuranIndexBrowser(
            surahs = surahs,
            readingPosition = readingPosition,
            bookmarks = bookmarks,
            onOpenSurah = onOpenSurah,
            onOpenJuz = onOpenJuz,
            onOpenPage = onOpenPage,
            onPlaySurah = onPlayFullSurah,
            bottomContentPadding = bottomContentPadding,
            modifier = modifier
        )
    }
}

@Composable
private fun QuranIndexBrowser(
    surahs: List<SurahMeta>,
    readingPosition: ReadingPosition,
    bookmarks: List<ReadingBookmarkEntity>,
    onOpenSurah: (Int) -> Unit,
    onOpenJuz: (Int) -> Unit,
    onOpenPage: (Int) -> Unit,
    onPlaySurah: (Int) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf(readingPosition.pageNumber.toString()) }

    val lastSurah = QuranCatalog.surahByNumber(readingPosition.surahNumber)
    val filteredSurahs = remember(surahs, search) {
        if (search.isBlank()) surahs
        else surahs.filter {
            it.englishName.contains(search, ignoreCase = true) ||
                it.englishTranslation.contains(search, ignoreCase = true) ||
                it.arabicName.contains(search) ||
                it.number.toString() == search.trim()
        }
    }

    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Quran Reader",
                style = MaterialTheme.typography.headlineLarge,
                color = SoftWhite
            )
            Text(
                text = "114 Surahs · 30 Juz · 604 Mushaf Pages",
                style = MaterialTheme.typography.bodySmall,
                color = SoftLavender
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Resume Last Reading Position Card
            GlassCard(
                glowBorder = true,
                onClick = { onOpenSurah(readingPosition.surahNumber) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reader_resume_position_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LAST READING POSITION",
                            style = MaterialTheme.typography.labelSmall,
                            color = SacredGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${lastSurah.number}. ${lastSurah.englishName} · Ayah ${readingPosition.ayahNumber}",
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftWhite
                        )
                        Text(
                            text = "Juz ${readingPosition.juzNumber} · Page ${readingPosition.pageNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedGrey
                        )
                    }
                    Text(
                        text = lastSurah.arabicName,
                        fontFamily = AmiriArabicFamily,
                        fontSize = 20.sp,
                        color = SacredGold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = GlassSurface,
                contentColor = SoftWhite
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("114 Surahs") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("30 Juz") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Pages & Saved") })
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (selectedTab) {
                0 -> {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Filter Surah by name or number...", color = MutedGrey) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SoftLavender) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousViolet,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = SoftWhite,
                            unfocusedTextColor = SoftWhite,
                            focusedContainerColor = GlassSurface,
                            unfocusedContainerColor = GlassSurface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = bottomContentPadding),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            GlassCard(
                                cornerRadius = 16.dp,
                                onClick = { onOpenSurah(surah.number) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reader_surah_item_${surah.number}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = RoyalPurple.copy(alpha = 0.65f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${surah.number}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = SoftWhite
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = surah.englishName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = SoftWhite
                                        )
                                        Text(
                                            text = "${surah.englishTranslation} · ${surah.revelationType} · ${surah.ayahCount} Ayahs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedGrey,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = surah.arabicName,
                                        fontFamily = AmiriArabicFamily,
                                        fontSize = 19.sp,
                                        color = SacredGold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    IconButton(
                                        onClick = { onPlaySurah(surah.number) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play ${surah.englishName}",
                                            tint = SoftLavender
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 110.dp),
                        contentPadding = PaddingValues(bottom = bottomContentPadding),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items((1..30).toList(), key = { it }) { juz ->
                            GlassCard(
                                cornerRadius = 16.dp,
                                onClick = { onOpenJuz(juz) },
                                modifier = Modifier.testTag("reader_juz_$juz")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = "Juz $juz",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftWhite
                                    )
                                    Text(
                                        text = "الجزء $juz",
                                        fontFamily = AmiriArabicFamily,
                                        fontSize = 16.sp,
                                        color = SacredGold
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = bottomContentPadding),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            GlassCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Jump to Mushaf Page (1 – 604)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SoftWhite
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = pageInput,
                                            onValueChange = { pageInput = it.filter { ch -> ch.isDigit() }.take(3) },
                                            singleLine = true,
                                            label = { Text("Page #") },
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = LuminousViolet,
                                                unfocusedBorderColor = GlassBorder,
                                                focusedTextColor = SoftWhite,
                                                unfocusedTextColor = SoftWhite
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Button(
                                            onClick = {
                                                val pageNum = pageInput.toIntOrNull()?.coerceIn(1, 604) ?: 1
                                                onOpenPage(pageNum)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = LuminousViolet),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Open Page")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Bookmarked Verses (${bookmarks.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftWhite
                            )
                        }

                        if (bookmarks.isEmpty()) {
                            item {
                                Text(
                                    text = "No bookmarked verses yet. Tap the bookmark icon on any verse while reading.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedGrey
                                )
                            }
                        } else {
                            items(bookmarks, key = { it.globalAyahNumber }) { bm ->
                                GlassCard(
                                    cornerRadius = 16.dp,
                                    onClick = { onOpenSurah(bm.surahNumber) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "${bm.surahNameEnglish} · Ayah ${bm.ayahNumberInSurah}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = SacredGold
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = bm.arabicSnippet,
                                            fontFamily = AmiriArabicFamily,
                                            fontSize = 18.sp,
                                            color = SoftWhite,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = bm.translationSnippet,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedGrey,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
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

@Composable
private fun QuranReadingView(
    readerState: ReaderUiState,
    settings: AppSettings,
    bookmarkedGlobals: Set<Int>,
    activePlayingAyahGlobal: Int?,
    onBack: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenJuz: (Int) -> Unit,
    onOpenPage: (Int) -> Unit,
    onPlayFullSurah: (Int) -> Unit,
    onPlayAyah: (AyahItem, List<AyahItem>) -> Unit,
    onToggleBookmark: (AyahItem) -> Unit,
    onSaveReadingMarker: (AyahItem) -> Unit,
    onToggleReaderLightMode: (Boolean) -> Unit,
    onChangeArabicFontSize: (Float) -> Unit,
    onChangeTranslation: (TranslationOption) -> Unit,
    onShowMessage: (String) -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val isLight = settings.readerLightMode
    val bgColor = if (isLight) ReaderPaperLight else Color.Transparent
    val cardBg = if (isLight) ReaderPaperCardLight else GlassSurface
    val primaryTextColor = if (isLight) ReaderInkLight else SoftWhite
    val secondaryTextColor = if (isLight) ReaderSecondaryLight else MutedGrey
    val accentColor = if (isLight) RoyalPurple else SacredGold

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showTranslationMenu by remember { mutableStateOf(false) }
    var showTypographyControls by remember { mutableStateOf(false) }

    val surahMeta = QuranCatalog.surahByNumber(readerState.selectedSurahNumber)
    val headerTitle = when (readerState.mode) {
        ReaderMode.SURAH -> "${surahMeta.number}. ${surahMeta.englishName}"
        ReaderMode.JUZ -> "Juz ${readerState.selectedJuzNumber}"
        ReaderMode.PAGE -> "Mushaf Page ${readerState.selectedPageNumber}"
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
        ) {
            // Reader Top Toolbar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to index",
                        tint = primaryTextColor
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = settings.translationOption.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryTextColor
                    )
                }

                Box {
                    OutlinedButton(
                        onClick = { showTranslationMenu = true },
                        border = BorderStroke(1.dp, if (isLight) RoyalPurple.copy(alpha = 0.4f) else GlassBorder),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Text("Translation", style = MaterialTheme.typography.labelSmall, color = primaryTextColor)
                    }
                    DropdownMenu(
                        expanded = showTranslationMenu,
                        onDismissRequest = { showTranslationMenu = false }
                    ) {
                        TranslationOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    showTranslationMenu = false
                                    onChangeTranslation(option)
                                }
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showTypographyControls = !showTypographyControls },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = "Aa",
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor
                    )
                }

                IconButton(
                    onClick = { onToggleReaderLightMode(!isLight) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isLight) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = "Toggle Reading Light/Dark Mode",
                        tint = primaryTextColor
                    )
                }
            }

            if (showTypographyControls) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Arabic ${settings.arabicFontSizeSp.toInt()}sp",
                            style = MaterialTheme.typography.labelMedium,
                            color = primaryTextColor
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Slider(
                            value = settings.arabicFontSizeSp,
                            onValueChange = onChangeArabicFontSize,
                            valueRange = 18f..42f,
                            colors = SliderDefaults.colors(
                                thumbColor = LuminousViolet,
                                activeTrackColor = LuminousViolet
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            when {
                readerState.isLoading -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = LuminousViolet)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Loading authentic Quran text...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = secondaryTextColor
                            )
                        }
                    }
                }

                readerState.error != null -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize().padding(24.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = readerState.error,
                                style = MaterialTheme.typography.bodyLarge,
                                color = primaryTextColor,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    when (readerState.mode) {
                                        ReaderMode.SURAH -> onOpenSurah(readerState.selectedSurahNumber)
                                        ReaderMode.JUZ -> onOpenJuz(readerState.selectedJuzNumber)
                                        ReaderMode.PAGE -> onOpenPage(readerState.selectedPageNumber)
                                    }
                                }
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = bottomContentPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (readerState.mode == ReaderMode.SURAH) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, if (isLight) RoyalPurple.copy(alpha = 0.2f) else PurpleGlowBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(18.dp)
                                    ) {
                                        Text(
                                            text = surahMeta.arabicName,
                                            fontFamily = AmiriArabicFamily,
                                            fontSize = 30.sp,
                                            color = accentColor
                                        )
                                        Text(
                                            text = "${surahMeta.englishName} · ${surahMeta.englishTranslation}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = primaryTextColor
                                        )
                                        Text(
                                            text = "${surahMeta.revelationType} · ${surahMeta.ayahCount} Ayahs · Juz ${surahMeta.startJuz}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = secondaryTextColor
                                        )
                                        if (surahMeta.number != 1 && surahMeta.number != 9) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "بِسْمِ ٱللَّٰهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                                fontFamily = AmiriArabicFamily,
                                                fontSize = 24.sp,
                                                color = primaryTextColor
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Button(
                                            onClick = { onPlayFullSurah(surahMeta.number) },
                                            colors = ButtonDefaults.buttonColors(containerColor = LuminousViolet),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Listen to ${surahMeta.englishName}")
                                        }
                                    }
                                }
                            }
                        }

                        items(readerState.ayahs, key = { it.globalNumber }) { ayah ->
                            val isBookmarked = ayah.globalNumber in bookmarkedGlobals
                            val isPlayingThisAyah = activePlayingAyahGlobal == ayah.globalNumber
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isPlayingThisAyah) {
                                    RoyalPurple.copy(alpha = if (isLight) 0.16f else 0.42f)
                                } else cardBg,
                                border = BorderStroke(
                                    width = if (isPlayingThisAyah) 1.5.dp else 1.dp,
                                    color = if (isPlayingThisAyah) LuminousViolet else if (isLight) Color.Black.copy(alpha = 0.08f) else GlassBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reader_ayah_${ayah.surahNumber}_${ayah.numberInSurah}")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = RoyalPurple.copy(alpha = if (isLight) 0.15f else 0.65f)
                                        ) {
                                            Text(
                                                text = "${ayah.surahNumber}:${ayah.numberInSurah}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isLight) RoyalPurple else SoftWhite,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = {
                                                    onSaveReadingMarker(ayah)
                                                    onPlayAyah(ayah, readerState.ayahs)
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = "Play Ayah",
                                                    tint = accentColor
                                                )
                                            }
                                            IconButton(
                                                onClick = { onToggleBookmark(ayah) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                    contentDescription = "Bookmark Ayah",
                                                    tint = if (isBookmarked) accentColor else secondaryTextColor
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    clipboard.setText(
                                                        AnnotatedString("${ayah.arabicText}\n\n${ayah.translationText}\n— Quran ${ayah.surahNumber}:${ayah.numberInSurah}")
                                                    )
                                                    onShowMessage("Verse copied to clipboard")
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.ContentCopy,
                                                    contentDescription = "Copy Ayah",
                                                    tint = secondaryTextColor,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(
                                                            Intent.EXTRA_TEXT,
                                                            "${ayah.arabicText}\n\n\"${ayah.translationText}\"\n— Surah ${ayah.surahNameEnglish} (${ayah.surahNumber}:${ayah.numberInSurah}) via LOVE QURAN"
                                                        )
                                                    }
                                                    context.startActivity(Intent.createChooser(shareIntent, "Share Verse"))
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Share,
                                                    contentDescription = "Share Ayah",
                                                    tint = secondaryTextColor,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Text(
                                            text = "${ayah.arabicText} ﴿${ayah.numberInSurah}﴾",
                                            fontFamily = AmiriArabicFamily,
                                            fontSize = settings.arabicFontSizeSp.sp,
                                            lineHeight = (settings.arabicFontSizeSp * 1.65f).sp,
                                            color = primaryTextColor,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    if (ayah.translationText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = ayah.translationText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = secondaryTextColor
                                        )
                                    }
                                }
                            }
                        }

                        // Next / Previous navigation footer
                        item {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        when (readerState.mode) {
                                            ReaderMode.SURAH -> if (readerState.selectedSurahNumber > 1) onOpenSurah(readerState.selectedSurahNumber - 1)
                                            ReaderMode.JUZ -> if (readerState.selectedJuzNumber > 1) onOpenJuz(readerState.selectedJuzNumber - 1)
                                            ReaderMode.PAGE -> if (readerState.selectedPageNumber > 1) onOpenPage(readerState.selectedPageNumber - 1)
                                        }
                                    }
                                ) {
                                    Text("Previous", color = primaryTextColor)
                                }
                                Text(
                                    text = settings.translationOption.attribution,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = secondaryTextColor,
                                    modifier = Modifier.align(Alignment.CenterVertically).padding(horizontal = 8.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Button(
                                    onClick = {
                                        when (readerState.mode) {
                                            ReaderMode.SURAH -> if (readerState.selectedSurahNumber < 114) onOpenSurah(readerState.selectedSurahNumber + 1)
                                            ReaderMode.JUZ -> if (readerState.selectedJuzNumber < 30) onOpenJuz(readerState.selectedJuzNumber + 1)
                                            ReaderMode.PAGE -> if (readerState.selectedPageNumber < 604) onOpenPage(readerState.selectedPageNumber + 1)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = LuminousViolet)
                                ) {
                                    Text("Next")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
