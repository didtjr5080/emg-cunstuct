package com.example.emgrehabgame.ui.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.emgrehabgame.bluetooth.BluetoothService

@SuppressLint("MissingPermission")
@Composable fun BluetoothScreen(patientId: String, onStartGame: () -> Unit) {
    val context = LocalContext.current
    val service = remember { BluetoothService(BluetoothAdapter.getDefaultAdapter()) }
    val devices = remember { service.pairedDevices().toList() }
    var selected by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Bluetooth 연결", style = MaterialTheme.typography.headlineMedium)
        Text("환자 ID: $patientId")
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(devices) { d ->
                ElevatedCard(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { selected = d.address; context.getSharedPreferences("emg", 0).edit().putString("bt_address", d.address).apply() }) {
                    Column(Modifier.padding(16.dp)) { Text(d.name ?: "Unknown ESP32"); Text(d.address) }
                }
            }
        }
        Text("선택된 장치: ${selected ?: "없음"}")
        Button(onClick = onStartGame, enabled = selected != null || devices.isEmpty(), modifier = Modifier.fillMaxWidth()) { Text("게임 시작") }
    }
}
