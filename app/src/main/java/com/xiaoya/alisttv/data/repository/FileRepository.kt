package com.xiaoya.alisttv.data.repository

import com.xiaoya.alisttv.data.api.AListApi
import com.xiaoya.alisttv.data.model.FileDetail
import com.xiaoya.alisttv.data.model.FileGetRequest
import com.xiaoya.alisttv.data.model.FileInfo
import com.xiaoya.alisttv.data.model.FileListData
import com.xiaoya.alisttv.data.model.FileListRequest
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
                Result.success(response.data ?: FileListData())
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
                Result.success(detail)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getVideoUrl(path: String): Result<String> {
        return getFileDetail(path).map { it.raw_url }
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