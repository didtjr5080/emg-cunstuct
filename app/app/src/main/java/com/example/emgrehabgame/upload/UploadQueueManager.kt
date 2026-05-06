package com.example.emgrehabgame.upload

import com.example.emgrehabgame.data.repository.RehabRepository

class UploadQueueManager(private val repository: RehabRepository, private val uploader: RecordUploader) {
    suspend fun retryAll() {
        repository.queueItems().forEach { item ->
            try { if (uploader.upload(item.recordId)) repository.removeQueue(item.recordId) }
            catch (e: Exception) { repository.markQueueFail(item.recordId, e.message ?: "upload failed") }
        }
    }
}
