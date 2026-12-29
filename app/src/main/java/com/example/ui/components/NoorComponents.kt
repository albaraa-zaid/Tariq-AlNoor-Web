package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldBright
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorGoldLight
import com.example.ui.theme.NoorNightBlue
import com.example.ui.theme.NoorTextLight
import com.example.ui.theme.NoorTextMuted
import com.example.ui.theme.SansFontFamily
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class MainNavTab(
    val route: String,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    QURAN("browse", "Quran", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    AUDIO("audio", "Audio", Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq),
    JOURNEY("journey", "Journey", Icons.Rounded.Explore, Icons.Outlined.Explore),
    PROGRESS("progress", "Progress", Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

@Composable
fun HeaderPatternBackground(
    modifier: Modifier = Modifier,
    overlayAlpha: Float = 0.25f
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_header_pattern)
    } else null
    Box(modifier = modifier.background(NoorEmeraldDark)) {
        AsyncImage(
            model = R.drawable.img_header_pattern,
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
                            NoorEmeraldDark.copy(alpha = overlayAlpha),
                            NoorEmerald.copy(alpha = overlayAlpha + 0.15f)
                        )
                    )
                )
        )
    }
}

@Composable
fun PremiumGoldBadge(
    text: String = "Premium",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = NoorGold.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "Premium",
                tint = NoorGoldLight,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = text,
                color = NoorGoldBright,
                fontFamily = SansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }
    }
}

/**
 * Ornate 8-point geometric Islamic medallion for Surah numbers.
 */
@Composable
fun GoldCircularNumber(
    number: Int,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    darkStyle: Boolean = false
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outerR = this.size.minDimension / 2f * 0.94f
            val innerR = outerR * 0.78f
            val path = Path()
            val points = 16
            for (i in 0 until points) {
                val angle = (i * 2.0 * PI / points) - PI / 2
                val r = if (i % 2 == 0) outerR else innerR
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(
                path = path,
                color = if (darkStyle) NoorGold.copy(alpha = 0.16f) else Color(0xFFF9F1DC)
            )
            drawPath(
                path = path,
                color = NoorGold,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawCircle(
                color = NoorGold.copy(alpha = 0.55f),
                radius = innerR * 0.86f,
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
        Text(
            text = number.toString(),
            fontFamily = SansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.30f).sp,
            color = if (darkStyle) NoorGoldBright else NoorEmerald
        )
    }
}

@Composable
fun OrnateAyahMarker(
    ayahNumber: Int,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
    textColor: Color = NoorEmerald
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f * 0.88f
            drawCircle(color = NoorGold.copy(alpha = 0.16f), radius = r)
            drawCircle(
                color = NoorGold,
                radius = r,
                style = Stroke(width = 1.3.dp.toPx())
            )
            drawCircle(
                color = NoorGold.copy(alpha = 0.5f),
                radius = r * 0.72f,
                style = Stroke(width = 0.8.dp.toPx())
            )
        }
        Text(
            text = ayahNumber.toString(),
            fontFamily = SansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
fun CircularProgressGauge(
    progress: Float,
    centerTitle: String,
    centerSubtitle: String,
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    strokeWidth: Dp = 9.dp,
    trackColor: Color = Color.White.copy(alpha = 0.15f),
    startColor: Color = NoorEmeraldBright,
    endColor: Color = NoorGold,
    titleColor: Color = NoorTextLight,
    subtitleColor: Color = NoorTextLight.copy(alpha = 0.75f)
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f),
        label = "gauge_progress"
    )
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sw = strokeWidth.toPx()
            val inset = sw / 2f
            val arcSize = Size(this.size.width - sw, this.size.height - sw)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = sw, cap = StrokeCap.Round)
            )
            if (animated > 0.002f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(startColor, endColor, startColor)),
                    startAngle = -90f,
                    sweepAngle = animated * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = sw, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerTitle,
                fontFamily = SansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.21f).sp,
                color = titleColor
            )
            if (centerSubtitle.isNotBlank()) {
                Text(
                    text = centerSubtitle,
                    fontFamily = SansFontFamily,
                    fontSize = (size.value * 0.095f).sp,
                    color = subtitleColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun AudioWaveformVisualizer(
    progress: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 36,
    activeColor: Color = NoorGoldBright,
    inactiveColor: Color = Color.White.copy(alpha = 0.26f)
) {
    Canvas(modifier = modifier) {
        val totalW = this.size.width
        val totalH = this.size.height
        val step = totalW / barCount
        val barW = (step * 0.45f).coerceAtLeast(2.dp.toPx())
        for (i in 0 until barCount) {
            val norm = i.toFloat() / barCount.toFloat()
            val envelope = sin(norm * PI).toFloat()
            val wave = (0.28f + 0.72f * abs(sin(i * 0.85f + if (isPlaying) 0.5f else 0f))) * envelope
            val h = (wave * totalH).coerceAtLeast(totalH * 0.14f)
            val x = i * step + (step - barW) / 2f
            val y = (totalH - h) / 2f
            val color = if (norm <= progress.coerceIn(0f, 1f)) activeColor else inactiveColor
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(barW, h),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
        }
        // Scrubber dot
        val dotX = (progress.coerceIn(0f, 1f) * totalW).coerceIn(6.dp.toPx(), totalW - 6.dp.toPx())
        drawCircle(
            color = NoorGold.copy(alpha = 0.35f),
            radius = 9.dp.toPx(),
            center = Offset(dotX, totalH / 2f)
        )
        drawCircle(
            color = Color.White,
            radius = 4.5.dp.toPx(),
            center = Offset(dotX, totalH / 2f)
        )
    }
}

@Composable
fun EmptyMemorizationCard(
    onStartClick: () -> Unit,
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (darkTheme) NoorEmerald.copy(alpha = 0.55f) else Color.White
    val border = if (darkTheme) NoorGold.copy(alpha = 0.45f) else NoorGold.copy(alpha = 0.55f)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onStartClick)
            .testTag("empty_memorize_card"),
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = if (darkTheme) 0.dp else 2.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ابدأ أول حفظ لك",
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = if (darkTheme) NoorGoldBright else NoorEmerald
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap any ayah inside the Quran Reader to mark it as memorized and track real progress.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (darkTheme) NoorTextLight.copy(alpha = 0.78f) else NoorTextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (darkTheme) NoorGold else NoorEmerald
            ) {
                Text(
                    text = "Open Al-Fatihah",
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    color = if (darkTheme) NoorEmeraldDark else Color.White,
                    fontFamily = SansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun NoorBottomNavigationBar(
    currentRoute: String,
    onSelect: (MainNavTab) -> Unit,
    darkMode: Boolean,
    nightAudioStyle: Boolean = false
) {
    val containerColor = when {
        nightAudioStyle -> NoorNightBlue.copy(alpha = 0.96f)
        darkMode -> NoorEmeraldDark.copy(alpha = 0.96f)
        else -> Color.White.copy(alpha = 0.98f)
    }
    val topBorder = when {
        nightAudioStyle -> Color.White.copy(alpha = 0.08f)
        darkMode -> NoorGold.copy(alpha = 0.22f)
        else -> Color(0xFFE7DEC9)
    }

    Surface(
        color = containerColor,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(topBorder)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainNavTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route ||
                        (tab == MainNavTab.QURAN && (currentRoute == "reader" || currentRoute == "reading_mode")) ||
                        (tab == MainNavTab.AUDIO && currentRoute == "reciters") ||
                        (tab == MainNavTab.JOURNEY && currentRoute == "achievements")
                    val activeTint = if (darkMode || nightAudioStyle) NoorGoldBright else NoorEmerald
                    val inactiveTint = if (darkMode || nightAudioStyle) {
                        Color.White.copy(alpha = 0.56f)
                    } else {
                        Color(0xFF6B7771)
                    }
                    val pillBg = when {
                        selected && (darkMode || nightAudioStyle) -> NoorGold.copy(alpha = 0.18f)
                        selected -> NoorEmerald.copy(alpha = 0.12f)
                        else -> Color.Transparent
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(tab) }
                            .testTag("nav_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(pillBg)
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                                contentDescription = tab.label,
                                tint = if (selected) activeTint else inactiveTint,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontFamily = SansFontFamily,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 10.sp,
                            color = if (selected) activeTint else inactiveTint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoorNavigationRail(
    currentRoute: String,
    onSelect: (MainNavTab) -> Unit,
    darkMode: Boolean
) {
    NavigationRail(
        containerColor = if (darkMode) NoorEmeraldDark else Color.White,
        contentColor = if (darkMode) NoorGoldBright else NoorEmerald,
        header = {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NoorEmerald)
                    .border(1.5.dp, NoorGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "نور",
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = NoorGoldBright,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    ) {
        MainNavTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.activeIcon else tab.inactiveIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, fontSize = 11.sp, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = if (darkMode) NoorGoldBright else NoorEmerald,
                    selectedTextColor = if (darkMode) NoorGoldBright else NoorEmerald,
                    indicatorColor = if (darkMode) NoorGold.copy(alpha = 0.2f) else NoorEmerald.copy(alpha = 0.12f),
                    unselectedIconColor = if (darkMode) Color.White.copy(alpha = 0.6f) else NoorTextMuted
                )
            )
        }
    }
}

fun formatDurationMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%02d:%02d".format(min, sec)
}

fun formatReadingTime(seconds: Long): String {
    val totalMin = seconds / 60L
    val h = totalMin / 60L
    val m = totalMin % 60L
    return when {
        h > 0 -> "${h}h ${m}m"
        totalMin > 0 -> "${totalMin}m"
        else -> "${seconds}s"
    }
}

fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1_000_000_000L -> String.format("%.2f GB", bytes / 1_000_000_000.0)
        bytes >= 1_000_000L -> String.format("%.1f MB", bytes / 1_000_000.0)
        bytes >= 1_000L -> String.format("%.0f KB", bytes / 1_000.0)
        else -> "0 KB"
    }
}
