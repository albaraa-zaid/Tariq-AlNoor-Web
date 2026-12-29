package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldCardDark
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorEmeraldDeep
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorParchment
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState

@Composable
fun ReadingModeScreen(
    state: NoorUiState,
    page: Int,
    ayahs: List<AyahData>,
    onBack: () -> Unit,
    onPageChange: (Int) -> Unit,
    onOpenGoToPage: () -> Unit,
    onToggleBookmark: (Int, Int, Int, String) -> Unit,
    onShare: (String, String) -> Unit
) {
    BackHandler(onBack = onBack)
    var nightPage by remember(state.prefs.appearanceMode) {
        mutableStateOf(state.prefs.appearanceMode == "DARK")
    }
    val surahMeta = QuranMetadata.getSurahForPage(page)
    val juz = ayahs.firstOrNull()?.juz ?: QuranMetadata.getJuzForSurahAyah(surahMeta.number, 1)
    val isBookmarked = state.prefs.bookmarks.any { it.pageNumber == page }

    val formattedMushafText = remember(ayahs) {
        ayahs.joinToString("  ") { ayah ->
            "${ayah.text} ﴿${QuranMetadata.toArabicDigits(ayah.numberInSurah)}﴾"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NoorEmeraldDark, NoorEmerald, NoorEmeraldDeep)))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onBack)
                        .testTag("mushaf_back_btn"),
                    shape = CircleShape,
                    color = NoorEmeraldCardDark,
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.5f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = NoorGoldBright
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Reading Mode",
                        fontFamily = DisplaySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = "✦ Full Mushaf • Distraction Free ✦",
                        fontFamily = SansFontFamily,
                        fontSize = 11.sp,
                        color = NoorGoldBright.copy(alpha = 0.9f)
                    )
                }
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onOpenGoToPage)
                        .testTag("mushaf_settings_btn"),
                    shape = CircleShape,
                    color = NoorEmeraldCardDark,
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.5f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Go to Page & Settings",
                            tint = NoorGoldBright
                        )
                    }
                }
            }

            // Mushaf Page Frame with floating side controls
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (nightPage) Color(0xFF0E2920) else NoorParchment,
                    border = BorderStroke(2.5.dp, NoorGold),
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                            .border(1.dp, NoorGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Mushaf meta row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = surahMeta.number.toString(),
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (nightPage) NoorGoldBright else NoorEmerald
                                )
                                Text(
                                    text = surahMeta.arabicName.replace("سُورَةُ ", ""),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 13.sp,
                                    color = if (nightPage) NoorTextLight else NoorEmeraldDark
                                )
                            }

                            // Ornate Emerald Surah Header Banner
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NoorEmerald,
                                border = BorderStroke(1.5.dp, NoorGold)
                            ) {
                                Text(
                                    text = surahMeta.arabicName,
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = NoorGoldBright,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "الجزء $juz",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 12.sp,
                                    color = if (nightPage) NoorGoldBright else NoorEmerald
                                )
                                Text(
                                    text = "صفحة $page",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 12.sp,
                                    color = if (nightPage) NoorTextLight else NoorEmeraldDark
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Scrollable Mushaf Arabic page body
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (surahMeta.number != 9 && ayahs.any { it.numberInSurah == 1 && it.surahNumber != 1 }) {
                                Text(
                                    text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (state.prefs.arabicFontSizeSp + 2f).sp,
                                    color = if (nightPage) NoorGoldBright else NoorEmerald,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = formattedMushafText.ifBlank {
                                        "جاري تحميل الصفحة $page من المصحف..."
                                    },
                                    fontFamily = AmiriFontFamily,
                                    fontSize = state.prefs.arabicFontSizeSp.sp,
                                    lineHeight = (state.prefs.arabicFontSizeSp * 1.95f).sp,
                                    color = if (nightPage) NoorTextLight else Color(0xFF1A1A1A),
                                    textAlign = TextAlign.Justify,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Page number medallion footer
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(NoorEmerald)
                                .border(1.dp, NoorGold, RoundedCornerShape(999.dp))
                                .padding(horizontal = 18.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = QuranMetadata.toArabicDigits(page),
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = NoorGoldBright
                            )
                        }
                    }
                }

                // Floating Right-Edge Controls: Bookmark / Next / Previous
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable {
                                onToggleBookmark(surahMeta.number, 1, page, "Page $page • ${surahMeta.englishName}")
                            }
                            .testTag("mushaf_bookmark_btn"),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.2.dp, NoorGold),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Bookmark page",
                                tint = NoorEmerald
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { if (page < QuranMetadata.TOTAL_PAGES) onPageChange(page + 1) }
                            .testTag("mushaf_next_btn"),
                        shape = CircleShape,
                        color = NoorEmerald,
                        border = BorderStroke(1.2.dp, NoorGold),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next Page",
                                tint = NoorGoldBright
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable { if (page > 1) onPageChange(page - 1) }
                            .testTag("mushaf_prev_btn"),
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(1.2.dp, NoorGold),
                        shadowElevation = 6.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous Page",
                                tint = NoorEmerald
                            )
                        }
                    }
                }
            }

            // Bottom emerald bar: Night, Page pill, Share
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { nightPage = !nightPage },
                    shape = CircleShape,
                    color = NoorEmeraldCardDark,
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.5f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.NightsStay,
                            contentDescription = "Toggle page night mode",
                            tint = NoorGoldBright
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .clickable(onClick = onOpenGoToPage)
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = NoorGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "Page $page of ${QuranMetadata.TOTAL_PAGES}",
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = NoorGoldBright,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onShare("Mushaf Page $page", formattedMushafText) },
                    shape = CircleShape,
                    color = NoorEmeraldCardDark,
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.5f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share page",
                            tint = NoorGoldBright
                        )
                    }
                }
            }
        }
    }
}
