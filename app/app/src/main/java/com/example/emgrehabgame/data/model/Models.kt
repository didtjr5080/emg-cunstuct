package com.example.emgrehabgame.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable data class Patient(val id: String, val name: String, val birthYear: Int? = null)
@Serializable data class Feedback(val recordId: String, val doctorName: String, val comment: String, val createdAt: Long)

@Entity(tableName = "rehab_records")
@Serializable data class RehabRecord(
    @PrimaryKey val id: String,
    val patientId: String,
    val startedAt: Long,
    val endedAt: Long,
    val score: Int,
    val hitCount: Int,
    val missCount: Int,
    val avgEmg: Double,
    val maxEmg: Int,
    val durationMs: Long,
    val videoPath: String?,
    val uploaded: Boolean = false
)

@Entity(tableName = "emg_samples")
@Serializable data class EmgSample(@PrimaryKey(autoGenerate = true) val localId: Long = 0, val recordId: String, val timestamp: Long, val rawValue: Int, val smoothedValue: Double)

@Entity(tableName = "hand_samples")
@Serializable data class HandSample(@PrimaryKey(autoGenerate = true) val localId: Long = 0, val recordId: String, val timestamp: Long, val x: Float, val y: Float, val confidence: Float? = null)

@Entity(tableName = "game_events")
@Serializable data class GameEvent(@PrimaryKey(autoGenerate = true) val localId: Long = 0, val recordId: String, val timestamp: Long, val x: Float, val y: Float, val emgValue: Double, val hit: Boolean, val clickEvent: Boolean, val score: Int, val reactionTimeMs: Long)

@Entity(tableName = "upload_queue")
data class UploadQueueItem(@PrimaryKey val recordId: String, val createdAt: Long, val retryCount: Int = 0, val lastError: String? = null)

@Serializable data class RecordPayload(val record: RehabRecord, val emgSamples: List<EmgSample>, val handSamples: List<HandSample>, val gameEvents: List<GameEvent>)
