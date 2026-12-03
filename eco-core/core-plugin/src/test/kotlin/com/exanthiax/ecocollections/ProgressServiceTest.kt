package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.api.event.PlayerCollectionCompleteEvent
import com.exanthiax.ecocollections.collections.service.progress.CollectionCountGainEvent
import com.exanthiax.ecocollections.collections.service.progress.CollectionTierUpEvent
import com.exanthiax.ecocollections.collections.service.progress.ProgressFeedback
import com.exanthiax.ecocollections.collections.service.progress.ProgressService
import com.exanthiax.ecocollections.collections.service.progress.RewardService
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import com.exanthiax.ecocollections.core.event.EventDispatcher
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ProgressServiceTest {
    private val player = mockk<Player>()
    private val rewards = mockk<RewardService>(relaxed = true)
    private val feedback = mockk<ProgressFeedback>(relaxed = true)
    private val unlocks = mockk<UnlockService> {
        every { tryUnlock(any(), any()) } returns true
    }

    private fun service(events: RecordingEvents, fake: FakeStore) =
        ProgressService(fake.store, unlocks, events, rewards, feedback)

    @Test
    fun `gains count and tiers`() {
        val collection = collection()
        val fake = FakeStore(collection)
        val events = RecordingEvents()

        service(events, fake).giveCount(player, collection, 25.0)

        assertEquals(25.0, fake.count)
        assertEquals(2, fake.tier)
        assertEquals(listOf(1, 2), events.fired.filterIsInstance<CollectionTierUpEvent>().map { it.tier })
        verifyOrder {
            feedback.countGained(player, collection, 25.0)
            rewards.tierReached(player, collection, tier = 1)
            feedback.tierReached(player, collection, previousTier = 0, tier = 1)
            rewards.tierReached(player, collection, tier = 2)
        }
    }

    @Test
    fun `ignores zero amount`() {
        val collection = collection()
        val fake = FakeStore(collection)
        val events = RecordingEvents()

        service(events, fake).giveCount(player, collection, 0.0)

        assertTrue(events.fired.isEmpty())
        assertEquals(0.0, fake.count)
    }

    @Test
    fun `locked gains nothing`() {
        val collection = collection()
        val fake = FakeStore(collection)
        every { unlocks.tryUnlock(player, collection) } returns false

        service(RecordingEvents(), fake).giveCount(player, collection, 5.0)

        assertEquals(0.0, fake.count)
    }

    @Test
    fun `unmet conditions gain nothing`() {
        val collection = collection(progress = gate(configured = true, met = false))
        val fake = FakeStore(collection)

        service(RecordingEvents(), fake).giveCount(player, collection, 5.0)

        assertEquals(0.0, fake.count)
    }

    @Test
    fun `gain event can change amount`() {
        val collection = collection()
        val fake = FakeStore(collection)
        val events = EventDispatcher { event ->
            (event as? CollectionCountGainEvent)?.amount = 3.0
            true
        }

        ProgressService(fake.store, unlocks, events, rewards, feedback).giveCount(player, collection, 5.0)

        assertEquals(3.0, fake.count)
    }

    @Test
    fun `cancelled gain saves nothing`() {
        val collection = collection()
        val fake = FakeStore(collection)

        service(RecordingEvents { it is CollectionCountGainEvent }, fake).giveCount(player, collection, 5.0)

        assertEquals(0.0, fake.count)
        verify(exactly = 0) { feedback.countGained(any(), any(), any()) }
    }

    @Test
    fun `cancelled tier stops climb`() {
        val collection = collection()
        val fake = FakeStore(collection)
        val events = RecordingEvents { it is CollectionTierUpEvent && it.tier == 2 }

        service(events, fake).giveCount(player, collection, 35.0)

        assertEquals(35.0, fake.count)
        assertEquals(1, fake.tier)
        assertFalse(fake.completed)
        verify(exactly = 0) { rewards.tierReached(player, collection, 2) }
    }

    @Test
    fun `max tier completes once`() {
        val collection = collection()
        val fake = FakeStore(collection)
        val events = RecordingEvents()
        val service = service(events, fake)

        service.giveCount(player, collection, 30.0)
        service.giveCount(player, collection, 30.0)

        assertTrue(fake.completed)
        assertEquals(1, events.fired.count { it is PlayerCollectionCompleteEvent })
        verify(exactly = 1) { rewards.completed(player, collection) }
        verify(exactly = 1) { feedback.completed(player, collection) }
    }

    @Test
    fun `cancelled completion`() {
        val collection = collection()
        val fake = FakeStore(collection)

        service(RecordingEvents { it is PlayerCollectionCompleteEvent }, fake).giveCount(player, collection, 30.0)

        assertEquals(3, fake.tier)
        assertFalse(fake.completed)
        verify(exactly = 0) { rewards.completed(any(), any()) }
    }
}
