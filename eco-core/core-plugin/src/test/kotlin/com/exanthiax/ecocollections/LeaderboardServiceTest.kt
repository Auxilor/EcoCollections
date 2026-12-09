package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.service.leaderboard.LeaderboardService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.OfflinePlayer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import java.util.UUID
import java.util.logging.Logger

class LeaderboardServiceTest {
    private val uuid = UUID.randomUUID()
    private val player = mockk<OfflinePlayer> { every { uniqueId } returns uuid }
    private val collection = collection()
    private val board = mockk<Leaderboard> {
        every { getPosition(uuid) } returns 3
        every { getTop(1) } returns mockk { every { player } returns this@LeaderboardServiceTest.player }
    }
    private val totalBoard = mockk<Leaderboard> {
        every { getPosition(uuid) } returns 5
        every { getTop(2) } returns mockk { every { player } returns this@LeaderboardServiceTest.player }
    }

    private fun service(enabled: Boolean) = LeaderboardService(Logger.getAnonymousLogger()) { enabled }.apply {
        replace(if (enabled) mapOf("wheat" to board) else emptyMap(), totalBoard)
    }

    @Test
    fun `positions and tops`() {
        val service = service(enabled = true)

        assertEquals(3, service.getPosition(player, collection))
        assertSame(player, service.getTop(collection, 1))
        assertEquals(5, service.getTotalPosition(player))
        assertSame(player, service.getTotalTop(2))
    }

    @Test
    fun `disabled returns null`() {
        val service = service(enabled = false)

        assertFalse(service.isEnabled())
        assertNull(service.getPosition(player, collection))
        assertNull(service.getTop(collection, 1))
        assertNull(service.getTotalPosition(player))
        assertNull(service.getTotalTop(2))
    }

    @Test
    fun `unknown collection is null`() {
        assertNull(service(enabled = true).getPosition(player, collection("stone")))
    }
}
