package com.example.emgrehabgame.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rehab_records")
data class RehabRecordEntity(
    @PrimaryKey
    val recordId: String,
    val patientId: String,
    val score: Int,
    val hit: Int,
    val miss: Int,
    val avgEmg: Int,
    val maxEmg: Int,
    val durationSec: Int,
    val createdAt: Long,
    val uploadStatus: String = "LOCAL_ONLY"
)