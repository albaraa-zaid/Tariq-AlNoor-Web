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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranMetadata
import com.example.ui.components.formatBytes
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorNightBlue
import com.example.ui.theme.NoorNightBlueBorder
import com.example.ui.theme.NoorNightBlueCard
import com.example.ui.theme.NoorSuccessGreen
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState

@Composable
fun RecitersScreen(
    state: NoorUiState,
    onBack: () -> Unit,
    onSetDefaultReciter: (String) -> Unit,
    onPreviewReciter: (String) -> Unit,
    onDownloadCurrentSurah: (String, Int) -> Unit,
    onDeleteDownloadedSurah: (String, Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val currentSurah = QuranMetadata.getSurahMeta(state.selectedSurahNumber)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoorNightBlue),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("reciters_back_btn")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reciters & Offline Audio",
                        fontFamily = DisplaySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = Color.White
                    )
                    Text(
                        text = "${QuranMetadata.reciters.size} Real Reciters • ${formatBytes(state.audio.totalOfflineBytes)} cached",
                        fontFamily = SansFontFamily,
                        fontSize = 11.5.sp,
                        color = NoorGoldBright
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                color = NoorNightBlueCard,
                border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "Tap any reciter to set as default. Use Preview to hear Ayat al-Kursi / Al-Fatihah, or download Surah ${currentSurah.englishName} (${currentSurah.ayahCount} ayahs) for offline listening.",
                    modifier = Modifier.padding(12.dp),
                    fontFamily = SansFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = NoorTextLight.copy(alpha = 0.8f)
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(QuranMetadata.reciters, key = { "${it.id}_${it.name}" }) { reciter ->
                    val isDefault = state.prefs.defaultReciterId == reciter.id
                    val isPlayingThis = state.audio.isPlaying && state.audio.reciterId == reciter.id
                    val dlKey = "${reciter.id}:${currentSurah.number}"
                    val isDownloaded = state.audio.downloadedSurahKeys.contains(dlKey)
                    val isDownloading = state.audio.activeDownloadKey == dlKey

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSetDefaultReciter(reciter.id) }
                            .testTag("full_reciter_${reciter.name.lowercase().replace(" ", "_")}"),
                        shape = RoundedCornerShape(18.dp),
                        color = if (isDefault) NoorGold.copy(alpha = 0.14f) else NoorNightBlueCard,
                        border = BorderStroke(1.dp, if (isDefault) NoorGold else NoorNightBlueBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(if (isDefault) NoorGold.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, if (isDefault) NoorGoldBright else NoorNightBlueBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = reciter.initials,
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDefault) NoorGoldBright else Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = reciter.name,
                                        fontFamily = SansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = reciter.arabicName,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 15.sp,
                                        color = NoorGoldBright
                                    )
                                    Text(
                                        text = "${reciter.style} • ${reciter.country} • ${reciter.id}",
                                        fontFamily = SansFontFamily,
                                        fontSize = 10.5.sp,
                                        color = NoorTextLight.copy(alpha = 0.65f)
                                    )
                                }
                                if (isDefault) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Default reciter",
                                        tint = NoorGoldBright,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .height(38.dp)
                                        .clickable { onPreviewReciter(reciter.id) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isPlayingThis) NoorGold else Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, if (isPlayingThis) NoorGoldBright else NoorNightBlueBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingThis) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Preview",
                                            tint = if (isPlayingThis) NoorNightBlue else NoorGoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isPlayingThis) "Playing" else "Preview",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isPlayingThis) NoorNightBlue else Color.White
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clickable {
                                            if (isDownloaded) onDeleteDownloadedSurah(reciter.id, currentSurah.number)
                                            else if (!isDownloading) onDownloadCurrentSurah(reciter.id, currentSurah.number)
                                        },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isDownloaded) NoorSuccessGreen.copy(alpha = 0.2f) else NoorGold.copy(alpha = 0.14f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDownloaded) NoorSuccessGreen else NoorGold.copy(alpha = 0.55f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isDownloaded) Icons.Rounded.DeleteOutline else Icons.Rounded.Download,
                                            contentDescription = null,
                                            tint = if (isDownloaded) NoorSuccessGreen else NoorGoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = when {
                                                isDownloaded -> "Saved • Remove"
                                                isDownloading -> "${(state.audio.downloadProgress * 100).toInt()}%"
                                                else -> "Download ${currentSurah.englishName}"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDownloaded) NoorSuccessGreen else NoorGoldBright,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (isDownloading) {
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { state.audio.downloadProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = NoorGoldBright,
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
