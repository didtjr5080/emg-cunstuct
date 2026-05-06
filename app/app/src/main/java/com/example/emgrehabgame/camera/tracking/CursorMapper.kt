package com.example.emgrehabgame.camera.tracking

import androidx.compose.ui.geometry.Offset
import kotlin.math.max
import kotlin.math.min

data class HandPoint(val x: Float, val y: Float, val confidence: Float? = null)

class CursorMapper {
    fun map(normalizedX: Float, normalizedY: Float, width: Float, height: Float): Offset {
        val x = min(max(normalizedX, 0f), 1f) * width
        val y = min(max(normalizedY, 0f), 1f) * height
        return Offset(x, y)
    }
}
