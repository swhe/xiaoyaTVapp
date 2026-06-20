package com.xiaoya.alisttv.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import com.xiaoya.alisttv.data.local.PlayerProgressStorage
import com.xiaoya.alisttv.data.model.FileDetail
import com.xiaoya.alisttv.data.repository.FileRepository
import com.xiaoya.alisttv.util.DevLog
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PlayerUiState {
    data object Loading : PlayerUiState
    /** 找到历史进度，询问用户是否继续 */
    data class Resumable(
        val videoUrl: String,
        val title: String,
        val savedPositionMs: Long,
        val totalDurationMs: Long
    ) : PlayerUiState
    /** 视频准备就绪，开始播放 */
    data class Ready(val videoUrl: String, val title: String) : PlayerUiState
    data class Error(val message: String, val path: String = "") : PlayerUiState
}

@HiltViewModel
class PlayerViewModel @Inject constructor(
    application: Application,
    private val fileRepository: FileRepository,
    private val progressStorage: PlayerProgressStorage,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<PlayerUiState>(PlayerUiState.Loading)
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    val player: ExoPlayer = ExoPlayer.Builder(application)
        .setLoadControl(
            DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    30_000,           // minBufferMs
                    120_000,          // maxBufferMs (2 分钟，应对大文件)
                    2_500,            // bufferForPlaybackMs
                    5_000             // bufferForPlaybackAfterRebufferMs
                )
                .build()
        )
        .build()
        .also { exo ->
            exo.addListener(object : Player.Listener {
                override fun onPlayerError(error: PlaybackException) {
                    android.util.Log.d("AListPlayer", "onPlayerError code=${error.errorCodeName} msg=${error.message} cause=${error.cause?.message}")
                    DevLog.add("ExoPlayer", "err=${error.errorCodeName} msg=${error.message} cause=${error.cause?.message}")
                    _uiState.value = PlayerUiState.Error("播放失败: ${error.errorCodeName}", currentPath)
                }
            })
        }

    private var currentPath: String = savedStateHandle.get<String>("path") ?: ""
    private var currentDetail: FileDetail? = null
    private var progressJob: kotlinx.coroutines.Job? = null

    init {
        if (currentPath.isNotEmpty()) {
            loadVideo(currentPath)
            startProgressSaving()
        } else {
            _uiState.value = PlayerUiState.Error("无效的视频路径")
        }
    }

    /**
     * 加载视频元数据（URL + 字幕），但不开始播放
     */
    private fun loadVideo(path: String) {
        android.util.Log.d("AListPlayer", "loadVideo path=[$path]")
        DevLog.add("Player", "loadVideo path=[$path]")
        _uiState.value = PlayerUiState.Loading
        viewModelScope.launch {
            fileRepository.getFileDetail(path)
                .onSuccess { detail ->
                    if (detail.raw_url.isBlank()) {
                        _uiState.value = PlayerUiState.Error("无法获取播放地址", path)
                        return@onSuccess
                    }
                    android.util.Log.d("AListPlayer", "loadVideo success raw_url len=${detail.raw_url.length}")
                    DevLog.add("Player", "fs/get OK raw_url len=${detail.raw_url.length}")
                    currentDetail = detail
                    val title = path.substringAfterLast('/')

                    // 尝试拿 HLS m3u8 (优先 SD 画质)
                    val videoUrl = fileRepository.getVideoUrl(path).getOrNull()
                        ?: detail.raw_url
                    DevLog.add("Player", "final url len=${videoUrl.length} head=${videoUrl.take(60)}")
                    if (videoUrl.isBlank()) {
                        _uiState.value = PlayerUiState.Error("无法获取播放地址", path)
                        return@onSuccess
                    }

                    val savedPosition = progressStorage.getPosition(path)

                    if (savedPosition <= 10_000L) {
                        // 没有有效历史进度，直接开始
                        prepareAndStart(detail, title, videoUrl, seekToMs = 0L)
                        return@onSuccess
                    }

                    // 有历史进度，先 prepare player 以获取真实 duration
                    val mediaItem = buildMediaItem(videoUrl)
                    player.setMediaItem(mediaItem)
                    player.prepare()
                    player.playWhenReady = false  // 等用户确认

                    val duration = waitForDuration(timeoutMs = 5_000)
                    if (duration <= 0L) {
                        // 无法获取时长，按从头开始
                        player.playWhenReady = true
                        _uiState.value = PlayerUiState.Ready(videoUrl, title)
                        return@onSuccess
                    }

                    if (savedPosition < duration - 5_000L) {
                        // 有效的中间进度，提示用户
                        _uiState.value = PlayerUiState.Resumable(
                            videoUrl = videoUrl,
                            title = title,
                            savedPositionMs = savedPosition,
                            totalDurationMs = duration
                        )
                    } else {
                        // 进度太接近末尾，从头开始
                        player.seekTo(0L)
                        player.playWhenReady = true
                        _uiState.value = PlayerUiState.Ready(videoUrl, title)
                    }
                }
                .onFailure { e ->
                    android.util.Log.d("AListPlayer", "loadVideo failure path=[$path] msg=${e.message}")
                    DevLog.add("Player", "fs/get FAIL msg=${e.message}")
                    _uiState.value = PlayerUiState.Error(e.message ?: "加载失败", path)
                }
        }
    }

    /**
     * 等待 player 拿到有效时长，超时返回 0
     */
    private suspend fun waitForDuration(timeoutMs: Long): Long {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            val d = player.duration
            if (d > 0L) return d
            delay(100)
        }
        return 0L
    }

    /**
     * 准备播放器并开始播放（可指定起始位置）
     */
    private fun prepareAndStart(detail: FileDetail, title: String, videoUrl: String, seekToMs: Long) {
        viewModelScope.launch {
            val mediaItem = buildMediaItem(videoUrl)
            player.setMediaItem(mediaItem)
            player.prepare()
            player.playWhenReady = true
            if (seekToMs > 0L) {
                player.seekTo(seekToMs)
            }
            _uiState.value = PlayerUiState.Ready(videoUrl, title)
        }
    }

    /**
     * 构建 MediaItem（视频 + 字幕）
     */
    private suspend fun buildMediaItem(videoUrl: String): MediaItem {
        val builder = MediaItem.Builder()
            .setUri(videoUrl)

        // 自动加载字幕
        val detail = currentDetail
        if (detail != null) {
            val subtitleConfigs = SubtitleLoader.buildSubtitleConfigs(
                detail = detail,
                videoPath = currentPath,
                getUrl = { subtitlePath ->
                    fileRepository.getVideoUrl(subtitlePath).getOrNull()
                }
            )
            if (subtitleConfigs.isNotEmpty()) {
                builder.setSubtitleConfigurations(subtitleConfigs)
            }
        }
        return builder.build()
    }

    /**
     * 用户选择继续播放
     */
    fun resumePlayback() {
        val state = _uiState.value
        if (state is PlayerUiState.Resumable) {
            val detail = currentDetail ?: return
            prepareAndStart(detail, state.title, state.videoUrl, seekToMs = state.savedPositionMs)
        }
    }

    /**
     * 用户选择从头播放（清除历史进度）
     */
    fun startFromBeginning() {
        val state = _uiState.value
        if (state is PlayerUiState.Resumable) {
            viewModelScope.launch {
                progressStorage.clearPosition(currentPath)
            }
            val detail = currentDetail ?: return
            prepareAndStart(detail, state.title, state.videoUrl, seekToMs = 0L)
        }
    }

    /**
     * 启动定时进度保存协程
     */
    private fun startProgressSaving() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                delay(10_000)
                saveCurrentProgress()
            }
        }
    }

    private fun saveCurrentProgress() {
        val pos = player.currentPosition
        val dur = player.duration
        if (pos > 0 && dur > 0 && pos < dur - 5_000L) {
            viewModelScope.launch {
                progressStorage.savePosition(currentPath, pos)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // 最后保存一次进度
        saveCurrentProgress()
        progressJob?.cancel()
        player.release()
    }
}