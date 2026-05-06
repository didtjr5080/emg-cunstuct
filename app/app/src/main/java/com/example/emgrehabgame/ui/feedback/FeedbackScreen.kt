package com.example.emgrehabgame.ui.feedback

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emgrehabgame.viewmodel.FeedbackViewModel

@Composable fun FeedbackScreen(recordId: String) {
    val vm: FeedbackViewModel = viewModel()
    val feedback by vm.feedback.collectAsState()
    LaunchedEffect(recordId) { vm.load(recordId) }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("의사 피드백", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        ElevatedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Text("Record: $recordId"); Text("작성자: ${feedback?.doctorName ?: "-"}"); Text(feedback?.comment ?: "피드백 조회 중") } }
    }
}
