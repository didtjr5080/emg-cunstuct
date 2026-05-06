package com.example.emgrehabgame.data.repository

import com.example.emgrehabgame.data.local.RehabRecordDao
import com.example.emgrehabgame.data.local.RehabRecordEntity
import kotlinx.coroutines.flow.Flow

class LocalRecordRepository(
    private val dao: RehabRecordDao
) {

    suspend fun saveRecord(record: RehabRecordEntity) {
        dao.upsertRecord(record)
    }

    suspend fun getRecordById(recordId: String): RehabRecordEntity? {
        return dao.getRecordById(recordId)
    }

    fun observeRecordById(recordId: String): Flow<RehabRecordEntity?> {
        return dao.observeRecordById(recordId)
    }

    fun observeRecordsByPatient(patientId: String): Flow<List<RehabRecordEntity>> {
        return dao.observeRecordsByPatient(patientId)
    }

    suspend fun markUploadQueued(recordId: String) {
        dao.updateUploadStatus(recordId, "QUEUED")
    }

    suspend fun markUploaded(recordId: String) {
        dao.updateUploadStatus(recordId, "UPLOADED")
    }

    suspend fun markUploadFailed(recordId: String) {
        dao.updateUploadStatus(recordId, "FAILED")
    }
}