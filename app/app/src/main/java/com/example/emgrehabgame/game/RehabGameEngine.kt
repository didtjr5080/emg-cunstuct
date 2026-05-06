package com.example.emgrehabgame.game

import androidx.compose.ui.geometry.Offset
import kotlin.math.hypot
import kotlin.random.Random

data class Target(val center: Offset, val radius: Float, val createdAt: Long)
data class GameSnapshot(val score: Int, val hit: Int, val miss: Int, val target: Target)
data class ClickResult(val hit: Boolean, val reactionTimeMs: Long, val score: Int)

class RehabGameEngine(private val width: Float, private val height: Float) {
    private var score = 0
    private var hit = 0
    private var miss = 0
    private var target = newTarget()
    fun snapshot() = GameSnapshot(score, hit, miss, target)
    fun click(cursor: Offset, now: Long = System.currentTimeMillis()): ClickResult {
        val dist = hypot(cursor.x - target.center.x, cursor.y - target.center.y)
        val isHit = dist <= target.radius
        val reaction = now - target.createdAt
        if (isHit) { score += 10; hit++; target = newTarget() } else { miss++ }
        return ClickResult(isHit, reaction, score)
    }
    private fun newTarget(): Target {
        val r = 60f
        val x = Random.nextFloat() * (width - 2 * r) + r
        val y = Random.nextFloat() * (height - 2 * r) + r
        return Target(Offset(x, y), r, System.currentTimeMillis())
    }
}
