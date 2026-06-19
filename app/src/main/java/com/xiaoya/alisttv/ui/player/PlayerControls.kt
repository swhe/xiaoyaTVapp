package com.xiaoya.alisttv.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Forward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.IconButton
import androidx.tv.material3.Text
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun PlayerControls(
    player: ExoPlayer,
    title: String,
    onBack: () -> Unit
) {
    var isVisible by remember { mutableStateOf(true) }
    val playPauseFocus = remember { FocusRequester() }

    // 5 秒无操作后自动隐藏
    LaunchedEffect(isVisible) {
        if (isVisible) {
            delay(5000)
            isVisible = false
        }
    }

    // 监听 Player 状态自动隐藏
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                isVisible = true
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    // 第一次显示时聚焦到播放按钮
    LaunchedEffect(Unit) {
        try {
            playPauseFocus.requestFocus()
        } catch (_: Exception) {
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = if (isVisible) 0.4f else 0f))
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) {
                    isVisible = true
                    when (event.key) {
                        Key.MediaPlay, Key.MediaPause -> {
                            player.playWhenReady = !player.playWhenReady
                            true
                        }
                        Key.MediaFastForward -> {
                            player.seekTo((player.currentPosition + 10_000).coerceAtMost(player.duration))
                            true
                        }
                        Key.MediaRewind -> {
                            player.seekTo((player.currentPosition - 10_000).coerceAtLeast(0L))
                            true
                        }
                        Key.Back -> {
                            onBack()
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 顶部：标题和返回
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                        Box(modifier = Modifier.size(8.dp))
                        Text("返回")
                    }
                    Box(modifier = Modifier.size(16.dp))
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // 底部：进度条和控制按钮
                Column {
                    ProgressBar(player = player)
                    Box(modifier = Modifier.size(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            player.seekTo((player.currentPosition - 10_000).coerceAtLeast(0L))
                            isVisible = true
                        }) {
                            Icon(
                                Icons.Default.Replay,
                                contentDescription = "快退 10 秒",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        Box(modifier = Modifier.size(24.dp))
                        IconButton(
                            onClick = {
                                player.playWhenReady = !player.playWhenReady
                                isVisible = true
                            },
                            modifier = Modifier
                                .size(72.dp)
                                .focusRequester(playPauseFocus)
                        ) {
                            Icon(
                                imageVector = if (player.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (player.isPlaying) "暂停" else "播放",
                                tint = Color.White,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                        Box(modifier = Modifier.size(24.dp))
                        IconButton(onClick = {
                            player.seekTo((player.currentPosition + 10_000).coerceAtMost(player.duration))
                            isVisible = true
                        }) {
                            Icon(
                                Icons.Default.Forward,
                                contentDescription = "快进 10 秒",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressBar(player: ExoPlayer) {
    var currentPosition by remember { mutableFloatStateOf(0f) }
    var duration by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(player) {
        while (true) {
            currentPosition = player.currentPosition.toFloat()
            duration = player.duration.takeIf { it > 0 }?.toFloat() ?: 1f
            delay(500)
        }
    }

    Column {
        Slider(
            value = currentPosition,
            onValueChange = { newValue ->
                currentPosition = newValue
            },
            onValueChangeFinished = {
                player.seekTo(currentPosition.toLong())
            },
            valueRange = 0f..duration,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color(0xFF6B5BFF),
                inactiveTrackColor = Color(0x66FFFFFF)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTime(currentPosition.toLong()),
                color = Color.White,
                fontSize = 14.sp
            )
            Text(
                text = formatTime(duration.toLong()),
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    if (ms <= 0) return "00:00"
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
    }
}
