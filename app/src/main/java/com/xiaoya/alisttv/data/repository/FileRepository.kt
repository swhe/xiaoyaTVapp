package com.xiaoya.alisttv.data.repository

import com.xiaoya.alisttv.data.api.AListApi
import com.xiaoya.alisttv.data.model.FileDetail
import com.xiaoya.alisttv.data.model.FileGetRequest
import com.xiaoya.alisttv.data.model.FileInfo
import com.xiaoya.alisttv.data.model.FileListData
import com.xiaoya.alisttv.data.model.FileListRequest
import com.xiaoya.alisttv.data.model.OtherRequest
import com.xiaoya.alisttv.util.DevLog
import javax.inject.Inject
import javax.inject.Singleton

interface FileRepository {
    suspend fun listFiles(
        path: String,
        page: Int = 1,
        perPage: Int = 40
    ): Result<FileListData>

    suspend fun getFileDetail(path: String): Result<FileDetail>

    /**
     * 获取视频播放直链 raw_url
     */
    suspend fun getVideoUrl(path: String): Result<String>
}

@Singleton
class FileRepositoryImpl @Inject constructor(
    private val api: AListApi
) : FileRepository {

    override suspend fun listFiles(
        path: String,
        page: Int,
        perPage: Int
    ): Result<FileListData> {
        return try {
            val response = api.fsList(
                FileListRequest(path = path, page = page, per_page = perPage)
            )
            if (!response.isSuccess) {
                Result.failure(RuntimeException(response.message.ifBlank { "获取列表失败" }))
            } else {
                val data = response.data ?: FileListData()
                Result.success(data.copy(content = data.content ?: emptyList()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getFileDetail(path: String): Result<FileDetail> {
        return try {
            val response = api.fsGet(FileGetRequest(path = path))
            if (!response.isSuccess) {
                Result.failure(RuntimeException(response.message.ifBlank { "获取文件详情失败" }))
            } else {
                val detail = response.data
                    ?: return Result.failure(RuntimeException("文件详情为空"))
                Result.success(detail.copy(related = detail.related ?: emptyList()))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVideoUrl(path: String): Result<String> {
        // 优先尝试 HLS (fs/other video_preview)，拿不到再 fallback 到 raw_url
        try {
            val previewResponse = api.fsOther(OtherRequest(path = path))
            if (previewResponse.isSuccess) {
                val taskList = previewResponse.data
                    ?.video_preview_play_info
                    ?.live_transcoding_task_list
                    ?: emptyList()
                val finished = taskList.filter { it.status == "finished" && it.url.isNotBlank() }
                android.util.Log.d("AListPlayer", "fs/other tasks=" + taskList.size + " finished=" + finished.size)
                DevLog.add("Repo", "fs/other tasks=${taskList.size} finished=${finished.size}")
                val m3u8Url = finished
                    .maxByOrNull { it.template_height }
                    ?.url
                if (!m3u8Url.isNullOrBlank()) {
                    android.util.Log.d("AListPlayer", "HLS url picked: " + m3u8Url.take(120))
                    DevLog.add("Repo", "use HLS ${m3u8Url.take(120)}")
                    return Result.success(m3u8Url)
                }
            }
        } catch (e: Exception) {
            android.util.Log.d("AListPlayer", "fs/other exception: ${e.message}")
            DevLog.add("Repo", "fs/other exception: ${e.message}")
        }
        return getFileDetail(path).map {
            android.util.Log.d("AListPlayer", "raw_url picked len=${it.raw_url.length}")
            DevLog.add("Repo", "fallback raw_url len=${it.raw_url.length}")
            it.raw_url
        }
    }
}

/**
 * 对外的列表数据，包含分页信息
 */
data class FileListResult(
    val files: List<FileInfo>,
    val total: Int,
    val hasMore: Boolean
)