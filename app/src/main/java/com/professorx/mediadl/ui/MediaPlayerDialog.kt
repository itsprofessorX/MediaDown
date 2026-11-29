package com.professorx.mediadl.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.os.Build
import android.view.Surface
import android.view.TextureView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.professorx.mediadl.LocalMediaColors
import com.professorx.mediadl.MediaKind
import com.professorx.mediadl.SavedMedia
import com.professorx.mediadl.formatDuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun InbuiltMediaPlayerDialog(
    items: List<SavedMedia>,
    initialIndex: Int = 0,
    onDismiss: () -> Unit
) {
    if (items.isEmpty()) return
    val ctx = LocalContext.current
    val colors = LocalMediaColors.current
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, items.lastIndex)) }
    val item = items[currentIndex]
    val isVideo = item.kind == MediaKind.VIDEO || item.kind == MediaKind.REEL
    val isAudio = item.kind == MediaKind.AUDIO
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var showControls by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            key(item.id) {
                var mediaPlayerRef by remember { mutableStateOf<MediaPlayer?>(null) }
                var isPlaying by remember { mutableStateOf(false) }
                var durationMs by remember { mutableIntStateOf(0) }
                var positionMs by remember { mutableIntStateOf(0) }
                var loadError by remember { mutableStateOf<String?>(null) }
                var seekFeedback by remember { mutableStateOf<String?>(null) }

                DisposableEffect(item.id) {
                    onDispose {
                        runCatching {
                            mediaPlayerRef?.stop()
                            mediaPlayerRef?.release()
                        }
                        mediaPlayerRef = null
                    }
                }

                LaunchedEffect(playbackSpeed, mediaPlayerRef) {
                    val mp = mediaPlayerRef ?: return@LaunchedEffect
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && isVideo) {
                        runCatching { mp.playbackParams = mp.playbackParams.setSpeed(playbackSpeed) }
                    }
                }

                LaunchedEffect(isPlaying, mediaPlayerRef) {
                    while (true) {
                        runCatching {
                            val mp = mediaPlayerRef
                            if (mp != null && mp.isPlaying) {
                                positionMs = mp.currentPosition
                                if (durationMs <= 0 && mp.duration > 0) durationMs = mp.duration
                            }
                        }
                        delay(200)
                    }
                }

                LaunchedEffect(seekFeedback) {
                    if (seekFeedback != null) {
                        delay(700)
                        seekFeedback = null
                    }
                }

                fun initAudioPlayer() {
                    runCatching {
                        val mp = MediaPlayer()
                        val opened = runCatching {
                            ctx.contentResolver.openFileDescriptor(item.uri, "r")?.use { pfd ->
                                mp.setDataSource(pfd.fileDescriptor)
                            } != null
                        }.getOrDefault(false)
                        if (!opened) mp.setDataSource(ctx, item.uri)
                        mp.isLooping = true
                        mp.setOnPreparedListener { prepared ->
                            durationMs = prepared.duration.coerceAtLeast(0)
                            prepared.start()
                            isPlaying = true
                        }
                        mp.setOnErrorListener { _, _, _ ->
                            loadError = "Unable to play this audio file."
                            true
                        }
                        mp.prepareAsync()
                        mediaPlayerRef = mp
                    }.onFailure {
                        loadError = "Unable to open audio file."
                    }
                }

                if (isAudio) {
                    LaunchedEffect(item.id) { initAudioPlayer() }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .pointerInput(isVideo) {
                            detectTapGestures(
                                onTap = { showControls = !showControls },
                                onDoubleTap = { offset ->
                                    val mp = mediaPlayerRef ?: return@detectTapGestures
                                    if (!isVideo && !isAudio) return@detectTapGestures
                                    val delta = if (offset.x < size.width / 2f) -10_000 else 10_000
                                    val target = (mp.currentPosition + delta).coerceIn(0, durationMs.coerceAtLeast(0))
                                    runCatching {
                                        mp.seekTo(target)
                                        positionMs = target
                                        seekFeedback = if (delta < 0) "-10s" else "+10s"
                                    }
                                }
                            )
                        }
                ) {
                    // Media Surface
                    when {
                        loadError != null -> {
                            Column(
                                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(loadError!!, color = colors.textMuted, fontSize = 14.sp)
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = { openSavedMedia(ctx, item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Open in external player")
                                }
                            }
                        }

                        isVideo -> {
                            AndroidView(
                                factory = { context ->
                                    TextureView(context).apply {
                                        val tv = this
                                        surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                            override fun onSurfaceTextureAvailable(st: SurfaceTexture, width: Int, height: Int) {
                                                runCatching {
                                                    val mp = MediaPlayer()
                                                    val opened = runCatching {
                                                        context.contentResolver.openFileDescriptor(item.uri, "r")?.use { pfd ->
                                                            mp.setDataSource(pfd.fileDescriptor)
                                                        } != null
                                                    }.getOrDefault(false)
                                                    if (!opened) mp.setDataSource(context, item.uri)
                                                    mp.setSurface(Surface(st))
                                                    mp.isLooping = true
                                                    mp.setOnVideoSizeChangedListener { _, vw, vh ->
                                                        applyFitCenterTransform(tv, width, height, vw, vh)
                                                    }
                                                    mp.setOnPreparedListener { prepared ->
                                                        durationMs = prepared.duration.coerceAtLeast(0)
                                                        applyFitCenterTransform(tv, width, height, prepared.videoWidth, prepared.videoHeight)
                                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && playbackSpeed != 1f) {
                                                            runCatching { prepared.playbackParams = prepared.playbackParams.setSpeed(playbackSpeed) }
                                                        }
                                                        prepared.start()
                                                        isPlaying = true
                                                    }
                                                    mp.setOnErrorListener { _, _, _ ->
                                                        loadError = "Unable to play this video in-app."
                                                        true
                                                    }
                                                    mp.prepareAsync()
                                                    mediaPlayerRef = mp
                                                }.onFailure {
                                                    loadError = "Unable to open video file."
                                                }
                                            }

                                            override fun onSurfaceTextureSizeChanged(st: SurfaceTexture, width: Int, height: Int) {
                                                mediaPlayerRef?.let { mp ->
                                                    runCatching { applyFitCenterTransform(tv, width, height, mp.videoWidth, mp.videoHeight) }
                                                }
                                            }

                                            override fun onSurfaceTextureDestroyed(st: SurfaceTexture): Boolean {
                                                runCatching {
                                                    mediaPlayerRef?.stop()
                                                    mediaPlayerRef?.release()
                                                }
                                                mediaPlayerRef = null
                                                return true
                                            }

                                            override fun onSurfaceTextureUpdated(st: SurfaceTexture) {}
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        isAudio -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(160.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF141414))
                                    .border(1.dp, Color(0xFF252525), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AudioFile, contentDescription = null, tint = colors.accent, modifier = Modifier.size(70.dp))
                            }
                        }

                        else -> {
                            val bmp by produceState<Bitmap?>(initialValue = null, item.uriString) {
                                value = withContext(Dispatchers.IO) {
                                    runCatching {
                                        ctx.contentResolver.openInputStream(item.uri)?.use { BitmapFactory.decodeStream(it) }
                                    }.getOrNull()
                                }
                            }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp!!.asImageBitmap(),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(12.dp)
                                )
                            } else {
                                Text("Loading image…", color = colors.textMuted, modifier = Modifier.align(Alignment.Center))
                            }
                        }
                    }

                    // Double-tap seek feedback pill
                    if (seekFeedback != null) {
                        Surface(
                            modifier = Modifier.align(Alignment.Center),
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xCC141414),
                            border = BorderStroke(1.dp, Color(0xFF2A2A2A))
                        ) {
                            Text(
                                seekFeedback!!,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Top Overlay Bar
                    AnimatedVisibility(
                        visible = showControls,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.TopCenter)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xB3000000))
                                .statusBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close player", tint = Color.White)
                            }
                            Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                                Text(
                                    item.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = if (items.size > 1) "${item.platform} · ${currentIndex + 1}/${items.size}" else item.platform
                                Text(sub, color = colors.textMuted, fontSize = 11.sp)
                            }
                            if (isVideo) {
                                FilterPill(
                                    text = "${if (playbackSpeed == 1f) "1" else playbackSpeed}x",
                                    selected = playbackSpeed != 1f,
                                    onClick = {
                                        playbackSpeed = when (playbackSpeed) {
                                            1f -> 1.25f
                                            1.25f -> 1.5f
                                            1.5f -> 2f
                                            else -> 1f
                                        }
                                    }
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            IconButton(onClick = { shareSavedMedia(ctx, item) }) {
                                Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White)
                            }
                            IconButton(onClick = { openSavedMedia(ctx, item) }) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = "Open externally", tint = colors.accent)
                            }
                        }
                    }

                    // Bottom Cinema Controls Bar
                    AnimatedVisibility(
                        visible = showControls,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .navigationBarsPadding()
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xD9141414))
                                .border(1.dp, Color(0xFF252525), RoundedCornerShape(22.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            if (isVideo || isAudio) {
                                val maxVal = durationMs.coerceAtLeast(1).toFloat()
                                Slider(
                                    value = positionMs.coerceIn(0, durationMs.coerceAtLeast(1)).toFloat(),
                                    onValueChange = { target ->
                                        positionMs = target.toInt()
                                        runCatching { mediaPlayerRef?.seekTo(positionMs) }
                                    },
                                    valueRange = 0f..maxVal,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.accent,
                                        activeTrackColor = colors.accent,
                                        inactiveTrackColor = Color(0xFF2D2D32)
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (isVideo || isAudio) formatDuration(positionMs / 1000L) else item.kind.label,
                                    color = Color.White,
                                    fontSize = 12.sp
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (items.size > 1) {
                                        IconButton(
                                            enabled = currentIndex > 0,
                                            onClick = { currentIndex-- }
                                        ) {
                                            Icon(
                                                Icons.Rounded.SkipPrevious,
                                                contentDescription = "Previous",
                                                tint = if (currentIndex > 0) Color.White else colors.textMuted
                                            )
                                        }
                                    }

                                    if (isVideo || isAudio) {
                                        IconButton(onClick = {
                                            val mp = mediaPlayerRef ?: return@IconButton
                                            val target = (mp.currentPosition - 10_000).coerceAtLeast(0)
                                            runCatching { mp.seekTo(target); positionMs = target }
                                        }) {
                                            Icon(Icons.Rounded.Replay10, contentDescription = "Back 10s", tint = Color.White)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(colors.accent)
                                                .elasticClickable {
                                                    val mp = mediaPlayerRef ?: return@elasticClickable
                                                    runCatching {
                                                        if (mp.isPlaying) {
                                                            mp.pause()
                                                            isPlaying = false
                                                        } else {
                                                            mp.start()
                                                            isPlaying = true
                                                        }
                                                    }
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = if (isPlaying) "Pause" else "Play",
                                                tint = Color.White,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }

                                        IconButton(onClick = {
                                            val mp = mediaPlayerRef ?: return@IconButton
                                            val target = (mp.currentPosition + 10_000).coerceAtMost(durationMs.coerceAtLeast(0))
                                            runCatching { mp.seekTo(target); positionMs = target }
                                        }) {
                                            Icon(Icons.Rounded.Forward10, contentDescription = "Forward 10s", tint = Color.White)
                                        }
                                    }

                                    if (items.size > 1) {
                                        IconButton(
                                            enabled = currentIndex < items.lastIndex,
                                            onClick = { currentIndex++ }
                                        ) {
                                            Icon(
                                                Icons.Rounded.SkipNext,
                                                contentDescription = "Next",
                                                tint = if (currentIndex < items.lastIndex) Color.White else colors.textMuted
                                            )
                                        }
                                    }
                                }

                                Text(
                                    if (isVideo || isAudio) formatDuration(durationMs / 1000L) else "",
                                    color = colors.textMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun applyFitCenterTransform(view: TextureView, viewWidth: Int, viewHeight: Int, videoWidth: Int, videoHeight: Int) {
    if (viewWidth <= 0 || viewHeight <= 0 || videoWidth <= 0 || videoHeight <= 0) return
    val viewAspect = viewWidth.toFloat() / viewHeight.toFloat()
    val videoAspect = videoWidth.toFloat() / videoHeight.toFloat()
    val scaleX: Float
    val scaleY: Float
    if (videoAspect > viewAspect) {
        scaleX = 1f
        scaleY = viewAspect / videoAspect
    } else {
        scaleX = videoAspect / viewAspect
        scaleY = 1f
    }
    val matrix = Matrix().apply {
        setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
    }
    view.setTransform(matrix)
}
