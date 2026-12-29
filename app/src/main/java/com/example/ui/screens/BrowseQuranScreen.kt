package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranMetadata
import com.example.data.SurahMeta
import com.example.ui.components.GoldCircularNumber
import com.example.ui.components.HeaderPatternBackground
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldBorder
import com.example.ui.theme.NoorEmeraldCardDark
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorEmeraldDeep
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorGoldLight
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState
import kotlin.math.roundToInt

@Composable
fun BrowseQuranScreen(
    state: NoorUiState,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenPage: (Int) -> Unit,
    onOpenGoToPage: () -> Unit,
    onToggleBookmark: (Int, Int, Int, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf("Surahs") } // "Surahs", "Juz'", "Bookmarks"
    var selectedJuz by remember { mutableStateOf(state.selectedJuzFilter) }
    var showAllSurahs by remember { mutableStateOf(false) }

    val lastMeta = QuranMetadata.getSurahMeta(state.prefs.lastReadSurah)
    val lastMem = state.prefs.getMemorizedCountForSurah(lastMeta.number)
    val lastProg = if (lastMeta.ayahCount > 0) lastMem.toFloat() / lastMeta.ayahCount.toFloat() else 0f

    val filteredSurahs = remember(searchQuery, selectedJuz, showAllSurahs, activeTab) {
        val base = when {
            searchQuery.isNotBlank() -> QuranMetadata.allSurahs.filter { s ->
                s.englishName.contains(searchQuery, ignoreCase = true) ||
                    s.englishTranslation.contains(searchQuery, ignoreCase = true) ||
                    s.arabicName.contains(searchQuery) ||
                    s.number.toString() == searchQuery.trim()
            }
            selectedJuz != null -> QuranMetadata.allSurahs.filter { it.startJuz == selectedJuz }
            showAllSurahs -> QuranMetadata.allSurahs
            else -> QuranMetadata.popularSurahNumbers.map { QuranMetadata.getSurahMeta(it) }
        }
        base
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NoorEmeraldDark, NoorEmeraldDeep))),
        contentAlignment = Alignment.TopCenter
    ) {
        HeaderPatternBackground(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            overlayAlpha = 0.45f
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NoorEmeraldCardDark)
                            .border(1.5.dp, NoorGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = NoorGoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Assalamu Alaikum,",
                            fontFamily = SansFontFamily,
                            fontSize = 11.5.sp,
                            color = NoorTextLight.copy(alpha = 0.72f)
                        )
                        Text(
                            text = "Continue Reading",
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = Color.White
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onOpenGoToPage)
                            .testTag("browse_goto_page_btn"),
                        shape = RoundedCornerShape(14.dp),
                        color = NoorGold
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Go to Page",
                                tint = NoorEmeraldDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Search bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = NoorEmeraldCardDark.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = NoorGoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search Surah, Juz, Ayah...",
                                        color = NoorTextLight.copy(alpha = 0.55f),
                                        fontFamily = SansFontFamily,
                                        fontSize = 13.5.sp
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = Color.White,
                                        fontFamily = SansFontFamily,
                                        fontSize = 14.sp
                                    ),
                                    cursorBrush = SolidColor(NoorGoldBright),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("browse_search_input")
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = NoorTextLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Last Read Bookmark Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clickable { onOpenSurah(lastMeta.number, state.prefs.lastReadAyah) }
                        .testTag("browse_last_read_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = NoorEmerald,
                    border = BorderStroke(1.2.dp, NoorGold.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = NoorGoldBright,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "LAST READ • BOOKMARK",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp,
                                color = NoorGoldBright
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Surah ${lastMeta.englishName}",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Ayah ${state.prefs.lastReadAyah} • Page ${state.prefs.lastReadPage} • Juz ${lastMeta.startJuz}",
                                    fontFamily = SansFontFamily,
                                    fontSize = 12.sp,
                                    color = NoorTextLight.copy(alpha = 0.78f)
                                )
                            }
                            Text(
                                text = lastMeta.arabicName,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = NoorGoldBright
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { lastProg.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = NoorGold,
                                trackColor = Color.White.copy(alpha = 0.16f),
                                strokeCap = StrokeCap.Round
                            )
                            Text(
                                text = "${(lastProg * 100).roundToInt()}%",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NoorGoldBright
                            )
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(NoorGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Resume reading",
                                    tint = NoorEmeraldDark,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Tabs: Surahs | Juz' | Bookmarks
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Surahs", "Juz'", "Bookmarks").forEach { tab ->
                        val active = activeTab == tab
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clickable {
                                    activeTab = tab
                                    if (tab != "Juz'") selectedJuz = null
                                }
                                .testTag("browse_tab_${tab.replace("'", "").lowercase()}"),
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) NoorGold else NoorEmeraldCardDark,
                            border = BorderStroke(1.dp, if (active) NoorGoldBright else NoorEmeraldBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tab,
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (active) NoorEmeraldDark else NoorTextLight
                                )
                            }
                        }
                    }
                }
            }

            if (activeTab == "Bookmarks") {
                if (state.prefs.bookmarks.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = NoorEmeraldCardDark,
                            border = BorderStroke(1.dp, NoorEmeraldBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    tint = NoorGoldLight,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No bookmarks yet",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Tap the bookmark icon while reading to save pages or verses here.",
                                    fontFamily = SansFontFamily,
                                    fontSize = 12.5.sp,
                                    color = NoorTextLight.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                } else {
                    items(state.prefs.bookmarks, key = { "${it.surahNumber}:${it.ayahNumber}:${it.pageNumber}" }) { bm ->
                        val meta = QuranMetadata.getSurahMeta(bm.surahNumber)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                                .clickable { onOpenSurah(bm.surahNumber, bm.ayahNumber) },
                            shape = RoundedCornerShape(18.dp),
                            color = NoorEmeraldCardDark,
                            border = BorderStroke(1.dp, NoorEmeraldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GoldCircularNumber(number = bm.surahNumber, darkStyle = true)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = bm.label.ifBlank { meta.englishName },
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Ayah ${bm.ayahNumber} • Page ${bm.pageNumber}",
                                        color = NoorGoldLight,
                                        fontSize = 12.sp
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleBookmark(bm.surahNumber, bm.ayahNumber, bm.pageNumber, bm.label) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = "Remove bookmark",
                                        tint = NoorGoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Browse by Juz' 1-30 Grid (always shown on Juz' tab, or compact header on Surahs tab)
                if (activeTab == "Juz'" || searchQuery.isBlank()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Browse by Juz'",
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (selectedJuz != null) "Clear filter" else "All 30",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = NoorGoldBright,
                                modifier = Modifier
                                    .clickable { selectedJuz = null }
                                    .padding(6.dp)
                            )
                        }
                        JuzGrid30(
                            selectedJuz = selectedJuz,
                            currentJuz = lastMeta.startJuz,
                            onJuzClick = { juz ->
                                selectedJuz = juz
                                onOpenPage(QuranMetadata.getPageForJuz(juz))
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Surahs header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "Search Results (${filteredSurahs.size})"
                                selectedJuz != null -> "Juz $selectedJuz Surahs"
                                showAllSurahs -> "All 114 Surahs"
                                else -> "Popular Surahs"
                            },
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = Color.White
                        )
                        if (searchQuery.isBlank() && selectedJuz == null) {
                            Text(
                                text = if (showAllSurahs) "Show Popular" else "See All 114 >",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = NoorGoldBright,
                                modifier = Modifier
                                    .clickable { showAllSurahs = !showAllSurahs }
                                    .padding(6.dp)
                                    .testTag("toggle_all_surahs_btn")
                            )
                        }
                    }
                }

                items(filteredSurahs, key = { it.number }) { surah ->
                    SurahBrowseRow(
                        surah = surah,
                        memorizedCount = state.prefs.getMemorizedCountForSurah(surah.number),
                        isBookmarked = state.prefs.bookmarks.any { it.surahNumber == surah.number },
                        onClick = { onOpenSurah(surah.number, 1) },
                        onBookmark = {
                            onToggleBookmark(surah.number, 1, surah.startPage, "Surah ${surah.englishName}")
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun JuzGrid30(
    selectedJuz: Int?,
    currentJuz: Int,
    onJuzClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in 0 until 6) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (col in 0 until 5) {
                    val juz = row * 5 + col + 1
                    val isActive = juz == selectedJuz || (selectedJuz == null && juz == currentJuz)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clickable { onJuzClick(juz) }
                            .testTag("juz_cell_$juz"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isActive) NoorGold else NoorEmeraldCardDark,
                        border = BorderStroke(
                            1.dp,
                            if (isActive) NoorGoldBright else NoorEmeraldBorder
                        )
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "JUZ",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.5.sp,
                                color = if (isActive) NoorEmeraldDark else NoorGoldLight
                            )
                            Text(
                                text = juz.toString(),
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (isActive) NoorEmeraldDark else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahBrowseRow(
    surah: SurahMeta,
    memorizedCount: Int,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("surah_row_${surah.number}"),
        shape = RoundedCornerShape(18.dp),
        color = NoorEmeraldCardDark,
        border = BorderStroke(1.dp, NoorEmeraldBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GoldCircularNumber(number = surah.number, darkStyle = true)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.englishName,
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${surah.englishTranslation} • ${surah.ayahCount} Ayahs • ${surah.revelationType}",
                    fontFamily = SansFontFamily,
                    fontSize = 11.sp,
                    color = NoorTextLight.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (memorizedCount > 0) {
                    Text(
                        text = "$memorizedCount/${surah.ayahCount} memorized",
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.5.sp,
                        color = NoorGoldBright
                    )
                }
            }
            Text(
                text = surah.arabicName.replace("سُورَةُ ", ""),
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = NoorGoldBright,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            IconButton(onClick = onBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Bookmark ${surah.englishName}",
                    tint = if (isBookmarked) NoorGoldBright else NoorTextLight.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
