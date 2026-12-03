package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.service.leaderboard.LeaderboardService
import com.exanthiax.ecocollections.collections.service.progress.ProgressAdminService
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ProgressAdminServiceTest {
    private val player = mockk<Player>()
    private val leaderboards = mockk<LeaderboardService>(relaxed = true)
    private val collection = collection()
    private val fake = FakeStore(collection)
    private val admin = ProgressAdminService(fake.store, leaderboards)

    @Test
    fun `set count sets tier`() {
        admin.setCount(player, collection, 25.0)

        assertEquals(25.0, fake.count)
        assertEquals(2, fake.tier)
        assertFalse(fake.completed)
        verify { leaderboards.refresh(collection) }
    }

    @Test
    fun `set count to max completes`() {
        admin.setCount(player, collection, 30.0)

        assertTrue(fake.completed)
    }

    @Test
    fun `set tier is clamped`() {
        admin.setTier(player, collection, 9)

        assertEquals(30.0, fake.count)
        assertEquals(3, fake.tier)

        admin.setTier(player, collection, -1)

        assertEquals(0.0, fake.count)
        assertEquals(0, fake.tier)
    }

    @Test
    fun `reset clears everything`() {
        fake.count = 12.0
        fake.unlocked = true

        admin.reset(player, collection)

        assertEquals(0.0, fake.count)
        assertFalse(fake.unlocked)
        verify { leaderboards.refresh(collection) }
    }
}
