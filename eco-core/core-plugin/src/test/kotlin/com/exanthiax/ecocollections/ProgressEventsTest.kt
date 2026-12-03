package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.api.event.PlayerCollectionCountGainEvent
import com.exanthiax.ecocollections.api.event.PlayerCollectionTierUpEvent
import com.exanthiax.ecocollections.collections.service.progress.CollectionCountGainEvent
import com.exanthiax.ecocollections.collections.service.progress.CollectionTierUpEvent
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class ProgressEventsTest {
    private val player = mockk<Player>()
    private val collection = collection()

    @Test
    fun `xp is the amount`() {
        val event = CollectionCountGainEvent(player, collection, 5.0)

        event.xp = 8.0

        assertEquals(8.0, event.amount)
        assertSame(collection, event.collection)
    }

    @Test
    fun `gain uses api handlers`() {
        assertSame(
            PlayerCollectionCountGainEvent.getHandlerList(),
            CollectionCountGainEvent(player, collection, 1.0).handlers
        )
    }

    @Test
    fun `tier up uses api handlers`() {
        val event = CollectionTierUpEvent(player, collection, previousTier = 1, tier = 2)

        assertSame(PlayerCollectionTierUpEvent.getHandlerList(), event.handlers)
        assertEquals(2, event.newLevel)
        assertEquals(1, event.previousTier)
    }
}
