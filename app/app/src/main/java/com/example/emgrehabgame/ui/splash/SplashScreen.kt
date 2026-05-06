package com.example.emgrehabgame.ui.splash

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { delay(700); onDone() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(Modifier.height(16.dp))
            Text("EMG Rehab Game", style = MaterialTheme.typography.headlineMedium)
            Text("권한 확인 및 앱 로딩")
        }
    }
}
