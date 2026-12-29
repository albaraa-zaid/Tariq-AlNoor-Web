package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.QuranMetadata
import com.example.ui.components.HeaderPatternBackground
import com.example.ui.components.PremiumGoldBadge
import com.example.ui.components.formatBytes
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.DisplaySerifFontFamily
import com.example.ui.theme.NoorCream
import com.example.ui.theme.NoorEmerald
import com.example.ui.theme.NoorEmeraldDark
import com.example.ui.theme.NoorGold
import com.example.ui.theme.NoorGoldBright
import com.example.ui.theme.NoorSuccessGreen
import com.example.ui.theme.NoorTextDark
import com.example.ui.theme.NoorTextMuted
import com.example.ui.theme.SansFontFamily
import com.example.viewmodel.NoorUiState

@Composable
fun SettingsScreen(
    state: NoorUiState,
    onBack: () -> Unit,
    onOpenReciters: () -> Unit,
    onEditName: () -> Unit,
    onSetAppearance: (String) -> Unit,
    onSetArabicFont: (String) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetAudioQuality: (Int) -> Unit,
    onSetWifiOnly: (Boolean) -> Unit,
    onSetBiometric: (Boolean) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onClearCaches: () -> Unit,
    onResetProgress: () -> Unit,
    onShareApp: () -> Unit
) {
    val context = LocalContext.current
    val prefs = state.prefs
    val activeReciter = QuranMetadata.reciters.find { it.id == prefs.defaultReciterId } ?: QuranMetadata.reciters.first()
    val downloadedCount = state.audio.downloadedSurahKeys.size
    val totalStorageBytes = state.textCacheBytes + state.audio.totalOfflineBytes

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetNotifications(granted)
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
            // Emerald header matching Settings reference image
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    HeaderPatternBackground(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_btn")) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Settings",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "Quran • Privacy • Downloads",
                                    fontFamily = SansFontFamily,
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(NoorEmeraldDark.copy(alpha = 0.65f))
                                    .border(1.5.dp, NoorGoldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "الله",
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = NoorGoldBright
                                )
                            }
                        }
                    }
                }
            }

            // طريق النور - Tariq AlNoor Premium Banner Card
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(NoorEmerald)
                                    .border(2.dp, NoorGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = NoorGoldBright,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "طريق النور - Tariq AlNoor",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = NoorEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    PremiumGoldBadge()
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.clickable(onClick = onEditName)
                                ) {
                                    Text(
                                        text = prefs.userName,
                                        fontFamily = if (prefs.userName.contains("ط")) AmiriFontFamily else SansFontFamily,
                                        fontSize = 12.sp,
                                        color = NoorTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit name",
                                        tint = NoorEmerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color(0xFFF0E9DC))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Text("Private by design", fontSize = 10.5.sp, color = NoorEmerald, fontWeight = FontWeight.Medium)
                            Text("•", color = NoorGold)
                            Text("Works offline", fontSize = 10.5.sp, color = NoorEmerald, fontWeight = FontWeight.Medium)
                            Text("•", color = NoorGold)
                            Text("No ads • No tracking", fontSize = 10.5.sp, color = NoorEmerald, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // APPEARANCE & READING
            item {
                SettingsSectionHeader("APPEARANCE & READING")
                SettingsCardContainer {
                    SettingsRowClickable(
                        icon = Icons.Rounded.NightsStay,
                        title = "Appearance",
                        subtitle = if (prefs.appearanceMode == "DARK") "Dark Emerald • Adjustable text" else "Light Cream • Adjustable text",
                        trailingText = if (prefs.appearanceMode == "DARK") "Dark" else "Light",
                        onClick = { onSetAppearance(if (prefs.appearanceMode == "DARK") "LIGHT" else "DARK") }
                    )
                    SettingsDivider()
                    SettingsRowClickable(
                        icon = Icons.Rounded.AutoStories,
                        title = "Arabic Font",
                        subtitle = "Uthmani • ${if (prefs.arabicFontName == "AMIRI") "Amiri" else "Classic Naskh"}",
                        trailingText = if (prefs.arabicFontName == "AMIRI") "Amiri" else "Naskh",
                        onClick = { onSetArabicFont(if (prefs.arabicFontName == "AMIRI") "NASKH" else "AMIRI") }
                    )
                    SettingsDivider()
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SettingsIconBadge(Icons.Rounded.TextFields, Color(0xFFEDF6F1), NoorEmerald)
                            Text(
                                text = "Text Size",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = NoorTextDark,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${prefs.arabicFontSizeSp.toInt()} pt",
                                fontFamily = SansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = NoorEmerald
                            )
                        }
                        Slider(
                            value = prefs.arabicFontSizeSp,
                            onValueChange = onSetFontSize,
                            valueRange = 18f..38f,
                            colors = SliderDefaults.colors(
                                thumbColor = NoorGold,
                                activeTrackColor = NoorGold,
                                inactiveTrackColor = Color(0xFFE7DEC9)
                            )
                        )
                    }
                }
            }

            // AUDIO & DOWNLOADS
            item {
                SettingsSectionHeader("AUDIO & DOWNLOADS")
                SettingsCardContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenReciters)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("settings_reciters_row")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SettingsIconBadge(Icons.Rounded.GraphicEq, Color(0xFFE3F4EC), NoorEmerald)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Reciter Downloads",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = NoorTextDark
                                )
                                Text(
                                    text = activeReciter.name,
                                    fontSize = 12.sp,
                                    color = NoorTextMuted
                                )
                            }
                            Text(
                                text = if (downloadedCount > 0) "$downloadedCount saved" else "Manage",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = NoorEmerald
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = NoorTextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (downloadedCount / 114f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                            color = NoorEmerald,
                            trackColor = Color(0xFFE8E2D6),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${formatBytes(state.audio.totalOfflineBytes)} • $downloadedCount / 114 surahs cached",
                            fontSize = 10.5.sp,
                            color = NoorTextMuted
                        )
                    }
                    SettingsDivider()
                    SettingsRowClickable(
                        icon = Icons.Rounded.Download,
                        title = "Offline Downloads",
                        subtitle = "${QuranMetadata.reciters.size} reciters • ${formatBytes(state.audio.totalOfflineBytes)}",
                        trailingText = "Open",
                        onClick = onOpenReciters,
                        iconBg = Color(0xFFFBF1DA),
                        iconTint = NoorGold
                    )
                    SettingsDivider()
                    SettingsRowClickable(
                        icon = Icons.Rounded.VolumeUp,
                        title = "Playback & Audio Quality",
                        subtitle = "Streaming • ${prefs.audioQualityKbps} kbps MP3",
                        trailingText = "${prefs.audioQualityKbps} kbps",
                        onClick = { onSetAudioQuality(if (prefs.audioQualityKbps == 128) 64 else 128) }
                    )
                    SettingsDivider()
                    SettingsRowSwitch(
                        icon = Icons.Rounded.Wifi,
                        title = "Download on Wi-Fi Only",
                        subtitle = "Save mobile data",
                        checked = prefs.wifiOnlyDownload,
                        onCheckedChange = onSetWifiOnly
                    )
                }
            }

            // PRIVACY & SECURITY
            item {
                SettingsSectionHeader("PRIVACY & SECURITY")
                SettingsCardContainer {
                    SettingsRowClickable(
                        icon = Icons.Outlined.Shield,
                        title = "Privacy",
                        subtitle = "Your data stays on this device",
                        trailingText = "",
                        onClick = { showPrivacyDialog = true }
                    )
                    SettingsDivider()
                    SettingsRowSwitch(
                        icon = Icons.Outlined.Lock,
                        title = "Security",
                        subtitle = "App lock • Local preferences",
                        checked = prefs.biometricLockEnabled,
                        onCheckedChange = onSetBiometric,
                        iconBg = Color(0xFFFBF1DA),
                        iconTint = NoorGold
                    )
                    SettingsDivider()
                    SettingsRowClickable(
                        icon = Icons.Rounded.Fingerprint,
                        title = "Face ID / Fingerprint",
                        subtitle = "Unlock preference",
                        trailingText = if (prefs.biometricLockEnabled) "Enabled" else "Off",
                        onClick = { onSetBiometric(!prefs.biometricLockEnabled) }
                    )
                    SettingsDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Outlined.Visibility, Color(0xFFE9F4EF), NoorEmerald)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No API Keys Required",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = NoorTextDark
                            )
                            Text(
                                text = "Everything works locally & offline",
                                fontSize = 11.5.sp,
                                color = NoorTextMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFD9F2E6)
                        ) {
                            Text(
                                text = "✓ Secure",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NoorSuccessGreen
                            )
                        }
                    }
                    SettingsDivider()
                    SettingsRowClickable(
                        icon = Icons.Outlined.Storage,
                        title = "Data & Storage",
                        subtitle = "${formatBytes(totalStorageBytes)} used • Tap to manage",
                        trailingText = formatBytes(totalStorageBytes),
                        onClick = { showClearConfirm = true }
                    )
                }
            }

            // Emerald Privacy Promise Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = NoorEmerald,
                    border = BorderStroke(1.dp, NoorGold.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, NoorGoldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Security,
                                    contentDescription = null,
                                    tint = NoorGoldBright
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Your privacy, protected.",
                                    fontFamily = DisplaySerifFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = "No accounts. No API keys. No tracking.\nYour reading stays private — always.",
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Text("No Ads", fontSize = 11.sp, color = NoorGoldBright, fontWeight = FontWeight.Medium)
                            Text("No Tracking", fontSize = 11.sp, color = NoorGoldBright, fontWeight = FontWeight.Medium)
                            Text("No API Keys", fontSize = 11.sp, color = NoorGoldBright, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Notifications, Share, Help
            item {
                SettingsCardContainer {
                    SettingsRowSwitch(
                        icon = Icons.Outlined.Notifications,
                        title = "Notifications",
                        subtitle = "Daily reading reminders",
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) onSetNotifications(true)
                                else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSetNotifications(enable)
                            }
                        }
                    )
                    SettingsDivider()
                    SettingsRowClickable(
                        icon = Icons.Rounded.Share,
                        title = "Share the App",
                        subtitle = "Invite a friend to read",
                        trailingText = "",
                        onClick = onShareApp
                    )
                    SettingsDivider()
                    SettingsRowClickable(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        title = "Help & About",
                        subtitle = "طريق النور - Tariq AlNoor • Version 1.0",
                        trailingText = "",
                        onClick = { showHelpDialog = true }
                    )
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Guarantee", fontFamily = DisplaySerifFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text("All memorization records, bookmarks, streaks, and downloaded Quran audio stay strictly on your device using Android DataStore and internal app storage. No personal data is sent to any cloud server.")
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("About طريق النور - Tariq AlNoor", fontFamily = AmiriFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text("Tariq AlNoor edition.\n• Uthmani script cached offline from TariqAlNoor repository\n• Audio streaming from Islamic Network CDN with 18 reciters\n• Zero fake progress metrics — all counts reflect real user actions.")
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Done") }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Manage Local Storage", fontFamily = DisplaySerifFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text("Currently using ${formatBytes(totalStorageBytes)} of device storage.\n\nChoose whether to clear cached Quran/audio files or reset memorization progress.")
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearCaches()
                    showClearConfirm = false
                }) { Text("Clear Cache") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onResetProgress()
                    showClearConfirm = false
                }) { Text("Reset Progress") }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = SansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.5.sp,
        letterSpacing = 1.2.sp,
        color = NoorTextMuted,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsCardContainer(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE7DEC9)),
        shadowElevation = 2.dp
    ) {
        Column { content() }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        color = Color(0xFFF0E9DC),
        modifier = Modifier.padding(start = 62.dp, end = 14.dp)
    )
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    bg: Color,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SettingsRowClickable(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailingText: String,
    onClick: () -> Unit,
    iconBg: Color = Color(0xFFEDF6F1),
    iconTint: Color = NoorEmerald
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon, iconBg, iconTint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = NoorTextDark)
            Text(text = subtitle, fontSize = 11.5.sp, color = NoorTextMuted)
        }
        if (trailingText.isNotEmpty()) {
            Text(
                text = trailingText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = NoorEmerald,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = NoorTextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsRowSwitch(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconBg: Color = Color(0xFFEDF6F1),
    iconTint: Color = NoorEmerald
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon, iconBg, iconTint)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = NoorTextDark)
            Text(text = subtitle, fontSize = 11.5.sp, color = NoorTextMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = NoorEmerald
            )
        )
    }
}
