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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PrayerTimeCalculator
import com.example.data.QuranMetadata
import com.example.ui.components.AudioWaveformVisualizer
import com.example.ui.components.CircularProgressGauge
import com.example.ui.components.HeaderPatternBackground
import com.example.ui.components.PremiumGoldBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorAmberFlame
import com.example.ui.theme.NoorCream
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldBorder
import com.example.ui.theme.NoorEmeraldBright
import com.example.ui.theme.NoorEmeraldCardDark
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorEmeraldDeep
import com.example.ui.theme.NoorEmeraldLight
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorGoldLight
import com.example.ui.theme.NoorTextDark
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.NoorTextMuted
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: NoorUiState,
    onOpenBrowse: () -> Unit,
    onOpenSurah: (Int, Int) -> Unit,
    onOpenAudio: () -> Unit,
    onPlayVerse: (Int, Int) -> Unit,
    onToggleBookmark: (Int, Int, Int, String) -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenDua: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSwitchHomeStyle: () -> Unit,
    onShareVerse: (String, String) -> Unit,
    onRetryQuranDownload: () -> Unit,
    onOpenPrayerPicker: () -> Unit
) {
    val isClassicDarkHome = state.prefs.homeStyle == "CLASSIC" || state.prefs.appearanceMode == "DARK"
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val verseOfDay = remember(dayOfYear) {
        QuranMetadata.dailyVerses[dayOfYear % QuranMetadata.dailyVerses.size]
    }
    val lastSurahMeta = QuranMetadata.getSurahMeta(state.prefs.lastReadSurah)
    val lastSurahMemCount = state.prefs.getMemorizedCountForSurah(lastSurahMeta.number)
    val lastSurahProgress = if (lastSurahMeta.ayahCount > 0) {
        lastSurahMemCount.toFloat() / lastSurahMeta.ayahCount.toFloat()
    } else 0f

    val isBookmarked = state.prefs.bookmarks.any {
        it.surahNumber == verseOfDay.surahNumber && it.ayahNumber == verseOfDay.ayahNumber
    }
    val isPlayingVod = state.audio.isPlaying &&
        state.audio.surahNumber == verseOfDay.surahNumber &&
        state.audio.ayahNumber == verseOfDay.ayahNumber

    val schedule = state.prayerSchedule
    val validPrayer = schedule != null && schedule.isValid && schedule.nextPrayer != null
    val nextPrayer = schedule?.nextPrayer
    val countdown = schedule?.nextCountdown.orEmpty()
    val fajrTime = schedule?.entries?.firstOrNull { it.name == "Fajr" }?.time12 ?: ""
    val maghribTime = schedule?.entries?.firstOrNull { it.name == "Maghrib" }?.time12 ?: ""

    val bgBrush = if (isClassicDarkHome) {
        Brush.verticalGradient(listOf(NoorEmeraldDark, NoorEmeraldDeep))
    } else {
        Brush.verticalGradient(listOf(NoorCream, Color(0xFFF6EFE1)))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (isClassicDarkHome) {
                // =========================================================
                // HOME 1: Luxury Dark Emerald + Glowing Gold Frame Design
                // =========================================================
                item {
                    ClassicHomeHeader(
                        userName = state.prefs.userName,
                        streak = state.prefs.currentStreakDays,
                        lastReadLabel = "Juz ${lastSurahMeta.startJuz} • ${lastSurahMeta.englishName}",
                        onLastReadClick = { onOpenSurah(lastSurahMeta.number, state.prefs.lastReadAyah) },
                        onToggleDarkMode = onToggleDarkMode,
                        onSwitchStyle = onSwitchHomeStyle,
                        onSettingsClick = onOpenSettings
                    )
                }

                // Quran offline fetch status banner
                if (state.quranLoad.isLoading || state.quranLoad.errorMessage != null) {
                    item {
                        QuranSyncBanner(
                            state = state,
                            darkStyle = true,
                            onRetry = onRetryQuranDownload,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                // Glowing Gold Verse of the Day Card
                item {
                    ClassicVerseOfDayCard(
                        verse = verseOfDay,
                        isPlaying = isPlayingVod,
                        audioProgress = if (isPlayingVod && state.audio.durationMs > 0) {
                            state.audio.positionMs.toFloat() / state.audio.durationMs.toFloat()
                        } else 0f,
                        isBookmarked = isBookmarked,
                        onPlayClick = {
                            if (isPlayingVod) onOpenAudio()
                            else onPlayVerse(verseOfDay.surahNumber, verseOfDay.ayahNumber)
                        },
                        onBookmarkClick = {
                            onToggleBookmark(
                                verseOfDay.surahNumber,
                                verseOfDay.ayahNumber,
                                QuranMetadata.getSurahMeta(verseOfDay.surahNumber).startPage,
                                verseOfDay.reference
                            )
                        },
                        onShareClick = {
                            onShareVerse(
                                verseOfDay.reference,
                                "${verseOfDay.arabic}\n\n${verseOfDay.translation}\n— ${verseOfDay.reference}"
                            )
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                // Today's Progress + Daily Goal (REAL CALCULATIONS ONLY)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val todayCount = state.prefs.memorizedTodayCount
                        val dailyGoal = state.prefs.dailyGoal
                        val todayPct = state.prefs.todayProgressPercent
                        val remaining = (dailyGoal - todayCount).coerceAtLeast(0)

                        Surface(
                            modifier = Modifier.weight(1.25f),
                            shape = RoundedCornerShape(20.dp),
                            color = NoorEmeraldCardDark,
                            border = BorderStroke(1.dp, NoorEmeraldBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressGauge(
                                    progress = todayPct / 100f,
                                    centerTitle = "${todayPct.roundToInt()}%",
                                    centerSubtitle = "Today",
                                    size = 72.dp,
                                    strokeWidth = 7.dp,
                                    startColor = NoorGold,
                                    endColor = NoorGoldBright
                                )
                                Column {
                                    Text(
                                        text = "Today's Progress",
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = NoorTextLight
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "$todayCount of $dailyGoal verses",
                                        fontFamily = SansFontFamily,
                                        fontSize = 12.sp,
                                        color = NoorGoldBright
                                    )
                                    Text(
                                        text = if (remaining > 0) "$remaining remaining" else "Goal reached!",
                                        fontFamily = SansFontFamily,
                                        fontSize = 11.sp,
                                        color = NoorTextLight.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(0.9f)
                                .clickable(onClick = onOpenProgress),
                            shape = RoundedCornerShape(20.dp),
                            color = NoorEmeraldCardDark,
                            border = BorderStroke(1.dp, NoorEmeraldBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "DAILY GOAL",
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = NoorGoldLight
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.NightsStay,
                                        contentDescription = null,
                                        tint = NoorGoldLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = "$dailyGoal",
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = " / verses",
                                        fontFamily = SansFontFamily,
                                        fontSize = 11.sp,
                                        color = NoorTextLight.copy(alpha = 0.65f),
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (todayPct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = NoorGold,
                                    trackColor = Color.White.copy(alpha = 0.14f),
                                    strokeCap = StrokeCap.Round
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "${state.prefs.memorizedAyahs.size} / 6236 total",
                                    fontFamily = SansFontFamily,
                                    fontSize = 10.sp,
                                    color = NoorTextLight.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }

                // Continue Learning Card
                item {
                    SectionHeaderRow(
                        title = "Continue Learning",
                        actionText = "View All",
                        darkStyle = true,
                        onActionClick = onOpenBrowse,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)
                    )
                    ContinueSurahCard(
                        surahMeta = lastSurahMeta,
                        memorizedCount = lastSurahMemCount,
                        progress = lastSurahProgress,
                        darkStyle = true,
                        onClick = { onOpenSurah(lastSurahMeta.number, state.prefs.lastReadAyah) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // 4 Quick Shortcuts
                item {
                    HomeShortcutsRow(
                        darkStyle = true,
                        onQuran = onOpenBrowse,
                        onTasbih = onOpenTasbih,
                        onDua = onOpenDua,
                        onMore = onOpenProgress,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                    )
                }
            } else {
                // =========================================================
                // HOME 2: Cream Light + Emerald Hero + Next Prayer Dhuhr
                // =========================================================
                item {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        HeaderPatternBackground(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(205.dp)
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
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(NoorEmeraldLight)
                                        .border(1.5.dp, NoorGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val avatarInitial = if (state.prefs.userName.startsWith("ط") || state.prefs.userName.contains("Tariq", ignoreCase = true)) {
                                        "ط"
                                    } else {
                                        state.prefs.userName.take(1).uppercase()
                                    }
                                    Text(
                                        text = avatarInitial,
                                        fontFamily = AmiriFontFamily,
                                        color = NoorGoldBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Assalamu alaikum,",
                                        fontFamily = SansFontFamily,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.8f)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = state.prefs.userName,
                                            fontFamily = AmiriFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        PremiumGoldBadge()
                                    }
                                    Text(
                                        text = "${PrayerTimeCalculator.getGregorianDateString()} • ${PrayerTimeCalculator.getHijriDateString()}",
                                        fontFamily = SansFontFamily,
                                        fontSize = 10.5.sp,
                                        color = NoorGoldBright.copy(alpha = 0.9f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = onSwitchHomeStyle,
                                    modifier = Modifier.testTag("home_style_toggle")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Style,
                                        contentDescription = "Switch Home style",
                                        tint = NoorGoldBright
                                    )
                                }
                                IconButton(
                                    onClick = onToggleDarkMode,
                                    modifier = Modifier.testTag("home_theme_toggle")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.NightsStay,
                                        contentDescription = "Toggle dark theme",
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            // Verse of the Day Emerald Hero Banner
                            DailyVerseHeroCardLight(
                                verse = verseOfDay,
                                isPlaying = isPlayingVod,
                                isBookmarked = isBookmarked,
                                onPlayClick = {
                                    if (isPlayingVod) onOpenAudio()
                                    else onPlayVerse(verseOfDay.surahNumber, verseOfDay.ayahNumber)
                                },
                                onBookmarkClick = {
                                    onToggleBookmark(
                                        verseOfDay.surahNumber,
                                        verseOfDay.ayahNumber,
                                        QuranMetadata.getSurahMeta(verseOfDay.surahNumber).startPage,
                                        verseOfDay.reference
                                    )
                                }
                            )
                        }
                    }
                }

                if (state.quranLoad.isLoading || state.quranLoad.errorMessage != null) {
                    item {
                        QuranSyncBanner(
                            state = state,
                            darkStyle = false,
                            onRetry = onRetryQuranDownload,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }

                // Search bar shortcut
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .clickable(onClick = onOpenBrowse)
                            .testTag("home_search_bar"),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFE7DEC9)),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search Quran",
                                tint = NoorEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Search surah, ayah, or topic...",
                                fontFamily = SansFontFamily,
                                fontSize = 14.sp,
                                color = NoorTextMuted,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = NoorGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Continue Reading
                item {
                    SectionHeaderRow(
                        title = "Continue Reading",
                        actionText = "See all",
                        darkStyle = false,
                        onActionClick = onOpenBrowse,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ContinueSurahCard(
                        surahMeta = lastSurahMeta,
                        memorizedCount = lastSurahMemCount,
                        progress = lastSurahProgress,
                        darkStyle = false,
                        onClick = { onOpenSurah(lastSurahMeta.number, state.prefs.lastReadAyah) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // Today's Reading % + Next Prayer Dhuhr card
                item {
                    val todayCount = state.prefs.memorizedTodayCount
                    val dailyGoal = state.prefs.dailyGoal
                    val todayPct = state.prefs.todayProgressPercent
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1.1f)
                                .clickable(onClick = onOpenProgress),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Color(0xFFEDE4D2)),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressGauge(
                                    progress = todayPct / 100f,
                                    centerTitle = "${todayPct.roundToInt()}%",
                                    centerSubtitle = "goal",
                                    size = 66.dp,
                                    strokeWidth = 6.5.dp,
                                    trackColor = Color(0xFFEAE3D5),
                                    startColor = NoorEmerald,
                                    endColor = NoorGold,
                                    titleColor = NoorEmerald,
                                    subtitleColor = NoorTextMuted
                                )
                                Column {
                                    Text(
                                        text = "Today's Reading",
                                        fontFamily = DisplaySerifFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = NoorTextDark
                                    )
                                    Text(
                                        text = "$todayCount of $dailyGoal ayahs",
                                        fontFamily = SansFontFamily,
                                        fontSize = 11.sp,
                                        color = NoorTextMuted
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFF6EBCB)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = NoorAmberFlame,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${state.prefs.currentStreakDays} day streak",
                                                fontFamily = SansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.sp,
                                                color = NoorEmeraldDark
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (validPrayer && nextPrayer != null) {
                            Surface(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .clickable(onClick = onOpenPrayerPicker)
                                    .testTag("next_prayer_card"),
                                shape = RoundedCornerShape(20.dp),
                                color = NoorEmerald,
                                shadowElevation = 3.dp
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "NEXT PRAYER",
                                            fontFamily = SansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp,
                                            color = NoorGoldBright
                                        )
                                        Icon(
                                            imageVector = Icons.Outlined.NightsStay,
                                            contentDescription = null,
                                            tint = NoorGoldBright.copy(alpha = 0.85f),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = nextPrayer.name,
                                        fontFamily = DisplaySerifFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 19.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = nextPrayer.time12,
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp,
                                        color = NoorGoldBright
                                    )
                                    Text(
                                        text = "$countdown • ${schedule?.cityLabel ?: state.prefs.prayerCity}",
                                        fontFamily = SansFontFamily,
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Fajr $fajrTime • Maghrib $maghribTime",
                                        fontFamily = SansFontFamily,
                                        fontSize = 9.sp,
                                        color = Color.White.copy(alpha = 0.7f),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // 4 Shortcuts: Qur'an, Tasbih, Dua, More
                item {
                    HomeShortcutsRow(
                        darkStyle = false,
                        onQuran = onOpenBrowse,
                        onTasbih = onOpenTasbih,
                        onDua = onOpenDua,
                        onMore = onOpenProgress,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassicHomeHeader(
    userName: String,
    streak: Int,
    lastReadLabel: String,
    onLastReadClick: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSwitchStyle: () -> Unit,
    onSettingsClick: () -> Unit
) {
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
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(NoorEmerald)
                    .border(2.dp, NoorGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val avatarInitial = if (userName.startsWith("ط") || userName.contains("Tariq", ignoreCase = true)) {
                    "ط"
                } else {
                    userName.take(1).uppercase()
                }
                Text(
                    text = avatarInitial,
                    color = NoorGoldBright,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Assalamu Alaikum,",
                    fontFamily = SansFontFamily,
                    fontSize = 12.sp,
                    color = NoorTextLight.copy(alpha = 0.75f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = userName,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    PremiumGoldBadge()
                }
                Text(
                    text = "طريق النور - Tariq AlNoor • Keep going, your light grows.",
                    fontFamily = SansFontFamily,
                    fontSize = 10.5.sp,
                    color = NoorGoldLight.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onSwitchStyle,
                modifier = Modifier.testTag("classic_style_switch")
            ) {
                Icon(
                    imageVector = Icons.Rounded.WbSunny,
                    contentDescription = "Light Home layout",
                    tint = NoorGoldBright
                )
            }
            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier.testTag("classic_settings_btn")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications & Settings",
                    tint = NoorGoldBright
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NoorEmeraldCardDark,
                border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = NoorAmberFlame,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$streak Day Streak",
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
            Surface(
                modifier = Modifier.clickable(onClick = onLastReadClick),
                shape = RoundedCornerShape(999.dp),
                color = NoorEmeraldCardDark,
                border = BorderStroke(1.dp, NoorEmeraldBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = NoorGoldBright,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = lastReadLabel,
                        fontFamily = SansFontFamily,
                        fontSize = 12.sp,
                        color = NoorTextLight
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = NoorGoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassicVerseOfDayCard(
    verse: QuranMetadata.DailyVerse,
    isPlaying: Boolean,
    audioProgress: Float,
    isBookmarked: Boolean,
    onPlayClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_home_hero_bg)
    } else null
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(NoorGoldBright, NoorGold, NoorGoldBright))),
        color = NoorEmeraldDark,
        shadowElevation = 8.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_home_hero_bg,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(NoorEmeraldDeep.copy(alpha = 0.62f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = NoorEmeraldDark.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = "VERSE OF THE DAY",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                        color = NoorGoldBright
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = verse.arabic,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        lineHeight = 46.sp,
                        color = NoorGoldBright,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = verse.transliteration,
                    fontFamily = SansFontFamily,
                    fontStyle = FontStyle.Italic,
                    fontSize = 12.sp,
                    color = NoorTextLight.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = verse.translation,
                    fontFamily = SansFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = NoorTextLight,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "— ${verse.reference}",
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = NoorGoldLight
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onPlayClick)
                            .testTag("vod_play_btn"),
                        shape = CircleShape,
                        color = NoorGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.2.dp, NoorGoldBright)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play Verse of the Day",
                                tint = NoorGoldBright,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    AudioWaveformVisualizer(
                        progress = if (isPlaying) audioProgress else 0.22f,
                        isPlaying = isPlaying,
                        barCount = 26,
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                    )
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark verse",
                            tint = NoorGoldBright
                        )
                    }
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share verse",
                            tint = NoorGoldBright
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyVerseHeroCardLight(
    verse: QuranMetadata.DailyVerse,
    isPlaying: Boolean,
    isBookmarked: Boolean,
    onPlayClick: () -> Unit,
    onBookmarkClick: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_home_hero_bg)
    } else null
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.5f)),
        shadowElevation = 6.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AsyncImage(
                model = R.drawable.img_home_hero_bg,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(NoorEmeraldDark.copy(alpha = 0.55f))
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "VERSE OF THE DAY",
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    color = NoorGoldBright
                )
                Spacer(modifier = Modifier.height(10.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = verse.arabic,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 40.sp,
                        color = NoorGoldBright,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = verse.translation,
                    fontFamily = SansFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = Color.White.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "— ${verse.reference}",
                    fontFamily = SansFontFamily,
                    fontSize = 11.sp,
                    color = NoorGoldLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onPlayClick)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("home2_listen_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Listen",
                                tint = NoorEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (isPlaying) "Playing" else "Listen",
                            color = Color.White,
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = onBookmarkClick) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = NoorGoldBright
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueSurahCard(
    surahMeta: com.example.data.SurahMeta,
    memorizedCount: Int,
    progress: Float,
    darkStyle: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBg = if (darkStyle) NoorEmeraldCardDark else Color.White
    val border = if (darkStyle) NoorEmeraldBorder else Color(0xFFEDE4D2)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("continue_surah_card"),
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(1.dp, border),
        shadowElevation = if (darkStyle) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 86.dp, height = 74.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(NoorEmerald, NoorEmeraldDark)))
                    .border(1.dp, NoorGold.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = surahMeta.arabicName.replace("سُورَةُ ", ""),
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = NoorGoldBright,
                        maxLines = 1
                    )
                    Text(
                        text = surahMeta.englishName,
                        fontFamily = SansFontFamily,
                        fontSize = 9.5.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surahMeta.englishName,
                    fontFamily = DisplaySerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = if (darkStyle) Color.White else NoorTextDark
                )
                Text(
                    text = "Surah ${surahMeta.number} • Juz ${surahMeta.startJuz} • Page ${surahMeta.startPage}",
                    fontFamily = SansFontFamily,
                    fontSize = 11.sp,
                    color = if (darkStyle) NoorTextLight.copy(alpha = 0.7f) else NoorTextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = if (darkStyle) NoorGold else NoorEmerald,
                    trackColor = if (darkStyle) Color.White.copy(alpha = 0.14f) else Color(0xFFEAE3D5),
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$memorizedCount / ${surahMeta.ayahCount} ayahs (${(progress * 100).roundToInt()}%)",
                        fontFamily = SansFontFamily,
                        fontSize = 11.sp,
                        color = if (darkStyle) NoorGoldLight else NoorTextMuted
                    )
                    if (darkStyle) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = NoorGold
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Continue",
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = NoorEmeraldDark
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = NoorEmeraldDark,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(NoorEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Continue",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeShortcutsRow(
    darkStyle: Boolean,
    onQuran: () -> Unit,
    onTasbih: () -> Unit,
    onDua: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple("Quran", Icons.Rounded.AutoStories, onQuran),
        Triple("Tasbih", Icons.Rounded.TouchApp, onTasbih),
        Triple("Dua", Icons.Rounded.VolunteerActivism, onDua),
        Triple("More", Icons.Outlined.GridView, onMore)
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        items.forEachIndexed { idx, (label, icon, action) ->
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = action)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("shortcut_${label.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (darkStyle) {
                                if (idx == 0) NoorGold.copy(alpha = 0.22f) else NoorEmeraldCardDark
                            } else {
                                if (idx == 0) Color(0xFFDCEEE6) else Color.White
                            }
                        )
                        .border(
                            width = 1.2.dp,
                            color = if (darkStyle) {
                                if (idx == 0) NoorGoldBright else NoorEmeraldBorder
                            } else {
                                Color(0xFFE7DEC9)
                            },
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (darkStyle) NoorGoldBright else NoorEmerald,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = if (darkStyle) NoorTextLight else NoorTextDark
                )
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionText: String,
    darkStyle: Boolean,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontFamily = DisplaySerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 19.sp,
            color = if (darkStyle) Color.White else NoorTextDark
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onActionClick)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = actionText,
                fontFamily = SansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = if (darkStyle) NoorGoldLight else NoorEmerald
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = if (darkStyle) NoorGoldLight else NoorEmerald,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun QuranSyncBanner(
    state: NoorUiState,
    darkStyle: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (darkStyle) NoorEmeraldCardDark else Color(0xFFEDF5F1),
        border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (state.quranLoad.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = if (darkStyle) NoorGoldBright else NoorEmerald,
                    strokeWidth = 2.5.dp
                )
            } else {
                Icon(
                    imageVector = if (state.quranLoad.errorMessage != null) Icons.Rounded.Refresh else Icons.Rounded.CloudDone,
                    contentDescription = null,
                    tint = if (darkStyle) NoorGoldBright else NoorEmerald
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (state.quranLoad.isLoading) "جاري تحميل القرآن..." else "Offline preview active (Al-Fatihah)",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (darkStyle) NoorGoldBright else NoorEmerald
                )
                Text(
                    text = state.quranLoad.errorMessage
                        ?: "Downloading full Uthmani Quran for offline reading (${(state.quranLoad.progress * 100).roundToInt()}%)",
                    fontFamily = SansFontFamily,
                    fontSize = 11.sp,
                    color = if (darkStyle) NoorTextLight.copy(alpha = 0.78f) else NoorTextMuted
                )
            }
            if (!state.quranLoad.isLoading && state.quranLoad.errorMessage != null) {
                Surface(
                    modifier = Modifier.clickable(onClick = onRetry),
                    shape = RoundedCornerShape(999.dp),
                    color = NoorGold
                ) {
                    Text(
                        text = "Retry",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontFamily = SansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = NoorEmeraldDark
                    )
                }
            }
        }
    }
}
