package com.example.emgrehabgame.game

import org.junit.Assert.*
import org.junit.Test

class RehabGameEngineTest {
    @Test fun hitIncreasesScore() {
        val engine = RehabGameEngine(500f, 500f)
        val target = engine.snapshot().target
        val result = engine.click(target.center)
        assertTrue(result.hit)
        assertEquals(10, result.score)
    }
}
