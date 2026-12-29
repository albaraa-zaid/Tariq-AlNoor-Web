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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranMetadata
import com.example.ui.components.CircularProgressGauge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorEmeraldCardDark
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorEmeraldDeep
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState

@Composable
fun TasbihScreen(
    state: NoorUiState,
    onBack: () -> Unit,
    onUpdateTasbih: (Int, Int, Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val haptics = LocalHapticFeedback.current
    val count = state.prefs.tasbihCount
    val target = state.prefs.tasbihTarget
    val dhikrIdx = state.prefs.tasbihDhikrIndex.coerceIn(0, QuranMetadata.tasbihPhrases.lastIndex)
    val (arabic, translit, meaning) = QuranMetadata.tasbihPhrases[dhikrIdx]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NoorEmeraldDark, NoorEmeraldDeep))),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("tasbih_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                Text(
                    text = "Digital Tasbih",
                    fontFamily = DisplaySerifFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                IconButton(onClick = { onUpdateTasbih(0, target, dhikrIdx) }) {
                    Icon(Icons.Rounded.Refresh, "Reset counter", tint = NoorGoldBright)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dhikr selector chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(QuranMetadata.tasbihPhrases) { idx, (_, name, _) ->
                    val selected = idx == dhikrIdx
                    Surface(
                        modifier = Modifier
                            .height(40.dp)
                            .clickable { onUpdateTasbih(0, target, idx) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) NoorGold else NoorEmeraldCardDark,
                        border = BorderStroke(1.dp, if (selected) NoorGoldBright else NoorGold.copy(alpha = 0.35f))
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (selected) NoorEmeraldDark else Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = arabic,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = NoorGoldBright,
                textAlign = TextAlign.Center
            )
            Text(
                text = translit,
                fontFamily = DisplaySerifFontFamily,
                fontSize = 18.sp,
                color = Color.White
            )
            Text(
                text = meaning,
                fontFamily = SansFontFamily,
                fontSize = 12.5.sp,
                color = NoorTextLight.copy(alpha = 0.72f)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Big tactile counter ring
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(NoorEmeraldCardDark.copy(alpha = 0.9f))
                    .border(2.dp, NoorGold.copy(alpha = 0.65f), CircleShape)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val next = count + 1
                        onUpdateTasbih(if (next > target) 1 else next, target, dhikrIdx)
                    }
                    .testTag("tasbih_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressGauge(
                    progress = if (target > 0) (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f,
                    centerTitle = "$count",
                    centerSubtitle = "of $target • Tap",
                    size = 190.dp,
                    strokeWidth = 10.dp,
                    startColor = NoorGold,
                    endColor = NoorGoldBright
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Target selector
            Row(
                modifier = Modifier.padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(33, 99, 100).forEach { t ->
                    val active = t == target
                    Surface(
                        modifier = Modifier
                            .height(44.dp)
                            .clickable { onUpdateTasbih(0, t, dhikrIdx) },
                        shape = RoundedCornerShape(999.dp),
                        color = if (active) NoorGold else NoorEmeraldCardDark,
                        border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.5f))
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Goal $t",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) NoorEmeraldDark else NoorGoldBright
                            )
                        }
                    }
                }
            }
        }
    }
}
