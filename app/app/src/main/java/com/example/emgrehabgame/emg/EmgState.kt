package com.example.emgrehabgame.emg

data class EmgState(val raw: Int = 0, val smoothed: Double = 0.0, val threshold: Double = 600.0, val clicked: Boolean = false)
