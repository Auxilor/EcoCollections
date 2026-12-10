package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.api.event.CollectionCountSetEvent
import com.exanthiax.ecocollections.api.event.CollectionResetEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@Suppress("F010")
class ApiEventsTest {
    private val player = mockk<OfflinePlayer>()
    private val collection = collection()

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.isPrimaryThread() } returns true
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `count set carries values`() {
        val event = CollectionCountSetEvent(
            player = player,
            collection = collection,
            previousCount = 4.0,
            count = 12.0,
            tier = 1
        )

        assertSame(player, event.player)
        assertSame(collection, event.collection)
        assertEquals(4.0, event.previousCount)
        assertEquals(12.0, event.count)
        assertEquals(1, event.tier)
        assertSame(CollectionCountSetEvent.getHandlerList(), event.handlers)
    }

    @Test
    fun `reset carries collection`() {
        val event = CollectionResetEvent(player, collection)

        assertSame(player, event.player)
        assertSame(collection, event.collection)
        assertSame(CollectionResetEvent.getHandlerList(), event.handlers)
    }

    @Test
    fun `async off main thread`() {
        every { Bukkit.isPrimaryThread() } returns false

        assertTrue(CollectionResetEvent(player, collection).isAsynchronous)
        val set = CollectionCountSetEvent(player, collection, previousCount = 0.0, count = 1.0, tier = 0)

        assertTrue(set.isAsynchronous)
    }

    @Test
    fun `sync on main thread`() {
        assertFalse(CollectionResetEvent(player, collection).isAsynchronous)
    }
}
