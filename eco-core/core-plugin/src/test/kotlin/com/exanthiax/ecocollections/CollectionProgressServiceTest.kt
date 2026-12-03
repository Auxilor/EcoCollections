package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.api.collection.Collection as CollectionApi
import com.exanthiax.ecocollections.api.progress.ProgressTotals
import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.progress.CollectionProgressService
import com.exanthiax.ecocollections.collections.service.progress.ProgressAdminService
import com.exanthiax.ecocollections.collections.service.progress.ProgressService
import com.exanthiax.ecocollections.collections.service.progress.TotalsService
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CollectionProgressServiceTest {
    private val player = mockk<Player>()
    private val collection = collection()
    private val stale = mockk<CollectionApi> { every { id } returns "wheat" }
    private val fake = FakeStore(collection)
    private val progress = mockk<ProgressService>(relaxed = true)
    private val unlocks = mockk<UnlockService>(relaxed = true)
    private val admin = mockk<ProgressAdminService>(relaxed = true)
    private val totals = mockk<TotalsService> {
        every { totalTiers(player) } returns 7
        every { completedCount(player) } returns 2
        every { unlockedCount(player) } returns 3
    }
    private val api = CollectionProgressService(
        CollectionService(registryOf(collection)),
        fake.store,
        progress,
        unlocks,
        admin,
        totals
    )

    @Test
    fun `reads stored progress`() {
        fake.count = 12.0
        fake.tier = 1
        fake.completed = true

        assertEquals(12.0, api.getCount(player, stale))
        assertEquals(1, api.getTier(player, stale))
        assertTrue(api.isCompleted(player, stale))
    }

    @Test
    fun `unlock state from service`() {
        every { unlocks.isUnlocked(player, collection) } returns false
        every { unlocks.forceUnlock(player, collection) } returns true

        assertFalse(api.isUnlocked(player, stale))
        assertTrue(api.unlock(player, stale))
    }

    @Test
    fun `changes use loaded collection`() {
        api.giveCount(player, stale, 5.0)
        api.setCount(player, stale, 6.0)
        api.setTier(player, stale, 2)
        api.reset(player, stale)

        verify { progress.giveCount(player, collection, 5.0) }
        verify { admin.setCount(player, collection, 6.0) }
        verify { admin.setTier(player, collection, 2) }
        verify { admin.reset(player, collection) }
    }

    @Test
    fun `totals pass through`() {
        assertEquals(ProgressTotals(tiers = 7, completed = 2, unlocked = 3), api.getTotals(player))
    }
}
