package com.exanthiax.ecocollections.api.event

import com.exanthiax.ecocollections.api.collection.Collection
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player unlocks a collection, by its conditions, an effect or a command. Cancelling keeps it locked. */
class PlayerCollectionUnlockEvent(
    player: Player,
    /** The collection unlocked. */
    val collection: Collection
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
