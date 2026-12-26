package com.shivansh.settings.feature.about

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SevenTapDetectorTest {

    @Test
    fun `triggers strictly on the seventh consecutive tap`() {
        val detector = SevenTapDetector()
        repeat(6) { index ->
            assertFalse("Should not trigger on tap ${index + 1}", detector.registerTap())
            assertEquals(index + 1, detector.tapCount)
        }
        assertTrue("Must trigger on tap 7", detector.registerTap())
        assertEquals(0, detector.tapCount)
    }

    @Test
    fun `reset clears accumulated taps`() {
        val detector = SevenTapDetector()
        repeat(4) { detector.registerTap() }
        assertEquals(4, detector.tapCount)
        detector.reset()
        assertEquals(0, detector.tapCount)
    }
}
