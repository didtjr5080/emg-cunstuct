package com.example.emgrehabgame.data.repository

import com.example.emgrehabgame.data.local.RehabDao
import com.example.emgrehabgame.data.model.*
import com.example.emgrehabgame.data.remote.ApiService
import kotlinx.coroutines.flow.Flow

class RehabRepository(private val dao: RehabDao, private val api: ApiService) {
    suspend fun patients(): List<Patient> = try { api.getPatients() } catch (_: Exception) { listOf(Patient("demo-001", "Demo Patient", 1970)) }
    fun recordsForPatient(patientId: String): Flow<List<RehabRecord>> = dao.recordsForPatient(patientId)
    suspend fun saveSession(record: RehabRecord, emg: List<EmgSample>, hand: List<HandSample>, events: List<GameEvent>) { dao.insertRecord(record); dao.insertEmg(emg); dao.insertHand(hand); dao.insertEvents(events); dao.enqueue(UploadQueueItem(record.id, System.currentTimeMillis())) }
    suspend fun getRecord(id: String) = dao.getRecord(id)
    suspend fun payload(id: String): RecordPayload? { val r = dao.getRecord(id) ?: return null; return RecordPayload(r, dao.getEmg(id), dao.getHand(id), dao.getEvents(id)) }
    suspend fun uploadRecord(recordId: String): Boolean { val p = payload(recordId) ?: return false; val ok = api.postRecord(p.record.patientId, p).isSuccessful; if (ok) dao.markUploaded(recordId, true); return ok }
    suspend fun feedback(recordId: String): Feedback = try { api.getFeedback(recordId) } catch (_: Exception) { Feedback(recordId, "미등록", "아직 등록된 피드백이 없습니다.", System.currentTimeMillis()) }
    suspend fun queueItems() = dao.queueItems()
    suspend fun removeQueue(id: String) = dao.removeQueue(id)
    suspend fun markQueueFail(id: String, error: String) = dao.markQueueFail(id, error)
}
