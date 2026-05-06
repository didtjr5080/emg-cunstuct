package com.example.emgrehabgame.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.emgrehabgame.EmgRehabApplication
import com.example.emgrehabgame.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PatientViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as EmgRehabApplication).repository
    private val _patients = MutableStateFlow<List<Patient>>(emptyList())
    val patients: StateFlow<List<Patient>> = _patients
    fun load() = viewModelScope.launch { _patients.value = repo.patients() }
}

class ResultViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as EmgRehabApplication).repository
    private val _record = MutableStateFlow<RehabRecord?>(null)
    val record: StateFlow<RehabRecord?> = _record
    fun load(id: String) = viewModelScope.launch { _record.value = repo.getRecord(id) }
    fun upload(id: String) = viewModelScope.launch { repo.uploadRecord(id); _record.value = repo.getRecord(id) }
}

class FeedbackViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = (app as EmgRehabApplication).repository
    private val _feedback = MutableStateFlow<Feedback?>(null)
    val feedback: StateFlow<Feedback?> = _feedback
    fun load(id: String) = viewModelScope.launch { _feedback.value = repo.feedback(id) }
}
