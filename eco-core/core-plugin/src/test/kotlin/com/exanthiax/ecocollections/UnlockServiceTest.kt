package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.api.event.PlayerCollectionUnlockEvent
import com.exanthiax.ecocollections.collections.service.progress.ProgressFeedback
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UnlockServiceTest {
    private val player = mockk<Player>()
    private val feedback = mockk<ProgressFeedback>(relaxed = true)

    @Test
    fun `no conditions is unlocked`() {
        val collection = collection()

        val unlocks = UnlockService(FakeStore(collection).store, RecordingEvents(), feedback)

        assertTrue(unlocks.isUnlocked(player, collection))
    }

    @Test
    fun `conditions need the flag`() {
        val collection = collection(unlock = gate(configured = true))
        val fake = FakeStore(collection)
        val unlocks = UnlockService(fake.store, RecordingEvents(), feedback)

        assertFalse(unlocks.isUnlocked(player, collection))
        fake.unlocked = true
        assertTrue(unlocks.isUnlocked(player, collection))
    }

    @Test
    fun `force unlock fires and saves`() {
        val collection = collection(unlock = gate(configured = true, met = false))
        val fake = FakeStore(collection)
        val events = RecordingEvents()

        assertTrue(UnlockService(fake.store, events, feedback).forceUnlock(player, collection))
        assertTrue(fake.unlocked)
        assertEquals(1, events.fired.count { it is PlayerCollectionUnlockEvent })
        verify { feedback.unlocked(player, collection) }
    }

    @Test
    fun `cancelled unlock stays locked`() {
        val collection = collection(unlock = gate(configured = true))
        val fake = FakeStore(collection)
        val events = RecordingEvents { it is PlayerCollectionUnlockEvent }

        assertFalse(UnlockService(fake.store, events, feedback).forceUnlock(player, collection))
        assertFalse(fake.unlocked)
    }

    @Test
    fun `try unlock needs conditions`() {
        val collection = collection(unlock = gate(configured = true, met = false))
        val fake = FakeStore(collection)
        val events = RecordingEvents()

        assertFalse(UnlockService(fake.store, events, feedback).tryUnlock(player, collection))
        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `already unlocked fires nothing`() {
        val collection = collection(unlock = gate(configured = true))
        val fake = FakeStore(collection).apply { unlocked = true }
        val events = RecordingEvents()

        assertTrue(UnlockService(fake.store, events, feedback).tryUnlock(player, collection))
        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `offline unlock saves flag`() {
        val collection = collection(unlock = gate(configured = true))
        val fake = FakeStore(collection)

        UnlockService(fake.store, RecordingEvents(), feedback).unlockOffline(player, collection)

        assertTrue(fake.unlocked)
    }
}
