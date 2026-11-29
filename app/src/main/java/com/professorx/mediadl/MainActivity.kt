package com.professorx.mediadl

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.professorx.mediadl.ui.CelebrationBanner
import com.professorx.mediadl.ui.OnboardingDialog
import com.professorx.mediadl.ui.DownloadsScreen
import com.professorx.mediadl.ui.HomeScreen
import com.professorx.mediadl.ui.LibraryScreen
import com.professorx.mediadl.ui.SettingsScreen
import com.professorx.mediadl.ui.SettingsSheet
import com.professorx.mediadl.ui.elasticClickable
import com.professorx.mediadl.ui.elasticSpring

class MainActivity : ComponentActivity() {
    private val vm: DlViewModel by lazy { (application as App).dl }
    private val notifPerm = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            notifPerm.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
        handleIncomingIntent(intent)
        setContent {
            MediaDownTheme(prefs = vm.prefs) {
                MediaDownApp(vm = vm)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(i: Intent?) {
        if (i == null) return
        if (i.action == Intent.ACTION_SEND) {
            i.getStringExtra(Intent.EXTRA_TEXT)?.let { vm.onShared(it) }
            return
        }
        val retryUrl = i.getStringExtra(Notifier.EXTRA_RETRY_URL)
        if (!retryUrl.isNullOrBlank()) {
            vm.enqueueUrl(retryUrl)
            vm.activeTab = NavTab.DOWNLOADS
            return
        }
    }
}

@Composable
fun MediaDownApp(vm: DlViewModel) {
    val ctx = LocalContext.current
    val colors = LocalMediaColors.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var settingsSheet by remember { mutableStateOf(SettingsSheet.NONE) }
    var inSettingsSubPage by remember { mutableStateOf(false) }

    val cookiePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
        u?.let { vm.importCookies(it) }
    }
    val igLogin = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        vm.refreshCookies()
        if (vm.igLoggedIn && vm.url.isNotBlank()) {
            vm.previewLink(vm.url)
        }
    }

    BackHandler(enabled = vm.activeTab != NavTab.HOME && !inSettingsSubPage) {
        settingsSheet = SettingsSheet.NONE
        vm.activeTab = NavTab.HOME
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val clip = cm?.primaryClip?.getItemAt(0)?.coerceToText(ctx)?.toString()
                vm.checkClipboard(clip)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activeQueueCount = vm.tasks.count {
        it.status == DownloadStatus.DOWNLOADING || it.status == DownloadStatus.QUEUED || it.status == DownloadStatus.CONVERTING
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding(),
        containerColor = colors.background,
        bottomBar = {
            if (!inSettingsSubPage) FloatingPillBottomBar(
                activeTab = vm.activeTab,
                activeQueueCount = activeQueueCount,
                onSelect = { tab ->
                    settingsSheet = SettingsSheet.NONE
                    inSettingsSubPage = false
                    vm.activeTab = tab
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedContent(
                targetState = vm.activeTab,
                transitionSpec = {
                    (fadeIn(elasticSpring()) + scaleIn(initialScale = 0.96f, animationSpec = elasticSpring()))
                        .togetherWith(fadeOut(spring(stiffness = Spring.StiffnessMedium)))
                },
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    NavTab.HOME -> HomeScreen(
                        vm = vm,
                        onOpenInstagramLogin = { igLogin.launch(Intent(ctx, IgLoginActivity::class.java)) },
                        onOpenNotifications = {
                            settingsSheet = SettingsSheet.NOTIFICATIONS
                            vm.activeTab = NavTab.SETTINGS
                        }
                    )
                    NavTab.DOWNLOADS -> DownloadsScreen(vm = vm)
                    NavTab.LIBRARY -> LibraryScreen(vm = vm)
                    NavTab.SETTINGS -> SettingsScreen(
                        vm = vm,
                        initialSheet = settingsSheet,
                        onSubPageChanged = { inSettingsSubPage = it },
                        onOpenInstagramLogin = { igLogin.launch(Intent(ctx, IgLoginActivity::class.java)) },
                        onPickCookiesFile = { cookiePicker.launch(arrayOf("text/*", "application/octet-stream")) }
                    )
                }
            }

            if (!vm.prefs.onboardingDone) {
                OnboardingDialog(onComplete = { vm.completeOnboarding() })
            }

            CelebrationBanner(
                title = vm.celebrationTitle,
                reducedMotion = vm.prefs.reducedMotion,
                onDismiss = { vm.celebrationTitle = null }
            )
        }
    }
}

@Composable
private fun FloatingPillBottomBar(
    activeTab: NavTab,
    activeQueueCount: Int,
    onSelect: (NavTab) -> Unit
) {
    val colors = LocalMediaColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .border(1.dp, colors.border, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            color = colors.surface.copy(alpha = 0.96f),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.06f else 1f,
                        animationSpec = elasticSpring(),
                        label = "navPillScale"
                    )
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) colors.surfaceElevated else colors.surface.copy(alpha = 0f),
                        animationSpec = elasticSpring(),
                        label = "navPillBg"
                    )
                    val tint by animateColorAsState(
                        targetValue = if (selected) colors.accent else colors.textMuted,
                        animationSpec = elasticSpring(),
                        label = "navPillTint"
                    )
                    val icon = when (tab) {
                        NavTab.HOME -> Icons.Rounded.Home
                        NavTab.DOWNLOADS -> Icons.Rounded.Download
                        NavTab.LIBRARY -> Icons.Rounded.PhotoLibrary
                        NavTab.SETTINGS -> Icons.Rounded.Settings
                    }

                    Row(
                        modifier = Modifier
                            .scale(scale)
                            .clip(RoundedCornerShape(24.dp))
                            .background(bgColor)
                            .elasticClickable { onSelect(tab) }
                            .padding(horizontal = if (selected) 14.dp else 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (tab == NavTab.DOWNLOADS && activeQueueCount > 0) {
                            BadgedBox(badge = {
                                Badge(containerColor = colors.accent) {
                                    Text("$activeQueueCount", fontSize = 9.sp)
                                }
                            }) {
                                Icon(icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(20.dp))
                            }
                        } else {
                            Icon(icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(20.dp))
                        }
                        if (selected) {
                            Spacer(Modifier.width(6.dp))
                            Text(tab.label, color = tint, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
