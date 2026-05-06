package com.example.emgrehabgame.data.local

import androidx.room.*
import com.example.emgrehabgame.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao interface RehabDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertRecord(record: RehabRecord)
    @Insert suspend fun insertEmg(samples: List<EmgSample>)
    @Insert suspend fun insertHand(samples: List<HandSample>)
    @Insert suspend fun insertEvents(events: List<GameEvent>)
    @Query("SELECT * FROM rehab_records WHERE patientId=:patientId ORDER BY startedAt DESC") fun recordsForPatient(patientId: String): Flow<List<RehabRecord>>
    @Query("SELECT * FROM rehab_records WHERE id=:id") suspend fun getRecord(id: String): RehabRecord?
    @Query("SELECT * FROM emg_samples WHERE recordId=:id ORDER BY timestamp") suspend fun getEmg(id: String): List<EmgSample>
    @Query("SELECT * FROM hand_samples WHERE recordId=:id ORDER BY timestamp") suspend fun getHand(id: String): List<HandSample>
    @Query("SELECT * FROM game_events WHERE recordId=:id ORDER BY timestamp") suspend fun getEvents(id: String): List<GameEvent>
    @Query("UPDATE rehab_records SET uploaded=:uploaded WHERE id=:id") suspend fun markUploaded(id: String, uploaded: Boolean)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun enqueue(item: UploadQueueItem)
    @Query("SELECT * FROM upload_queue ORDER BY createdAt") suspend fun queueItems(): List<UploadQueueItem>
    @Query("DELETE FROM upload_queue WHERE recordId=:id") suspend fun removeQueue(id: String)
    @Query("UPDATE upload_queue SET retryCount=retryCount+1,lastError=:error WHERE recordId=:id") suspend fun markQueueFail(id: String, error: String)
}
