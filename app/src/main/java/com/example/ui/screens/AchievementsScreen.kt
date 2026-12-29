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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AchievementItem
import com.example.ui.components.HeaderPatternBackground
import com.example.ui.components.formatReadingTime
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorAmberFlame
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

@Composable
fun AchievementsScreen(
    state: NoorUiState,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedFilter by remember { mutableStateOf("All") }
    val allBadges = state.prefs.achievements
    val filtered = remember(allBadges, selectedFilter) {
        if (selectedFilter == "All") allBadges else allBadges.filter { it.category == selectedFilter }
    }
    val xpRemaining = (300 - state.prefs.xpIntoLevel).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NoorEmeraldDark, NoorEmeraldDeep))),
        contentAlignment = Alignment.TopCenter
    ) {
        HeaderPatternBackground(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            overlayAlpha = 0.45f
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("achievements_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Achievements",
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Keep walking in light",
                            fontFamily = SansFontFamily,
                            fontSize = 12.sp,
                            color = NoorGoldLight
                        )
                    }
                }
            }

            // Real Level Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = NoorEmeraldCardDark.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, NoorGold)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(NoorGold.copy(alpha = 0.2f))
                                .border(2.dp, NoorGoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = NoorGoldBright,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Level ${state.prefs.level}",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NoorGoldBright
                            )
                            Text(
                                text = state.prefs.levelTitle,
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${state.prefs.xp} XP • $xpRemaining to Level ${state.prefs.level + 1}",
                                fontFamily = SansFontFamily,
                                fontSize = 11.5.sp,
                                color = NoorTextLight.copy(alpha = 0.78f)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { state.prefs.xpIntoLevel / 300f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = NoorGoldBright,
                                trackColor = Color.White.copy(alpha = 0.16f),
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Badges", "Streaks", "Milestones").forEach { filter ->
                        val active = selectedFilter == filter
                        Surface(
                            modifier = Modifier
                                .height(40.dp)
                                .clickable { selectedFilter = filter },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) NoorGold else NoorEmeraldCardDark,
                            border = BorderStroke(1.dp, if (active) NoorGoldBright else NoorGold.copy(alpha = 0.35f))
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filter,
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (active) NoorEmeraldDark else NoorTextLight
                                )
                            }
                        }
                    }
                }
            }

            // 2-column badge grid
            item {
                val rows = filtered.chunked(2)
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { badge ->
                                AchievementBadgeCard(
                                    badge = badge,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Weekly Reflection real summary
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = NoorEmeraldCardDark,
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Weekly Reflection",
                            fontFamily = DisplaySerifFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            ReflectionMetric("${state.prefs.activeDaysThisWeek} days", "Active")
                            ReflectionMetric(formatReadingTime(state.prefs.totalReadingSeconds), "Time")
                            ReflectionMetric("${state.prefs.completedSurahNumbers.size} surahs", "Completed")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(
    badge: AchievementItem,
    modifier: Modifier = Modifier
) {
    val icon = when (badge.iconKey) {
        "first_light" -> Icons.Rounded.WbSunny
        "streak" -> Icons.Rounded.LocalFireDepartment
        "explorer" -> Icons.Rounded.Explore
        "night" -> Icons.Rounded.Brightness3
        "halfway" -> Icons.Rounded.AutoStories
        else -> Icons.Rounded.Star
    }
    val progress = if (badge.target > 0) (badge.current.toFloat() / badge.target.toFloat()).coerceIn(0f, 1f) else 0f

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = NoorEmeraldCardDark,
        border = BorderStroke(
            width = if (badge.unlocked) 1.5.dp else 1.dp,
            color = if (badge.unlocked) NoorGoldBright else Color.White.copy(alpha = 0.14f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (badge.unlocked) NoorGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                    .border(
                        1.5.dp,
                        if (badge.unlocked) NoorGoldBright else Color.White.copy(alpha = 0.25f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (badge.unlocked) icon else Icons.Rounded.Lock,
                    contentDescription = badge.title,
                    tint = if (badge.unlocked) {
                        if (badge.iconKey == "streak") NoorAmberFlame else NoorGoldBright
                    } else Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = badge.title,
                fontFamily = DisplaySerifFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = badge.description,
                fontFamily = SansFontFamily,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                color = NoorTextLight.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier.height(32.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = if (badge.unlocked) NoorSuccessGreen else NoorGold,
                trackColor = Color.White.copy(alpha = 0.14f),
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (badge.unlocked) NoorGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f)
            ) {
                Text(
                    text = if (badge.unlocked) "Unlocked" else "${badge.current}/${badge.target}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = if (badge.unlocked) NoorGoldBright else NoorTextLight.copy(alpha = 0.72f)
                )
            }
        }
    }
}

@Composable
private fun ReflectionMetric(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = DisplaySerifFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = NoorGoldBright
        )
        Text(
            text = label,
            fontFamily = SansFontFamily,
            fontSize = 11.sp,
            color = NoorTextLight.copy(alpha = 0.72f)
        )
    }
}
