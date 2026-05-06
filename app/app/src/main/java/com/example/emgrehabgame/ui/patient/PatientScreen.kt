package com.example.emgrehabgame.ui.patient

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emgrehabgame.viewmodel.PatientViewModel

@Composable fun PatientScreen(onPatientSelected: (String) -> Unit) {
    val vm: PatientViewModel = viewModel()
    val patients by vm.patients.collectAsState()
    LaunchedEffect(Unit) { vm.load() }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("환자 선택", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        LazyColumn {
            items(patients) { p ->
                ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onPatientSelected(p.id) }) {
                    Column(Modifier.padding(16.dp)) { Text(p.name, style = MaterialTheme.typography.titleLarge); Text("ID: ${p.id} / 최근 수행 기록은 결과 DB에서 조회") }
                }
            }
        }
    }
}
