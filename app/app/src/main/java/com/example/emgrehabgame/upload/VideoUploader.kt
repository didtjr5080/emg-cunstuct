package com.example.emgrehabgame.upload

import com.example.emgrehabgame.data.remote.ApiService
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class VideoUploader(private val api: ApiService) {
    suspend fun upload(recordId: String, file: File): Boolean {
        if (!file.exists()) return false
        val part = MultipartBody.Part.createFormData("video", file.name, file.asRequestBody("video/mp4".toMediaType()))
        return api.postVideo(recordId, part).isSuccessful
    }
}
