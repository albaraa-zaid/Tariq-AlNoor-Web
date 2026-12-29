package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AyahData
import com.example.data.QuranMetadata
import com.example.ui.components.OrnateAyahMarker
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorCream
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldCardDark
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorEmeraldDeep
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorGoldLight
import com.example.ui.theme.NoorParchment
import com.example.ui.theme.NoorParchmentBorder
import com.example.ui.theme.NoorSuccessGreen
import com.example.ui.theme.NoorTextDark
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.NoorTextMuted
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState

@Composable
fun QuranReaderScreen(
    state: NoorUiState,
    surahNumber: Int,
    ayahs: List<AyahData>,
    onBack: () -> Unit,
    onOpenReadingMode: () -> Unit,
    onOpenGoToPage: () -> Unit,
    onOpenAudioPlayer: () -> Unit,
    onPlayAyah: (Int, Int) -> Unit,
    onToggleMemorized: (Int, Int) -> Unit,
    onMarkSurahMemorized: (Int, Boolean) -> Unit,
    onToggleBookmark: (Int, Int, Int, String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleNightMode: () -> Unit,
    onShare: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)

    var nightMode by remember(state.prefs.appearanceMode) {
        mutableStateOf(state.prefs.appearanceMode == "DARK")
    }
    val meta = QuranMetadata.getSurahMeta(surahNumber)
    val bgColor = if (nightMode) NoorEmeraldDeep else NoorCream
    val cardColor = if (nightMode) NoorEmeraldCardDark else NoorParchment
    val cardBorder = if (nightMode) NoorGold.copy(alpha = 0.45f) else NoorParchmentBorder
    val primaryText = if (nightMode) NoorTextLight else NoorTextDark
    val mutedText = if (nightMode) NoorTextLight.copy(alpha = 0.72f) else NoorTextMuted
    val isSurahBookmarked = state.prefs.bookmarks.any { it.surahNumber == surahNumber }
    val memorizedCount = state.prefs.getMemorizedCountForSurah(surahNumber)
    val allMemorized = memorizedCount >= meta.ayahCount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header bar matching cream reader mockup
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onBack)
                    .testTag("reader_back_btn"),
                shape = CircleShape,
                color = if (nightMode) NoorEmeraldCardDark else Color.White,
                border = BorderStroke(1.dp, cardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = if (nightMode) NoorGoldBright else NoorEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = meta.arabicName.replace("سُورَةُ ", ""),
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = if (nightMode) NoorGoldBright else NoorEmerald
                )
                Text(
                    text = "Surah ${meta.englishName}",
                    fontFamily = DisplaySerifFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = primaryText
                )
                Text(
                    text = "${meta.number} • ${meta.revelationType} • ${meta.ayahCount} Ayahs",
                    fontFamily = SansFontFamily,
                    fontSize = 11.sp,
                    color = mutedText
                )
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clickable {
                        onToggleBookmark(meta.number, 1, meta.startPage, "Surah ${meta.englishName}")
                    }
                    .testTag("reader_bookmark_btn"),
                shape = CircleShape,
                color = if (nightMode) NoorEmeraldCardDark else Color.White,
                border = BorderStroke(1.dp, cardBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isSurahBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Bookmark Surah",
                        tint = if (isSurahBookmarked) NoorGold else if (nightMode) NoorGoldBright else NoorEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Sub-bar pill: Juz • Page | Reading Mode button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onOpenGoToPage)
                    .testTag("reader_page_chip"),
                shape = RoundedCornerShape(999.dp),
                color = if (nightMode) NoorEmeraldCardDark else Color(0xFFF3ECDD),
                border = BorderStroke(1.dp, cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NightsStay,
                        contentDescription = null,
                        tint = NoorGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Juz ${meta.startJuz} • Page ${meta.startPage}",
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = primaryText
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable { onMarkSurahMemorized(meta.number, !allMemorized) }
                        .testTag("reader_mark_surah_btn"),
                    shape = RoundedCornerShape(999.dp),
                    color = if (allMemorized) NoorSuccessGreen else if (nightMode) NoorEmeraldCardDark else Color.White,
                    border = BorderStroke(1.dp, if (allMemorized) NoorSuccessGreen else cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (allMemorized) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = "Mark surah memorized",
                            tint = if (allMemorized) Color.White else NoorGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "$memorizedCount/${meta.ayahCount}",
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = if (allMemorized) Color.White else primaryText
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onOpenReadingMode)
                        .testTag("reader_mushaf_mode_btn"),
                    shape = RoundedCornerShape(999.dp),
                    color = if (nightMode) NoorGold.copy(alpha = 0.2f) else Color(0xFFF3ECDD),
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "Full Mushaf Mode",
                            tint = if (nightMode) NoorGoldBright else NoorEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Reading",
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (nightMode) NoorGoldBright else NoorEmerald
                        )
                    }
                }
            }
        }

        // Scrollable Ornate Quran Card
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (surahNumber != 9 && surahNumber != 1) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = (state.prefs.arabicFontSizeSp + 2f).sp,
                            color = if (nightMode) NoorGoldBright else NoorEmerald
                        )
                    }
                }
            }

            if (ayahs.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = cardColor,
                        border = BorderStroke(1.dp, cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "جاري تحميل السورة...",
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = if (nightMode) NoorGoldBright else NoorEmerald
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Ensure internet connection on first launch to cache all 114 Surahs offline.",
                                fontFamily = SansFontFamily,
                                fontSize = 13.sp,
                                color = mutedText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(ayahs, key = { "${it.surahNumber}:${it.numberInSurah}" }) { ayah ->
                    val memorized = state.prefs.memorizedAyahs.contains("${ayah.surahNumber}:${ayah.numberInSurah}")
                    val isPlaying = state.audio.isPlaying &&
                        state.audio.surahNumber == ayah.surahNumber &&
                        state.audio.ayahNumber == ayah.numberInSurah

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ayah_card_${ayah.numberInSurah}"),
                        shape = RoundedCornerShape(20.dp),
                        color = if (memorized) {
                            if (nightMode) Color(0xFF144835) else Color(0xFFEDF6F1)
                        } else cardColor,
                        border = BorderStroke(
                            width = if (isPlaying || memorized) 1.5.dp else 1.dp,
                            color = when {
                                isPlaying -> NoorGold
                                memorized -> NoorSuccessGreen.copy(alpha = 0.7f)
                                else -> cardBorder
                            }
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Ayah text RTL Amiri
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = ayah.text,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = state.prefs.arabicFontSizeSp.sp,
                                    lineHeight = (state.prefs.arabicFontSizeSp * 1.85f).sp,
                                    color = if (nightMode) NoorTextLight else Color(0xFF1A1A1A),
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (ayah.translation.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                HorizontalDivider(color = cardBorder.copy(alpha = 0.6f))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = ayah.translation,
                                    fontFamily = SansFontFamily,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp,
                                    color = mutedText
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OrnateAyahMarker(
                                        ayahNumber = ayah.numberInSurah,
                                        textColor = if (nightMode) NoorGoldBright else NoorEmerald
                                    )
                                    Surface(
                                        modifier = Modifier
                                            .height(36.dp)
                                            .clickable { onToggleMemorized(ayah.surahNumber, ayah.numberInSurah) }
                                            .testTag("memorize_ayah_${ayah.numberInSurah}"),
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (memorized) NoorSuccessGreen else NoorGold.copy(alpha = 0.14f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (memorized) NoorSuccessGreen else NoorGold.copy(alpha = 0.5f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (memorized) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                                                contentDescription = "Mark memorized",
                                                tint = if (memorized) Color.White else if (nightMode) NoorGoldBright else NoorEmerald,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = if (memorized) "Memorized" else "Memorize",
                                                fontFamily = SansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                color = if (memorized) Color.White else primaryText
                                            )
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onPlayAyah(ayah.surahNumber, ayah.numberInSurah) }) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play ayah",
                                            tint = if (nightMode) NoorGoldBright else NoorEmerald
                                        )
                                    }
                                    IconButton(onClick = {
                                        onShare(
                                            "${meta.englishName} ${ayah.numberInSurah}",
                                            "${ayah.text}\n\n${ayah.translation}\n— Surah ${meta.englishName} (${meta.number}:${ayah.numberInSurah})"
                                        )
                                    }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = "Share ayah",
                                            tint = mutedText,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom control strip matching Quran Reader mockup
        Surface(
            color = if (nightMode) NoorEmeraldDark else Color(0xFFF6EFE0),
            border = BorderStroke(1.dp, cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "AA",
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = primaryText
                    )
                    Slider(
                        value = state.prefs.arabicFontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 18f..38f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = NoorGold,
                            activeTrackColor = NoorGold,
                            inactiveTrackColor = cardBorder
                        )
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = null,
                            tint = NoorGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = nightMode,
                            onCheckedChange = {
                                nightMode = it
                                onToggleNightMode()
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NoorEmeraldDark,
                                checkedTrackColor = NoorGold
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(52.dp)
                            .clickable {
                                val text = ayahs.take(5).joinToString("\n") { "${it.text} (${it.numberInSurah})" }
                                onShare("Surah ${meta.englishName}", text)
                            },
                        shape = CircleShape,
                        color = if (nightMode) NoorEmeraldCardDark else Color.White,
                        border = BorderStroke(1.dp, cardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share Surah",
                                tint = if (nightMode) NoorGoldBright else NoorEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .height(52.dp)
                            .clickable {
                                onPlayAyah(meta.number, 1)
                                onOpenAudioPlayer()
                            }
                            .testTag("reader_play_audio_btn"),
                        shape = RoundedCornerShape(999.dp),
                        color = NoorEmerald,
                        border = BorderStroke(1.5.dp, NoorGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 28.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Play Audio",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(52.dp)
                            .clickable {
                                onToggleBookmark(meta.number, 1, meta.startPage, "Surah ${meta.englishName}")
                            },
                        shape = CircleShape,
                        color = if (nightMode) NoorEmeraldCardDark else Color.White,
                        border = BorderStroke(1.dp, cardBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isSurahBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isSurahBookmarked) NoorGold else if (nightMode) NoorGoldBright else NoorEmerald,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
