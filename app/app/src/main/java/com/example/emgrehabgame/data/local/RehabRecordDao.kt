package com.example.emgrehabgame.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RehabRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecord(record: RehabRecordEntity)

    @Query(
        """
        SELECT *
        FROM rehab_records
        WHERE recordId = :recordId
        LIMIT 1
        """
    )
    suspend fun getRecordById(recordId: String): RehabRecordEntity?

    @Query(
        """
        SELECT *
        FROM rehab_records
        WHERE recordId = :recordId
        LIMIT 1
        """
    )
    fun observeRecordById(recordId: String): Flow<RehabRecordEntity?>

    @Query(
        """
        SELECT *
        FROM rehab_records
        WHERE patientId = :patientId
        ORDER BY createdAt DESC
        """
    )
    fun observeRecordsByPatient(patientId: String): Flow<List<RehabRecordEntity>>

    @Query(
        """
        SELECT *
        FROM rehab_records
        ORDER BY createdAt DESC
        """
    )
    fun observeAllRecords(): Flow<List<RehabRecordEntity>>

    @Query(
        """
        UPDATE rehab_records
        SET uploadStatus = :status
        WHERE recordId = :recordId
        """
    )
    suspend fun updateUploadStatus(
        recordId: String,
        status: String
    )
}