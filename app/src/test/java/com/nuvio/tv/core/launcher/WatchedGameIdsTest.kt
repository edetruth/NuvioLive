package com.nuvio.tv.core.launcher

import com.nuvio.tv.livetv.sports.SportsAlert
import com.nuvio.tv.livetv.sports.SportsEvent
import com.nuvio.tv.livetv.sports.SportsLive
import io.mockk.every
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WatchedGameIdsTest {
    private val cards = mapOf("live:1" to "gameA")

    private fun alertFor(id: String): SportsAlert {
        val ev = mockk<SportsEvent> { every { this@mockk.id } returns id }
        return mockk { every { event } returns ev }
    }

    @After fun reset() {
        SportsLive.quietGames.value = emptySet()
        SportsLive.alerts.value = null
    }

    @Test fun `alert for the quiet game is never queued while another game's alert shows`() {
        SportsLive.alerts.value = null
        SportsLive.quietGames.value = setOf("gameX")
        SportsLive.alert(alertFor("gameX"))
        assertNull(SportsLive.alerts.value)
        val other = alertFor("gameY")
        SportsLive.alert(other)
        assertEquals(other, SportsLive.alerts.value)
    }

    @Test fun `add-on stream of game X quiets X only`() {
        val ids = watchedGameIds(true, "addon:x:1", cards, "addon:x:1" to "gameX")
        assertEquals(setOf("gameX"), ids)
        assertEquals(false, "gameY" in ids)
    }

    @Test fun `live tv channel card still quiets its game`() {
        assertEquals(setOf("gameA"), watchedGameIds(true, "live:1", cards, null))
    }

    @Test fun `picked game on another channel does not count`() {
        assertEquals(emptySet<String>(), watchedGameIds(true, "addon:x:1", cards, "addon:other" to "gameX"))
    }

    @Test fun `nothing playing or setting off quiets nothing`() {
        assertEquals(emptySet<String>(), watchedGameIds(false, "live:1", cards, null))
        assertEquals(emptySet<String>(), watchedGameIds(true, null, cards, "k" to "gameX"))
    }
}
