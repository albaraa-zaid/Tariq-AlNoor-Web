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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.QuranMetadata
import com.example.ui.components.AudioWaveformVisualizer
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorGoldLight
import com.example.ui.theme.NoorNightBlue
import com.example.ui.theme.NoorNightBlueBorder
import com.example.ui.theme.NoorNightBlueCard
import com.example.ui.theme.NoorSuccessGreen
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState

@Composable
fun AudioPlayerScreen(
    state: NoorUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleLoop: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleSleepTimer: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onOpenAllReciters: () -> Unit,
    onDownloadSurah: (String, Int) -> Unit,
    onToggleBookmark: (Int, Int, Int, String) -> Unit,
    onShare: (String, String) -> Unit,
    onDismissError: () -> Unit
) {
    val audio = state.audio
    val surahMeta = QuranMetadata.getSurahMeta(audio.surahNumber)
    val loadedAyah = state.surahAyahs[audio.surahNumber]?.find { it.numberInSurah == audio.ayahNumber }
        ?: if (audio.surahNumber == 2 && audio.ayahNumber == 255) QuranMetadata.ayatAlKursiFallback else null
    val activeReciter = QuranMetadata.reciters.find { it.id == audio.reciterId }
        ?: QuranMetadata.reciters.first()

    val isBookmarked = state.prefs.bookmarks.any {
        it.surahNumber == audio.surahNumber && it.ayahNumber == audio.ayahNumber
    }
    var isFav by remember { mutableStateOf(false) }

    val progress = if (audio.durationMs > 0) {
        (audio.positionMs.toFloat() / audio.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val downloadKey = "${audio.reciterId}:${audio.surahNumber}"
    val isDownloadingThis = audio.activeDownloadKey == downloadKey
    val isDownloaded = audio.downloadedSurahKeys.contains(downloadKey)

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_audio_night_bg)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NoorNightBlue),
        contentAlignment = Alignment.TopCenter
    ) {
        AsyncImage(
            model = R.drawable.img_audio_night_bg,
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
                            NoorNightBlue.copy(alpha = 0.65f),
                            NoorNightBlue.copy(alpha = 0.82f),
                            NoorNightBlue.copy(alpha = 0.96f)
                        )
                    )
                )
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
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("audio_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "LISTEN & RECITE",
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.6.sp,
                            color = NoorGoldBright
                        )
                        Text(
                            text = "Memorization Mode",
                            fontFamily = SansFontFamily,
                            fontSize = 12.sp,
                            color = NoorTextLight.copy(alpha = 0.78f)
                        )
                    }
                    IconButton(
                        onClick = {
                            onToggleBookmark(
                                audio.surahNumber,
                                audio.ayahNumber,
                                loadedAyah?.page ?: surahMeta.startPage,
                                "${surahMeta.englishName} • Ayah ${audio.ayahNumber}"
                            )
                        }
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark ayah",
                            tint = NoorGoldBright
                        )
                    }
                }
            }

            // Surah title + Ayat al-Kursi / current ayah Arabic
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = NoorGold.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "SURAH ${surahMeta.number} • AYAH ${audio.ayahNumber}",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = NoorGoldBright
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = surahMeta.englishName,
                                fontFamily = DisplaySerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${surahMeta.englishTranslation} • Juz ${loadedAyah?.juz ?: surahMeta.startJuz} • Page ${loadedAyah?.page ?: surahMeta.startPage}",
                                fontFamily = SansFontFamily,
                                fontSize = 12.sp,
                                color = NoorTextLight.copy(alpha = 0.7f)
                            )
                        }
                        Text(
                            text = surahMeta.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = NoorGoldBright
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = loadedAyah?.text
                                ?: if (audio.surahNumber == 2 && audio.ayahNumber == 255) QuranMetadata.ayatAlKursiFallback.text
                                else "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 42.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (!loadedAyah?.translation.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = loadedAyah!!.translation,
                            fontFamily = SansFontFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                            color = NoorTextLight.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Error notice if streaming failed
            if (audio.errorMessage != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp)
                            .clickable(onClick = onDismissError),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF4A1F1F),
                        border = BorderStroke(1.dp, Color(0xFFE57373).copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = audio.errorMessage,
                            modifier = Modifier.padding(12.dp),
                            fontFamily = SansFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFFFD6D6)
                        )
                    }
                }
            }

            // Loop / Speed / Repeat chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    AudioOptionChip(
                        icon = Icons.Rounded.RepeatOne,
                        label = if (audio.loopAyah) "Looping" else "Loop Ayah",
                        active = audio.loopAyah,
                        onClick = onToggleLoop
                    )
                    AudioOptionChip(
                        icon = Icons.Rounded.Speed,
                        label = "${audio.playbackSpeed}x",
                        active = audio.playbackSpeed != 1f,
                        onClick = onCycleSpeed
                    )
                    AudioOptionChip(
                        icon = Icons.Rounded.Repeat,
                        label = "Repeat ${audio.repeatTarget}x",
                        active = audio.repeatTarget > 1,
                        onClick = onCycleRepeat
                    )
                }
            }

            // Waveform & Scrubber
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                ) {
                    AudioWaveformVisualizer(
                        progress = progress,
                        isPlaying = audio.isPlaying,
                        barCount = 42,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                    )
                    Slider(
                        value = progress,
                        onValueChange = { frac ->
                            if (audio.durationMs > 0) {
                                onSeek((frac * audio.durationMs).toInt())
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = NoorGoldBright,
                            activeTrackColor = NoorGold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatDurationMs(audio.positionMs),
                            fontFamily = SansFontFamily,
                            fontSize = 11.sp,
                            color = NoorGoldBright
                        )
                        Text(
                            text = if (audio.durationMs > 0) {
                                "-${formatDurationMs((audio.durationMs - audio.positionMs).coerceAtLeast(0))}"
                            } else "00:00",
                            fontFamily = SansFontFamily,
                            fontSize = 11.sp,
                            color = NoorTextLight.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            // Main Transport Controls
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCycleRepeat) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Repeat mode",
                            tint = NoorTextLight.copy(alpha = 0.72f)
                        )
                    }
                    IconButton(onClick = onPrevious, modifier = Modifier.testTag("audio_prev_btn")) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous Ayah",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(74.dp)
                            .clickable(onClick = onTogglePlayPause)
                            .testTag("audio_play_pause_btn"),
                        shape = CircleShape,
                        color = NoorGold,
                        border = BorderStroke(3.dp, NoorGoldBright.copy(alpha = 0.85f)),
                        shadowElevation = 10.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (audio.isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(30.dp),
                                    color = NoorNightBlue,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (audio.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (audio.isPlaying) "Pause" else "Play",
                                    tint = NoorNightBlue,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                    }
                    IconButton(onClick = onNext, modifier = Modifier.testTag("audio_next_btn")) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next Ayah",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    IconButton(onClick = { isFav = !isFav }) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFav) NoorGoldBright else NoorTextLight.copy(alpha = 0.72f)
                        )
                    }
                }

                // Secondary action row: Save, Share, A-B Loop, Sleep Timer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SecondaryPlayerAction(
                        icon = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        label = "Save",
                        onClick = {
                            onToggleBookmark(
                                audio.surahNumber,
                                audio.ayahNumber,
                                loadedAyah?.page ?: surahMeta.startPage,
                                "${surahMeta.englishName} • Ayah ${audio.ayahNumber}"
                            )
                        }
                    )
                    SecondaryPlayerAction(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        onClick = {
                            onShare(
                                "${surahMeta.englishName} ${audio.ayahNumber}",
                                "${loadedAyah?.text.orEmpty()}\n— Recited by ${activeReciter.name}"
                            )
                        }
                    )
                    SecondaryPlayerAction(
                        icon = Icons.Rounded.Repeat,
                        label = if (audio.loopAyah) "Loop ON" else "A-B Loop",
                        onClick = onToggleLoop
                    )
                    SecondaryPlayerAction(
                        icon = Icons.Outlined.NightsStay,
                        label = if (audio.sleepTimerMinutes != null) "${audio.sleepTimerMinutes}m" else "Sleep Timer",
                        onClick = onCycleSleepTimer
                    )
                }
            }

            // Select Reciter header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Reciter",
                        fontFamily = DisplaySerifFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onOpenAllReciters)
                            .padding(6.dp)
                            .testTag("see_all_reciters_btn"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See All (${QuranMetadata.reciters.size})",
                            fontFamily = SansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = NoorGoldBright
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

            items(QuranMetadata.reciters.take(6), key = { "${it.id}_${it.name}" }) { reciter ->
                val selected = reciter.id == audio.reciterId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { onSelectReciter(reciter.id) }
                        .testTag("reciter_row_${reciter.id}"),
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) NoorGold.copy(alpha = 0.14f) else NoorNightBlueCard.copy(alpha = 0.82f),
                    border = BorderStroke(
                        1.dp,
                        if (selected) NoorGold else NoorNightBlueBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(if (selected) NoorGold.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f))
                                .border(1.dp, if (selected) NoorGoldBright else NoorNightBlueBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = reciter.initials,
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (selected) NoorGoldBright else NoorTextLight
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reciter.name,
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${reciter.style} • ${reciter.country}",
                                fontFamily = SansFontFamily,
                                fontSize = 11.sp,
                                color = NoorTextLight.copy(alpha = 0.65f)
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = "Active",
                                tint = NoorGoldBright,
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(end = 6.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = NoorGoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            IconButton(onClick = { onDownloadSurah(reciter.id, audio.surahNumber) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download Surah",
                                    tint = NoorTextLight.copy(alpha = 0.65f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Download for Offline Card with REAL byte progress
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clickable {
                            if (!isDownloadingThis && !isDownloaded) {
                                onDownloadSurah(audio.reciterId, audio.surahNumber)
                            }
                        }
                        .testTag("download_surah_offline_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = NoorNightBlueCard,
                    border = BorderStroke(1.2.dp, if (isDownloaded) NoorSuccessGreen else NoorGold)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDownloaded) NoorSuccessGreen.copy(alpha = 0.2f) else NoorGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDownloaded) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = if (isDownloaded) NoorSuccessGreen else NoorGoldBright
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        isDownloaded -> "Available Offline"
                                        isDownloadingThis -> audio.downloadStatus
                                        else -> "Download for Offline"
                                    },
                                    fontFamily = SansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Surah ${surahMeta.englishName} • ${surahMeta.ayahCount} Ayahs • ${activeReciter.name}",
                                    fontFamily = SansFontFamily,
                                    fontSize = 11.sp,
                                    color = NoorTextLight.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = NoorGoldBright
                            )
                        }
                        if (isDownloadingThis) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { audio.downloadProgress },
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
        }
    }
}

@Composable
private fun AudioOptionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .height(40.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = if (active) NoorGold.copy(alpha = 0.24f) else NoorNightBlueCard.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (active) NoorGoldBright else NoorNightBlueBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) NoorGoldBright else NoorTextLight,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontFamily = SansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                color = if (active) NoorGoldBright else Color.White
            )
        }
    }
}

@Composable
private fun SecondaryPlayerAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = NoorTextLight.copy(alpha = 0.82f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontFamily = SansFontFamily,
            fontSize = 10.5.sp,
            color = NoorTextLight.copy(alpha = 0.7f)
        )
    }
}
