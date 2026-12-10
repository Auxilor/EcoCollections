package com.exanthiax.ecocollections.api.event

import com.exanthiax.ecocollections.api.collection.Collection
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player reaches [tier] in a collection. Cancelling stops the climb at [previousTier]. */
open class PlayerCollectionTierUpEvent(
    player: Player,
    /** The collection. */
    val collection: Collection,
    /** The tier before. */
    val previousTier: Int,
    /** The tier reached. */
    val tier: Int
) : PlayerEvent(player), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = getHandlerList()

    /** Bukkit handler list holder. */
    companion object {
        private val handlers = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlers
    }
}
