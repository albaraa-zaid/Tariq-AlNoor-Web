package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.QuranMetadata
import com.example.ui.components.CircularProgressGauge
import com.example.ui.components.formatReadingTime
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorAmberFlame
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldCardDark
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorEmeraldDeep
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorGoldLight
import com.example.ui.theme.NoorSuccessGreen
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState
import kotlin.math.roundToInt

@Composable
fun JourneyMapScreen(
    state: NoorUiState,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenAchievements: () -> Unit
) {
    val completedSurahs = state.prefs.completedSurahNumbers
    val overallPct = state.prefs.overallProgressPercent
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_journey_bg)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoorEmeraldDeep),
        contentAlignment = Alignment.TopCenter
    ) {
        AsyncImage(
            model = R.drawable.img_journey_bg,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            NoorEmeraldDark.copy(alpha = 0.72f),
                            NoorEmeraldDeep.copy(alpha = 0.62f),
                            NoorEmeraldDeep.copy(alpha = 0.9f)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Assalamu Alaikum",
                            fontFamily = SansFontFamily,
                            fontSize = 12.sp,
                            color = NoorTextLight.copy(alpha = 0.75f)
                        )
                        Text(
                            text = "Your Spiritual Journey",
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            color = Color.White
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            modifier = Modifier
                                .height(40.dp)
                                .clickable(onClick = onOpenAchievements)
                                .testTag("journey_achievements_btn"),
                            shape = RoundedCornerShape(999.dp),
                            color = NoorGold.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, NoorGoldBright)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Achievements",
                                    tint = NoorGoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Badges",
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = NoorGoldBright
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NoorEmeraldCardDark.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = NoorAmberFlame,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "${state.prefs.currentStreakDays}",
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Overall Progress Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = NoorEmeraldCardDark.copy(alpha = 0.88f),
                    border = BorderStroke(1.2.dp, NoorGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Overall Progress",
                                fontFamily = SansFontFamily,
                                fontSize = 12.sp,
                                color = NoorGoldLight
                            )
                            Text(
                                text = "${String.format("%.1f", overallPct)}%",
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${completedSurahs.size} of 114 Surahs • ${state.prefs.memorizedAyahs.size}/6236 ayahs",
                                fontFamily = SansFontFamily,
                                fontSize = 12.sp,
                                color = NoorTextLight.copy(alpha = 0.78f)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (overallPct / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = NoorGoldBright,
                                trackColor = Color.White.copy(alpha = 0.16f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        CircularProgressGauge(
                            progress = completedSurahs.size / 114f,
                            centerTitle = "${completedSurahs.size}/114",
                            centerSubtitle = "Surahs",
                            size = 86.dp,
                            strokeWidth = 7.dp,
                            startColor = NoorGold,
                            endColor = NoorGoldBright
                        )
                    }
                }
            }

            // 3 compact stat pills
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JourneyStatPill(
                        icon = Icons.Rounded.Schedule,
                        value = formatReadingTime(state.prefs.totalReadingSeconds),
                        label = "Reading",
                        modifier = Modifier.weight(1f)
                    )
                    JourneyStatPill(
                        icon = Icons.Rounded.AutoStories,
                        value = "${state.prefs.totalActiveDays}",
                        label = "Days Active",
                        modifier = Modifier.weight(1f)
                    )
                    JourneyStatPill(
                        icon = Icons.Rounded.TrackChanges,
                        value = "Lvl ${state.prefs.level}",
                        label = state.prefs.levelTitle,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "A path of light, one surah at a time.",
                    fontFamily = DisplaySerifFontFamily,
                    fontSize = 14.sp,
                    color = NoorGoldBright,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Winding Vertical Surah Journey Line (starts Al-Fatihah -> Al-Ma'idah -> ... -> An-Nas)
            itemsIndexed(QuranMetadata.allSurahs, key = { _, s -> s.number }) { index, surah ->
                val memCount = state.prefs.getMemorizedCountForSurah(surah.number)
                val completed = memCount >= surah.ayahCount
                val inProgress = memCount > 0 && !completed
                val pct = if (surah.ayahCount > 0) (memCount.toFloat() / surah.ayahCount.toFloat() * 100f).roundToInt() else 0
                val isLeft = index % 2 == 0

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp)
                        .clickable { onOpenSurah(surah.number, 1) }
                        .padding(horizontal = 16.dp)
                        .testTag("journey_node_${surah.number}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left side card or empty
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        if (isLeft) {
                            JourneyNodeCard(
                                surahName = surah.englishName,
                                subtitle = "${surah.number} • ${surah.ayahCount} ayat • Juz ${surah.startJuz}",
                                statusLabel = when {
                                    completed -> "Completed"
                                    inProgress -> "In Progress • $pct%"
                                    else -> "Start Surah"
                                },
                                completed = completed,
                                inProgress = inProgress
                            )
                        }
                    }

                    // Center glowing vertical journey line + node circle
                    Box(
                        modifier = Modifier
                            .width(72.dp)
                            .height(86.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            drawLine(
                                color = if (completed || inProgress) NoorGoldBright.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f),
                                start = Offset(cx, 0f),
                                end = Offset(cx, size.height),
                                strokeWidth = 3.dp.toPx()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(if (inProgress) 46.dp else 40.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        completed -> NoorGold
                                        inProgress -> NoorEmerald
                                        else -> NoorEmeraldCardDark
                                    }
                                )
                                .border(
                                    width = if (inProgress) 2.5.dp else 1.5.dp,
                                    color = if (completed || inProgress) NoorGoldBright else Color.White.copy(alpha = 0.35f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                completed -> Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Completed",
                                    tint = NoorEmeraldDark,
                                    modifier = Modifier.size(22.dp)
                                )
                                inProgress -> Text(
                                    text = "${surah.number}",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = NoorGoldBright
                                )
                                else -> Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Not started",
                                    tint = Color.White.copy(alpha = 0.55f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Right side card or empty
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (!isLeft) {
                            JourneyNodeCard(
                                surahName = surah.englishName,
                                subtitle = "${surah.number} • ${surah.ayahCount} ayat • Juz ${surah.startJuz}",
                                statusLabel = when {
                                    completed -> "Completed"
                                    inProgress -> "In Progress • $pct%"
                                    else -> "Start Surah"
                                },
                                completed = completed,
                                inProgress = inProgress
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JourneyStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NoorEmeraldCardDark.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.32f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NoorGoldBright,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = value,
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White,
                    maxLines = 1
                )
                Text(
                    text = label,
                    fontFamily = SansFontFamily,
                    fontSize = 9.5.sp,
                    color = NoorTextLight.copy(alpha = 0.7f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun JourneyNodeCard(
    surahName: String,
    subtitle: String,
    statusLabel: String,
    completed: Boolean,
    inProgress: Boolean
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NoorEmeraldCardDark.copy(alpha = 0.86f),
        border = BorderStroke(
            1.dp,
            when {
                completed -> NoorGoldBright
                inProgress -> NoorGold
                else -> Color.White.copy(alpha = 0.16f)
            }
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = surahName,
                fontFamily = DisplaySerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = subtitle,
                fontFamily = SansFontFamily,
                fontSize = 10.sp,
                color = NoorTextLight.copy(alpha = 0.7f),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = statusLabel,
                fontFamily = SansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = when {
                    completed -> NoorSuccessGreen
                    inProgress -> NoorGoldBright
                    else -> NoorTextLight.copy(alpha = 0.55f)
                }
            )
        }
    }
}
