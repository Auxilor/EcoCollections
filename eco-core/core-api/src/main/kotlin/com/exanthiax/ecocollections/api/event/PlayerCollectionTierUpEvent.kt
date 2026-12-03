package com.exanthiax.ecocollections.api.event

import com.exanthiax.ecocollections.api.collection.Collection
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player reaches [tier] in a collection. Cancelling stops the climb at [previousTier]. */
open class PlayerCollectionTierUpEvent(
    player: Player,
    val collection: Collection,
    val previousTier: Int,
    val tier: Int
) : PlayerEvent(player), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = getHandlerList()

    companion object {
        private val handlers = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = handlers
    }
}
