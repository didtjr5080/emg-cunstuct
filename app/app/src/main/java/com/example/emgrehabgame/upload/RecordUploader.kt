package com.example.emgrehabgame.upload

import com.example.emgrehabgame.data.repository.RehabRepository

class RecordUploader(private val repository: RehabRepository) {
    suspend fun upload(recordId: String): Boolean = repository.uploadRecord(recordId)
}
