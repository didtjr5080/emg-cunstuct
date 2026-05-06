package com.example.emgrehabgame.emg

import com.example.emgrehabgame.bluetooth.BluetoothService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EmgRepository(private val bluetoothService: BluetoothService, private val processor: EmgProcessor = EmgProcessor()) {
    val states: Flow<EmgState> = bluetoothService.rawValues.map { processor.process(it) }
    suspend fun connect(address: String) = bluetoothService.connect(address)
    fun setThreshold(value: Double) = processor.setThreshold(value)
}
