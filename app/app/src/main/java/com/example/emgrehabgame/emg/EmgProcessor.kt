package com.example.emgrehabgame.emg

class EmgProcessor(private var threshold: Double = 600.0, private val alpha: Double = 0.25) {
    private var smooth = 0.0
    private var wasAbove = false
    fun setThreshold(value: Double) { threshold = value }
    fun process(raw: Int): EmgState {
        smooth = if (smooth == 0.0) raw.toDouble() else alpha * raw + (1.0 - alpha) * smooth
        val above = smooth >= threshold
        val clicked = above && !wasAbove
        wasAbove = above
        return EmgState(raw, smooth, threshold, clicked)
    }
}
