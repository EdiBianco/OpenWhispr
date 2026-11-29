package com.edib.openwhispr

import org.junit.Assert.assertEquals
import org.junit.Test

class CancelButtonTest {
    private val screenW = 1080
    private val bubble = 120
    private val size = 96
    private val gap = 21

    @Test fun `a bubble snapped to the left edge gets the button on its right`() {
        val x = CancelButton.positionX(bubbleX = 0, bubble, size, screenW, gap)
        assertEquals(bubble + gap, x)
    }

    @Test fun `a bubble snapped to the right edge gets the button on its left`() {
        val bubbleX = screenW - bubble
        val x = CancelButton.positionX(bubbleX, bubble, size, screenW, gap)
        assertEquals(bubbleX - size - gap, x)
        assertEquals(screenW, x + size + gap + bubble)
    }

    @Test fun `the button stays on screen wherever the bubble is`() {
        for (bubbleX in 0..screenW step 7) {
            val x = CancelButton.positionX(bubbleX, bubble, size, screenW, gap)
            assertTrue("$bubbleX -> $x", x >= 0 && x + size <= screenW)
        }
    }

    @Test fun `the button is centred on the bubble vertically`() {
        assertEquals(300 + (bubble - size) / 2, CancelButton.positionY(300, bubble, size, margin = 20))
    }

    @Test fun `the button never sits above the top margin`() {
        assertEquals(20, CancelButton.positionY(0, bubble, size, margin = 20))
    }

    private fun assertTrue(message: String, condition: Boolean) {
        if (!condition) throw AssertionError(message)
    }
}
