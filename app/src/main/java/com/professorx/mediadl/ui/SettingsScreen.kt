package com.professorx.mediadl.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.professorx.mediadl.AccentPreset
import com.professorx.mediadl.AppThemeMode
import com.professorx.mediadl.DlViewModel
import com.professorx.mediadl.LocalMediaColors
import com.professorx.mediadl.OutputFormat
import com.professorx.mediadl.SavedMedia
import com.professorx.mediadl.formatBytes
import com.professorx.mediadl.formatRelativeTime

enum class SettingsSheet(val title: String) {
    NONE("Settings"),
    PERSONALIZATION("Personalization"),
    DOWNLOAD_PREFS("Download Preferences"),
    STORAGE("Storage Dashboard"),
    PRIVACY("Privacy Center"),
    NOTIFICATIONS("Notification Center"),
    WHATS_NEW("What's New & Updates"),
    TOOLBOX_PICKER("Media Toolbox")
}

@Composable
fun SettingsScreen(
    vm: DlViewModel,
    initialSheet: SettingsSheet = SettingsSheet.NONE,
    onSubPageChanged: (Boolean) -> Unit = {},
    onOpenInstagramLogin: () -> Unit,
    onPickCookiesFile: () -> Unit
) {
    val ctx = LocalContext.current
    val colors = LocalMediaColors.current
    var sheet by remember(initialSheet) { mutableStateOf(initialSheet) }
    var toolboxMedia by remember { mutableStateOf<SavedMedia?>(null) }
    var backProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(sheet) {
        onSubPageChanged(sheet != SettingsSheet.NONE)
        if (sheet == SettingsSheet.STORAGE) {
            vm.refreshTempCacheSize()
            vm.verifyGalleryFiles()
        } else if (sheet == SettingsSheet.WHATS_NEW && vm.appUpdate == null) {
            vm.checkAppUpdate(silent = true)
        }
    }

    PredictiveBackHandler(enabled = sheet != SettingsSheet.NONE) { progressFlow ->
        try {
            progressFlow.collect { event ->
                backProgress = event.progress
            }
            sheet = SettingsSheet.NONE
        } finally {
            backProgress = 0f
        }
    }

    AnimatedContent(
        targetState = sheet,
        transitionSpec = {
            if (targetState != SettingsSheet.NONE) {
                (slideInHorizontally(spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)) { it / 3 } + fadeIn())
                    .togetherWith(slideOutHorizontally { -it / 4 } + fadeOut())
            } else {
                (slideInHorizontally(spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow)) { -it / 4 } + fadeIn())
                    .togetherWith(slideOutHorizontally { it / 3 } + fadeOut())
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                if (sheet != SettingsSheet.NONE && backProgress > 0f) {
                    val s = 1f - (backProgress * 0.08f)
                    scaleX = s
                    scaleY = s
                    translationX = backProgress * 48f
                    alpha = 1f - (backProgress * 0.25f)
                }
            },
        label = "settingsNav"
    ) { activeSheet ->
        if (activeSheet == SettingsSheet.NONE) {
            // PixelPlayer-inspired grouped expressive Settings list
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(Modifier.padding(horizontal = 4.dp)) {
                        Text("Settings", color = colors.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("MediaDown 2.0 · ${vm.engine}", color = colors.textMuted, fontSize = 13.sp)
                    }
                }

                // Group 1: Look & Downloads
                item {
                    SettingsGroupContainer(label = "Appearance & Downloads") {
                        GroupedSettingsRow(
                            icon = Icons.Rounded.Palette,
                            title = "Personalization",
                            subtitle = "${vm.prefs.themeMode.label} · ${vm.prefs.accentPreset.label}",
                            onClick = { sheet = SettingsSheet.PERSONALIZATION }
                        )
                        GroupDivider()
                        GroupedSettingsRow(
                            icon = Icons.Rounded.Tune,
                            title = "Download Preferences",
                            subtitle = "Default ${vm.prefs.defaultQuality} ${vm.prefs.defaultFormat.label} · Smart naming ${if (vm.prefs.smartFileNaming) "ON" else "OFF"}",
                            onClick = { sheet = SettingsSheet.DOWNLOAD_PREFS }
                        )
                    }
                }

                // Group 2: Tools & Storage
                item {
                    val summary = vm.storageSummary()
                    SettingsGroupContainer(label = "Media & Storage") {
                        GroupedSettingsRow(
                            icon = Icons.Rounded.Storage,
                            title = "Storage Dashboard",
                            subtitle = "${summary.totalFiles} files · ${formatBytes(summary.totalBytes)} used",
                            onClick = { sheet = SettingsSheet.STORAGE }
                        )
                        GroupDivider()
                        GroupedSettingsRow(
                            icon = Icons.Rounded.Build,
                            title = "Media Toolbox",
                            subtitle = "Extract audio, convert, trim, compress & thumbnails",
                            onClick = { sheet = SettingsSheet.TOOLBOX_PICKER }
                        )
                    }
                }

                // Group 3: Privacy & Alerts
                item {
                    SettingsGroupContainer(label = "Privacy & Notifications") {
                        GroupedSettingsRow(
                            icon = Icons.Rounded.Notifications,
                            title = "Notification Center",
                            subtitle = "${vm.notifications.size} recent alerts & preferences",
                            onClick = { sheet = SettingsSheet.NOTIFICATIONS }
                        )
                        GroupDivider()
                        GroupedSettingsRow(
                            icon = Icons.Rounded.Security,
                            title = "Privacy Center",
                            subtitle = if (vm.igLoggedIn) "Instagram connected (private & stories)" else "Optional cookies (private posts & stories only)",
                            onClick = { sheet = SettingsSheet.PRIVACY }
                        )
                    }
                }

                // Group 4: Updates & About
                item {
                    SettingsGroupContainer(label = "Updates & About") {
                        GroupedSettingsRow(
                            icon = Icons.Rounded.NewReleases,
                            title = "What's New & Updates",
                            subtitle = vm.appUpdate?.takeIf { it.isUpdateAvailable }?.let { "Update available: ${it.latestTag}!" } ?: "v2.0 · Engine ${vm.engineVersion}",
                            onClick = { sheet = SettingsSheet.WHATS_NEW }
                        )
                    }
                }

                // Developer Credit Card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.border, RoundedCornerShape(22.dp))
                            .elasticClickable {
                                runCatching {
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/itsprofessorX/MediaDown")))
                                }
                            }
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Built with ❤️ by ProfessorX", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.height(2.dp))
                        Text("github.com/itsprofessorX/MediaDown", color = colors.accent, fontSize = 12.sp)
                    }
                }
            }
        } else {
            // Dedicated Full Sub-Page with Back TopBar
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { sheet = SettingsSheet.NONE }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(activeSheet.title, color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (activeSheet) {
                        SettingsSheet.PERSONALIZATION -> {
                            item {
                                SurfaceCard {
                                    Text("Theme Mode", color = colors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AppThemeMode.entries.forEach { mode ->
                                            FilterPill(mode.label, vm.prefs.themeMode == mode, {
                                                vm.updatePreferences { it.copy(themeMode = mode) }
                                            })
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Text("Accent Color", color = colors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        AccentPreset.entries.forEach { preset ->
                                            val selected = vm.prefs.accentPreset == preset && !vm.prefs.dynamicColor
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(preset.color)
                                                    .border(if (selected) 3.dp else 0.dp, colors.textPrimary, CircleShape)
                                                    .elasticClickable {
                                                        vm.updatePreferences { it.copy(accentPreset = preset, dynamicColor = false) }
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                SurfaceCard {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        ToggleRow("Dynamic Android colors", vm.prefs.dynamicColor) { v ->
                                            vm.updatePreferences { it.copy(dynamicColor = v) }
                                        }
                                    }
                                    ToggleRow("Haptic feedback", vm.prefs.hapticsEnabled) { v ->
                                        vm.updatePreferences { it.copy(hapticsEnabled = v) }
                                    }
                                    ToggleRow("Reduced motion", vm.prefs.reducedMotion) { v ->
                                        vm.updatePreferences { it.copy(reducedMotion = v) }
                                    }
                                    ToggleRow("Larger text size", vm.prefs.largeTextScale) { v ->
                                        vm.updatePreferences { it.copy(largeTextScale = v) }
                                    }
                                }
                            }
                        }

                        SettingsSheet.DOWNLOAD_PREFS -> {
                            item {
                                SurfaceCard {
                                    Text("Default Quality", color = colors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("Original", "1080p", "720p", "480p", "360p").forEach { q ->
                                            FilterPill(q, vm.prefs.defaultQuality == q, {
                                                vm.updatePreferences { it.copy(defaultQuality = q) }
                                            })
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Text("Default Format", color = colors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf(OutputFormat.MP4, OutputFormat.WEBM, OutputFormat.MP3, OutputFormat.M4A).forEach { fmt ->
                                            FilterPill(fmt.label, vm.prefs.defaultFormat == fmt, {
                                                vm.updatePreferences { it.copy(defaultFormat = fmt) }
                                            })
                                        }
                                    }
                                }
                            }
                            item {
                                SurfaceCard {
                                    ToggleRow("Smart file naming", vm.prefs.smartFileNaming) { v ->
                                        vm.updatePreferences { it.copy(smartFileNaming = v) }
                                    }
                                    ToggleRow("Crop album art to 1:1 square", vm.prefs.cropAlbumArtSquare) { v ->
                                        vm.updatePreferences { it.copy(cropAlbumArtSquare = v) }
                                    }
                                    ToggleRow("Auto-download on Share", vm.prefs.autoShare) { v ->
                                        vm.updatePreferences { it.copy(autoShare = v) }
                                    }
                                    ToggleRow("Clipboard link suggestion", vm.prefs.clipboardDetectEnabled) { v ->
                                        vm.updatePreferences { it.copy(clipboardDetectEnabled = v) }
                                    }
                                }
                            }
                        }

                        SettingsSheet.STORAGE -> {
                            item {
                                val s = vm.storageSummary()
                                SurfaceCard {
                                    Text("Total: ${s.totalFiles} files · ${formatBytes(s.totalBytes)}", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(10.dp))
                                    Text("Photos: ${s.photoCount} (${formatBytes(s.photoBytes)})", color = colors.textMuted, fontSize = 13.sp)
                                    Text("Videos: ${s.videoCount} (${formatBytes(s.videoBytes)})", color = colors.textMuted, fontSize = 13.sp)
                                    Text("Audio: ${s.audioCount} (${formatBytes(s.audioBytes)})", color = colors.textMuted, fontSize = 13.sp)
                                    Text("Temporary cache: ${formatBytes(s.tempCacheBytes)}", color = colors.textMuted, fontSize = 13.sp)
                                    if (s.missingCount > 0) {
                                        Spacer(Modifier.height(8.dp))
                                        Text("Suggestion: ${s.missingCount} missing gallery entries can be cleaned up in Library.", color = colors.warning, fontSize = 12.sp)
                                    }
                                    if (s.tempCacheBytes > 0L) {
                                        Spacer(Modifier.height(12.dp))
                                        OutlinedButton(onClick = { vm.clearTempCache() }, shape = RoundedCornerShape(14.dp)) {
                                            Text("Clear temporary files (${formatBytes(s.tempCacheBytes)})", color = colors.accent)
                                        }
                                    }
                                }
                            }
                        }

                        SettingsSheet.TOOLBOX_PICKER -> {
                            item {
                                if (vm.history.isEmpty()) {
                                    SurfaceCard {
                                        Text("Download a video or audio file first to use Media Toolbox.", color = colors.textMuted, fontSize = 13.sp)
                                    }
                                } else {
                                    SurfaceCard {
                                        Text("Select a file to edit", color = colors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.height(10.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            vm.history.take(15).forEach { item ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(colors.surfaceElevated)
                                                        .elasticClickable { toolboxMedia = item }
                                                        .padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(item.name, color = colors.textPrimary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(item.kind.label, color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SettingsSheet.NOTIFICATIONS -> {
                            item {
                                SurfaceCard {
                                    ToggleRow("Download completion", vm.prefs.notifyComplete) { v ->
                                        vm.updatePreferences { it.copy(notifyComplete = v) }
                                    }
                                    ToggleRow("Failure & retry alerts", vm.prefs.notifyFailure) { v ->
                                        vm.updatePreferences { it.copy(notifyFailure = v) }
                                    }
                                    ToggleRow("Progress notifications", vm.prefs.notifyProgress) { v ->
                                        vm.updatePreferences { it.copy(notifyProgress = v) }
                                    }
                                }
                            }
                            item {
                                SurfaceCard {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("Recent Alerts", color = colors.textPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                        if (vm.notifications.isNotEmpty()) {
                                            OutlinedButton(onClick = { vm.clearNotifications() }, shape = RoundedCornerShape(10.dp)) {
                                                Text("Clear", color = colors.textMuted, fontSize = 12.sp)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    if (vm.notifications.isEmpty()) {
                                        Text("No recent notifications.", color = colors.textMuted, fontSize = 12.sp)
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            vm.notifications.take(10).forEach { n ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(colors.surfaceElevated)
                                                        .padding(10.dp)
                                                ) {
                                                    Text(n.title, color = if (n.isError) colors.error else colors.good, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    Text(n.message, color = colors.textPrimary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                                    Text(formatRelativeTime(n.timestamp), color = colors.textMuted, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SettingsSheet.PRIVACY -> {
                            item {
                                SurfaceCard {
                                    ToggleRow("Save local download history", vm.prefs.saveHistoryEnabled) { v ->
                                        vm.updatePreferences { it.copy(saveHistoryEnabled = v) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Permissions: Internet (downloads), Notifications (progress), Foreground Service (background downloads).",
                                        color = colors.textMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            item {
                                SurfaceCard {
                                    Text("Instagram Session (Optional)", color = colors.textMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(10.dp))
                                    OutlinedButton(onClick = onOpenInstagramLogin, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                        Text(if (vm.igLoggedIn) "Reconnect Instagram" else "Connect Instagram", color = colors.textPrimary)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = onPickCookiesFile, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                        Text("Import cookies.txt", color = colors.textPrimary)
                                    }
                                    if (vm.hasCookies) {
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(onClick = { vm.removeCookies() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                            Text("Clear login session & cookies", color = colors.error)
                                        }
                                    }
                                }
                            }
                            item {
                                SurfaceCard {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        OutlinedButton(
                                            onClick = {
                                                val json = vm.exportHistoryJson()
                                                val send = Intent(Intent.ACTION_SEND).setType("application/json")
                                                    .putExtra(Intent.EXTRA_TEXT, json)
                                                ctx.startActivity(Intent.createChooser(send, "Export MediaDown History"))
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp)
                                        ) { Text("Export JSON", color = colors.textPrimary, fontSize = 12.sp) }
                                        OutlinedButton(
                                            onClick = { vm.clearHistory() },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp)
                                        ) { Text("Clear history", color = colors.error, fontSize = 12.sp) }
                                    }
                                }
                            }
                        }

                        SettingsSheet.WHATS_NEW -> {
                            item {
                                val upd = vm.appUpdate
                                if (upd != null && upd.isUpdateAvailable) {
                                    SurfaceCard {
                                        Text("New App Update: ${upd.title}", color = colors.good, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                        if (upd.notes.isNotBlank()) {
                                            Spacer(Modifier.height(6.dp))
                                            Text(upd.notes, color = colors.textMuted, fontSize = 12.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Button(
                                            onClick = {
                                                runCatching {
                                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(upd.apkDownloadUrl)))
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.good, contentColor = Color.Black)
                                        ) { Text("Download Update (${upd.latestTag})", fontWeight = FontWeight.SemiBold) }
                                    }
                                } else if (!vm.appUpdateMessage.isNullOrBlank()) {
                                    SurfaceCard {
                                        Text(vm.appUpdateMessage!!, color = colors.good, fontSize = 13.sp)
                                    }
                                }
                            }
                            item {
                                SurfaceCard {
                                    Text("Developer: ProfessorX (@itsprofessorX)", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Engine: ${vm.engineVersion} (${vm.engine})", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.height(10.dp))
                                    Text("• PixelPlayer-inspired grouped Settings & full sub-pages", color = colors.textPrimary, fontSize = 12.sp)
                                    Text("• Predictive Back interactive swipe animations", color = colors.textPrimary, fontSize = 12.sp)
                                    Text("• 3-Card full-screen Welcome Guide & In-App GitHub Update Checker", color = colors.textPrimary, fontSize = 12.sp)
                                    Text("• Floating Pill Bar, Smart Link Preview & Carousel Picker", color = colors.textPrimary, fontSize = 12.sp)
                                    Text("• Multi-Download Queue, Media Library & Inbuilt Cinema Player", color = colors.textPrimary, fontSize = 12.sp)
                                }
                            }
                            item {
                                SurfaceCard {
                                    Button(
                                        enabled = !vm.isCheckingAppUpdate,
                                        onClick = { vm.checkAppUpdate(silent = false) },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = colors.onAccent)
                                    ) { Text(if (vm.isCheckingAppUpdate) "Checking GitHub…" else "Check for app update") }
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = { vm.forceUpdate() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                                        Text("Update download engine", color = colors.textPrimary)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            sheet = SettingsSheet.NONE
                                            vm.replayOnboarding()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    ) { Text("Replay welcome guide", color = colors.textPrimary) }
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/itsprofessorX/MediaDown/issues")))
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Icon(Icons.Rounded.BugReport, contentDescription = null, modifier = Modifier.size(16.dp), tint = colors.textPrimary)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Report a problem", color = colors.textPrimary)
                                    }
                                }
                            }
                        }

                        SettingsSheet.NONE -> {}
                    }
                }
            }
        }
    }

    toolboxMedia?.let { item ->
        MediaToolboxDialog(
            item = item,
            busy = vm.toolboxBusy,
            message = vm.toolboxMessage,
            onDismiss = {
                vm.toolboxMessage = null
                toolboxMedia = null
            },
            onRun = { action, ext, start, end, crf ->
                vm.runToolbox(item, action, ext, start, end, crf)
            }
        )
    }
}

@Composable
private fun SettingsGroupContainer(
    label: String,
    content: @Composable () -> Unit
) {
    val colors = LocalMediaColors.current
    Column {
        Text(
            label,
            color = colors.accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .border(1.dp, colors.border, RoundedCornerShape(24.dp))
        ) {
            content()
        }
    }
}

@Composable
private fun GroupDivider() {
    val colors = LocalMediaColors.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(colors.border)
    )
}

@Composable
private fun GroupedSettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val colors = LocalMediaColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .elasticClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = colors.textMuted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textMuted)
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = LocalMediaColors.current
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = colors.textPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = colors.accent)
        )
    }
}
