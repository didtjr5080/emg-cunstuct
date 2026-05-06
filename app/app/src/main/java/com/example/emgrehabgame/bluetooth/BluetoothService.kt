package com.example.emgrehabgame.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID

@SuppressLint("MissingPermission")
class BluetoothService(private val adapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()) {
    private val sppUuid: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    private var socket: BluetoothSocket? = null
    private val _rawValues = MutableSharedFlow<Int>(extraBufferCapacity = 64)
    val rawValues: SharedFlow<Int> = _rawValues
    fun pairedDevices(): Set<BluetoothDevice> = adapter?.bondedDevices ?: emptySet()
    suspend fun connect(address: String) = withContext(Dispatchers.IO) {
        val device = adapter?.getRemoteDevice(address) ?: error("Bluetooth adapter not available")
        socket = device.createRfcommSocketToServiceRecord(sppUuid).also { it.connect() }
        val reader = BufferedReader(InputStreamReader(socket!!.inputStream))
        while (socket?.isConnected == true) {
            val line = reader.readLine() ?: break
            parseEmg(line)?.let { _rawValues.emit(it) }
        }
    }
    fun close() { runCatching { socket?.close() } }
    private fun parseEmg(line: String): Int? = Regex("-?\\d+").find(line)?.value?.toIntOrNull()
}
