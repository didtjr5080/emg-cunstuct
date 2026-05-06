package com.example.emgrehabgame.emg

import org.junit.Assert.*
import org.junit.Test

class EmgProcessorTest {
    @Test fun thresholdClickOccursOnRisingEdge() {
        val p = EmgProcessor(threshold = 100.0, alpha = 1.0)
        assertFalse(p.process(50).clicked)
        assertTrue(p.process(120).clicked)
        assertFalse(p.process(130).clicked)
        assertFalse(p.process(80).clicked)
        assertTrue(p.process(150).clicked)
    }
}
