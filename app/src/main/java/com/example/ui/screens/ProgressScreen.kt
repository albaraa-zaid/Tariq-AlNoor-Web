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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PrayerTimeCalculator
import com.example.data.QuranMetadata
import com.example.ui.components.CircularProgressGauge
import com.example.ui.components.EmptyMemorizationCard
import com.example.ui.components.GoldCircularNumber
import com.example.ui.components.HeaderPatternBackground
import com.example.ui.components.formatReadingTime
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.Heatmap0
import com.example.ui.theme.Heatmap1
import com.example.ui.theme.Heatmap2
import com.example.ui.theme.Heatmap3
import com.example.ui.theme.Heatmap4
import com.example.ui.theme.NoorAmberFlame
import com.example.ui.theme.NoorCream
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldBright
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorSuccessGreen
import com.example.ui.theme.NoorTextDark
import com.example.ui.theme.NoorTextMuted
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ProgressScreen(
    state: NoorUiState,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenSettings: () -> Unit,
    onEditDailyGoal: () -> Unit
) {
    val prefs = state.prefs
    val totalMem = prefs.memorizedAyahs.size
    val overallPct = prefs.overallProgressPercent
    val completedSurahs = prefs.completedSurahNumbers
    val reviewedTotal = prefs.reviewHistory.values.sum()

    // Build last 7 days chart strictly from real history
    val last7Days = remember(prefs.memorizedHistory, prefs.reviewHistory) {
        val sdfKey = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sdfLabel = SimpleDateFormat("EEE", Locale.ENGLISH)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        List(7) {
            val k = sdfKey.format(cal.time)
            val lbl = sdfLabel.format(cal.time)
            val newCount = prefs.memorizedHistory[k] ?: 0
            val revCount = prefs.reviewHistory[k] ?: 0
            cal.add(Calendar.DAY_OF_YEAR, 1)
            Triple(lbl, newCount, revCount)
        }
    }

    // Build active month streak calendar strictly from real history
    val monthMeta = remember(prefs.memorizedHistory, prefs.reviewHistory) {
        val cal = Calendar.getInstance()
        val monthTitle = SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(cal.time)
        val monthPrefix = SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
        val todayDay = cal.get(Calendar.DAY_OF_MONTH)
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val firstDayOffset = cal.get(Calendar.DAY_OF_WEEK) - 1 // Sun = 0
        Triple(monthTitle, Triple(monthPrefix, todayDay, daysInMonth), firstDayOffset)
    }

    val startedSurahs = remember(prefs.memorizedAyahs) {
        QuranMetadata.allSurahs.filter { prefs.getMemorizedCountForSurah(it.number) > 0 }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoorCream),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            // Emerald Header matching Progress design
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HeaderPatternBackground(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.5.dp, NoorGoldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val avatarInitial = if (prefs.userName.startsWith("ط") || prefs.userName.contains("Tariq", ignoreCase = true)) {
                                    "ط"
                                } else {
                                    prefs.userName.take(1).uppercase()
                                }
                                Text(
                                    text = avatarInitial,
                                    fontFamily = if (avatarInitial == "ط") AmiriFontFamily else SansFontFamily,
                                    color = NoorGoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (avatarInitial == "ط") 22.sp else 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Assalamu Alaikum,",
                                    fontFamily = SansFontFamily,
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = prefs.userName,
                                    fontFamily = if (prefs.userName.contains("ط")) AmiriFontFamily else DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = onOpenSettings) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("progress_settings_btn")) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = "Settings",
                                    tint = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Your Progress",
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 27.sp,
                            color = Color.White
                        )
                        Text(
                            text = "${PrayerTimeCalculator.getGregorianDateString()} • ${PrayerTimeCalculator.getHijriDateString()}",
                            fontFamily = SansFontFamily,
                            fontSize = 11.sp,
                            color = NoorGoldBright.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // Hero Summary Card: Circular Overall % + Ayahs Memorized / Time / Reviewed
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE7DEC9)),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressGauge(
                                progress = overallPct / 100f,
                                centerTitle = "${String.format("%.1f", overallPct)}%",
                                centerSubtitle = "Overall",
                                size = 104.dp,
                                strokeWidth = 10.dp,
                                trackColor = Color(0xFFEDE6D8),
                                startColor = NoorEmerald,
                                endColor = NoorGold,
                                titleColor = NoorEmerald,
                                subtitleColor = NoorTextMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${completedSurahs.size} / 114 Surahs",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = NoorEmerald
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProgressStatRow(
                                icon = Icons.Rounded.AutoStories,
                                value = totalMem.toString(),
                                label = "Ayahs memorized",
                                badge = "+${prefs.memorizedThisMonthCount} mo"
                            )
                            HorizontalDivider(color = Color(0xFFF0E9DC))
                            ProgressStatRow(
                                icon = Icons.Rounded.Schedule,
                                value = formatReadingTime(prefs.totalReadingSeconds),
                                label = "Total reading time",
                                badge = "${prefs.totalActiveDays}d active"
                            )
                            HorizontalDivider(color = Color(0xFFF0E9DC))
                            ProgressStatRow(
                                icon = Icons.Rounded.TrackChanges,
                                value = reviewedTotal.toString(),
                                label = "Ayahs reviewed",
                                badge = "${prefs.reviewedTodayCount} today"
                            )
                        }
                    }
                }
            }

            // 3 Compact Metric Cards: Streak, Days This Week, Daily Goal
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE7DEC9))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = NoorAmberFlame,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${prefs.currentStreakDays}",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = NoorTextDark
                                )
                            }
                            Text("Day Streak", fontSize = 11.sp, color = NoorTextMuted)
                            Text(
                                text = "Best: ${prefs.personalBestStreakDays}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NoorEmerald
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE7DEC9))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = NoorSuccessGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${prefs.activeDaysThisWeek}/7",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = NoorTextDark
                                )
                            }
                            Text("Days this week", fontSize = 10.5.sp, color = NoorTextMuted, maxLines = 1)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                repeat(7) { idx ->
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (idx < prefs.activeDaysThisWeek) NoorSuccessGreen else Heatmap0)
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onEditDailyGoal)
                            .testTag("edit_daily_goal_card"),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE7DEC9))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = null,
                                    tint = NoorGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${prefs.memorizedTodayCount}/${prefs.dailyGoal}",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = NoorTextDark
                                )
                            }
                            Text("Daily Goal", fontSize = 11.sp, color = NoorTextMuted)
                            Spacer(modifier = Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { (prefs.todayProgressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = NoorEmerald,
                                trackColor = Heatmap0,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // Memorization Activity Bar Chart (REAL DATA ONLY)
            item {
                val maxVal = (last7Days.maxOfOrNull { it.second + it.third } ?: 0).coerceAtLeast(1)
                val hasActivity = last7Days.any { it.second + it.third > 0 }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE7DEC9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Memorization Activity",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = NoorTextDark
                                )
                                Text(
                                    text = "Last 7 days • New + Reviewed",
                                    fontFamily = SansFontFamily,
                                    fontSize = 11.sp,
                                    color = NoorTextMuted
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                LegendDot(NoorEmerald, "New")
                                LegendDot(Heatmap1, "Reviewed")
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        if (!hasActivity) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No memorization activity logged yet.\nStart by marking ayahs in the Quran Reader.",
                                    fontFamily = SansFontFamily,
                                    fontSize = 12.sp,
                                    color = NoorTextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                last7Days.forEach { (dayLabel, newCount, revCount) ->
                                    val total = newCount + revCount
                                    val barHeightFrac = (total.toFloat() / maxVal.toFloat()).coerceIn(0.04f, 1f)
                                    val newFrac = if (total > 0) newCount.toFloat() / total.toFloat() else 0f
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (total > 0) {
                                            Text(
                                                text = "$total",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = NoorEmerald
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(20.dp)
                                                .height((88 * barHeightFrac).dp)
                                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                                .background(if (total == 0) Heatmap0 else Heatmap1),
                                            contentAlignment = Alignment.BottomCenter
                                        ) {
                                            if (newCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height((88 * barHeightFrac * newFrac).dp)
                                                        .background(NoorEmerald)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = dayLabel,
                                            fontSize = 10.sp,
                                            color = NoorTextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Real Streak Calendar Heatmap
            item {
                val (monthTitle, meta, offset) = monthMeta
                val (monthPrefix, todayDay, daysInMonth) = meta
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE7DEC9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Streak Calendar",
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = NoorTextDark
                            )
                            Text(
                                text = monthTitle,
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = NoorEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                                Text(
                                    text = d,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NoorTextMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val totalCells = offset + daysInMonth
                        val numRows = (totalCells + 6) / 7
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            for (r in 0 until numRows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    for (c in 0 until 7) {
                                        val cellIdx = r * 7 + c
                                        val dayNum = cellIdx - offset + 1
                                        if (dayNum < 1 || dayNum > daysInMonth) {
                                            Spacer(modifier = Modifier.weight(1f).height(32.dp))
                                        } else {
                                            val key = String.format(Locale.US, "%s-%02d", monthPrefix, dayNum)
                                            val count = (prefs.memorizedHistory[key] ?: 0) + (prefs.reviewHistory[key] ?: 0)
                                            val cellColor = when {
                                                count == 0 -> Heatmap0
                                                count < 5 -> Heatmap1
                                                count < 10 -> Heatmap2
                                                count < 20 -> Heatmap3
                                                else -> Heatmap4
                                            }
                                            val isToday = dayNum == todayDay
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(cellColor)
                                                    .then(
                                                        if (isToday) Modifier.border(2.dp, NoorGold, RoundedCornerShape(8.dp))
                                                        else Modifier
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = dayNum.toString(),
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (count >= 10) Color.White else NoorTextDark
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Less", fontSize = 10.sp, color = NoorTextMuted)
                                listOf(Heatmap0, Heatmap1, Heatmap2, Heatmap3, Heatmap4).forEach { col ->
                                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(col))
                                }
                                Text("More", fontSize = 10.sp, color = NoorTextMuted)
                            }
                            Text(
                                text = "${prefs.activeDaysThisMonth} active days",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NoorEmerald
                            )
                        }
                    }
                }
            }

            // Memorized Surahs OR Arabic empty state "ابدأ أول حفظ لك"
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(
                        text = "Memorized Surahs",
                        fontFamily = DisplaySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = NoorTextDark,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    if (startedSurahs.isEmpty()) {
                        EmptyMemorizationCard(
                            onStartClick = { onOpenSurah(1, 1) },
                            darkTheme = false
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFE7DEC9))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                startedSurahs.forEachIndexed { idx, surah ->
                                    val memCount = prefs.getMemorizedCountForSurah(surah.number)
                                    val pct = (memCount.toFloat() / surah.ayahCount.toFloat()).coerceIn(0f, 1f)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenSurah(surah.number, 1) }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        GoldCircularNumber(number = surah.number, size = 38.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${surah.englishName}  ${surah.arabicName.replace("سُورَةُ ", "")}",
                                                    fontFamily = SansFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.5.sp,
                                                    color = NoorTextDark
                                                )
                                                Text(
                                                    text = "${(pct * 100).roundToInt()}%",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = NoorEmerald
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            LinearProgressIndicator(
                                                progress = { pct },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(999.dp)),
                                                color = if (pct >= 1f) NoorSuccessGreen else NoorEmeraldBright,
                                                trackColor = Heatmap0,
                                                strokeCap = StrokeCap.Round
                                            )
                                            Text(
                                                text = "$memCount / ${surah.ayahCount} ayahs • ${if (pct >= 1f) "Mastered" else "In Progress"}",
                                                fontSize = 10.5.sp,
                                                color = NoorTextMuted,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }
                                    if (idx < startedSurahs.lastIndex) {
                                        HorizontalDivider(color = Color(0xFFF0E9DC))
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
private fun ProgressStatRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    badge: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFFEDF6F1)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = NoorEmerald,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = value,
                fontFamily = DisplaySerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = NoorTextDark
            )
            Text(
                text = label,
                fontFamily = SansFontFamily,
                fontSize = 10.5.sp,
                color = NoorTextMuted
            )
        }
        Text(
            text = badge,
            fontFamily = SansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            color = NoorSuccessGreen
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, fontSize = 10.sp, color = NoorTextMuted)
    }
}
