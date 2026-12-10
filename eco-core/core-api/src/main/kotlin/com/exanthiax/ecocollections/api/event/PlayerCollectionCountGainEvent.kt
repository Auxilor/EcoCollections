package com.exanthiax.ecocollections.api.event

import com.exanthiax.ecocollections.api.collection.Collection
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * Fired when a player is about to gain progress in a collection. Listeners may change [amount] or
 * cancel the gain.
 *
 * @param player The player gaining progress.
 * @property collection The collection.
 * @property amount The amount to add; changeable by listeners.
 */
open class PlayerCollectionCountGainEvent(
    player: Player,
    val collection: Collection,
    var amount: Double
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
