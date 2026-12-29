package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranMetadata
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorParchment
import com.example.ui.theme.NoorParchmentBorder
import com.example.ui.theme.NoorTextDark
import com.example.ui.theme.NoorTextMuted
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoToPageBottomSheet(
    state: NoorUiState,
    onDismiss: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onToggleNightMode: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onBookmarkPage: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember { mutableStateOf("Page") } // Page, Juz, Surah
    var pageInput by remember { mutableStateOf("") }
    val currentPage = state.selectedPageNumber
    val isNight = state.prefs.appearanceMode == "DARK"
    val isBookmarked = state.prefs.bookmarks.any { it.pageNumber == currentPage }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NoorParchment,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.size(48.dp))
                Text(
                    text = "Go to Page",
                    fontFamily = DisplaySerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = NoorEmerald
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("goto_sheet_close")) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = NoorEmerald
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Tabs: Page | Juz | Surah
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFFEEE6D5))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Page", "Juz", "Surah").forEach { tab ->
                    val active = activeTab == tab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clickable { activeTab = tab }
                            .testTag("goto_tab_${tab.lowercase()}"),
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) NoorEmerald else Color.Transparent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab,
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) Color.White else NoorEmerald
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Search page input + Go button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, NoorParchmentBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = NoorTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (pageInput.isEmpty()) {
                                Text(
                                    text = "Search page (1–604)...",
                                    fontSize = 13.sp,
                                    color = NoorTextMuted
                                )
                            }
                            BasicTextField(
                                value = pageInput,
                                onValueChange = { s -> pageInput = s.filter { it.isDigit() }.take(3) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = TextStyle(fontSize = 14.sp, color = NoorTextDark),
                                cursorBrush = SolidColor(NoorEmerald),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("goto_page_input")
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .height(46.dp)
                        .clickable {
                            val num = pageInput.toIntOrNull()
                            if (num != null && num in 1..QuranMetadata.TOTAL_PAGES) {
                                onSelectPage(num)
                                onDismiss()
                            }
                        }
                        .testTag("goto_page_go_btn"),
                    shape = RoundedCornerShape(14.dp),
                    color = NoorEmerald
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Go",
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (activeTab) {
                "Page" -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Left scrollable list of pages near currentPage
                        val pageRange = ((currentPage - 2).coerceAtLeast(1)..(currentPage + 12).coerceAtMost(604)).toList()
                        LazyColumn(
                            modifier = Modifier.weight(1.1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(pageRange) { p ->
                                val sMeta = QuranMetadata.getSurahForPage(p)
                                val selected = p == currentPage
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelectPage(p)
                                            onDismiss()
                                        },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) Color(0xFFF6EBCB) else Color.White,
                                    border = BorderStroke(1.dp, if (selected) NoorGold else NoorParchmentBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(if (selected) NoorGold.copy(alpha = 0.25f) else Color(0xFFF3ECE0))
                                                .border(1.dp, NoorGold, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$p",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = NoorEmerald
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Page $p",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = NoorEmeraldDark
                                            )
                                            Text(
                                                text = sMeta.englishName,
                                                fontSize = 10.5.sp,
                                                color = NoorTextMuted,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Right column: Quick Juz grid + Reading Settings
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, NoorParchmentBorder)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = "Quick Juz",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = NoorEmerald
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    for (r in 0..1) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            for (c in 1..5) {
                                                val j = r * 5 + c
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(28.dp)
                                                        .clickable {
                                                            onSelectPage(QuranMetadata.getPageForJuz(j))
                                                            onDismiss()
                                                        },
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFF6F0E4),
                                                    border = BorderStroke(0.8.dp, NoorParchmentBorder)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("$j", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = NoorEmerald)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, NoorParchmentBorder)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.NightsStay, null, tint = NoorEmerald, modifier = Modifier.size(14.dp))
                                            Text("Night", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = NoorTextDark)
                                        }
                                        Switch(
                                            checked = isNight,
                                            onCheckedChange = { onToggleNightMode() },
                                            colors = SwitchDefaults.colors(checkedTrackColor = NoorEmerald)
                                        )
                                    }
                                    Slider(
                                        value = state.prefs.arabicFontSizeSp,
                                        onValueChange = onFontSizeChange,
                                        valueRange = 18f..38f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = NoorGold,
                                            activeTrackColor = NoorEmerald
                                        )
                                    )
                                    Text(
                                        text = "${state.prefs.arabicFontSizeSp.toInt()} pt • Arabic",
                                        fontSize = 10.sp,
                                        color = NoorTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
                "Juz" -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (row in 0 until 6) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (col in 0 until 5) {
                                    val j = row * 5 + col + 1
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clickable {
                                                onSelectPage(QuranMetadata.getPageForJuz(j))
                                                onDismiss()
                                            },
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, NoorParchmentBorder)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Juz $j", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = NoorEmerald)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(QuranMetadata.allSurahs, key = { it.number }) { s ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectSurah(s.number)
                                        onDismiss()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, NoorParchmentBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${s.number}. ${s.englishName}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = NoorTextDark)
                                    Text("Page ${s.startPage}", fontSize = 11.sp, color = NoorEmerald, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Full-width Bookmark this Page CTA
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clickable { onBookmarkPage(currentPage) }
                    .testTag("bookmark_this_page_btn"),
                shape = RoundedCornerShape(14.dp),
                color = NoorEmerald,
                border = BorderStroke(1.dp, NoorGold)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = NoorGoldBright,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isBookmarked) "Page $currentPage Bookmarked" else "Bookmark this Page",
                        fontFamily = DisplaySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Prev / Page X of 604 / Go to Page
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.clickable {
                        if (currentPage > 1) onSelectPage(currentPage - 1)
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, NoorParchmentBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, null, tint = NoorEmerald, modifier = Modifier.size(16.dp))
                        Text("Previous", fontSize = 12.sp, color = NoorEmerald, fontWeight = FontWeight.SemiBold)
                    }
                }
                Text(
                    text = "Page $currentPage of 604",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = NoorTextDark
                )
                Surface(
                    modifier = Modifier.clickable {
                        if (currentPage < 604) onSelectPage(currentPage + 1)
                    },
                    shape = RoundedCornerShape(999.dp),
                    color = NoorEmerald
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Next", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
