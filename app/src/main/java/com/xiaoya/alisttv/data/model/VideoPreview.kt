package com.xiaoya.alisttv.data.model

import kotlinx.serialization.Serializable

@Serializable
data class OtherRequest(
    val path: String,
    val password: String = "",
    val method: String = "video_preview"
)

@Serializable
data class VideoPreviewInfo(
    val category: String = "",
    val drive_id: String = "",
    val file_id: String = "",
    val video_preview_play_info: VideoPreviewPlayInfo? = null
)

@Serializable
data class VideoPreviewPlayInfo(
    val category: String = "",
    val live_transcoding_task_list: List<LiveTranscodingTask> = emptyList(),
    val meta: VideoPreviewMeta? = null
)

@Serializable
data class LiveTranscodingTask(
    val stage: String = "",
    val status: String = "",
    val template_id: String = "",
    val template_name: String = "",
    val template_width: Int = 0,
    val template_height: Int = 0,
    val url: String = "",
    val description: String = ""
)

@Serializable
data class VideoPreviewMeta(
    val duration: Double = 0.0,
    val width: Int = 0,
    val height: Int = 0
)
