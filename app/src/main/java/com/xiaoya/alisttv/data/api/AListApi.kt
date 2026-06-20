package com.xiaoya.alisttv.data.api

import com.xiaoya.alisttv.data.model.AListResult
import com.xiaoya.alisttv.data.model.AuthData
import com.xiaoya.alisttv.data.model.AuthRequest
import com.xiaoya.alisttv.data.model.FileDetail
import com.xiaoya.alisttv.data.model.FileGetRequest
import com.xiaoya.alisttv.data.model.FileListData
import com.xiaoya.alisttv.data.model.FileListRequest
import com.xiaoya.alisttv.data.model.OtherRequest
import com.xiaoya.alisttv.data.model.UserInfo
import com.xiaoya.alisttv.data.model.VideoPreviewInfo
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AListApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AListResult<AuthData>

    @GET("api/me")
    suspend fun getMe(): AListResult<UserInfo>

    @POST("api/fs/list")
    suspend fun fsList(@Body request: FileListRequest): AListResult<FileListData>

    @POST("api/fs/get")
    suspend fun fsGet(@Body request: FileGetRequest): AListResult<FileDetail>

    @POST("api/fs/other")
    suspend fun fsOther(@Body request: OtherRequest): AListResult<VideoPreviewInfo>
}