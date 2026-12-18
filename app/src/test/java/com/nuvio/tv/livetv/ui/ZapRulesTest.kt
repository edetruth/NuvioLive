package com.nuvio.tv.livetv.ui

import androidx.compose.ui.input.key.Key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ZapRulesTest {
    private val list = listOf("a", "b", "c")

    @Test
    fun `zap with a channel outside the list does not jump to the first`() {
        assertNull(zapNeighbour(list, "game-stream", 1) { it })
        assertNull(zapNeighbour(list, null, -1) { it })
    }

    @Test
    fun `zap inside the list steps and wraps`() {
        assertEquals("b", zapNeighbour(list, "a", 1) { it })
        assertEquals("c", zapNeighbour(list, "a", -1) { it })
        assertEquals("a", zapNeighbour(list, "c", 1) { it })
    }

    @Test
    fun `up and down open the panel on a sports launched channel but CH keys do not`() {
        assertTrue(upDownOpensPanel("x", "x", Key.DirectionUp))
        assertTrue(upDownOpensPanel("x", "x", Key.DirectionDown))
        assertFalse(upDownOpensPanel("x", "x", Key.ChannelUp))
        assertFalse(upDownOpensPanel("x", "x", Key.ChannelDown))
    }

    @Test
    fun `a manual tune to another channel or no launch means up and down zap`() {
        assertFalse(upDownOpensPanel("x", "y", Key.DirectionUp))
        assertFalse(upDownOpensPanel(null, null, Key.DirectionDown))
        assertFalse(upDownOpensPanel(null, "y", Key.DirectionUp))
    }
}
