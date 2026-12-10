package com.exanthiax.ecocollections.api.event

import com.exanthiax.ecocollections.api.collection.Collection
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's count, tier, completion and unlock in a collection go back to their
 * defaults. Asynchronous when fired off a server thread, as Bukkit requires.
 *
 * @property player The player whose progress was reset.
 * @property collection The collection.
 */
@Suppress("F010")
class CollectionResetEvent(
    val player: OfflinePlayer,
    val collection: Collection
) : Event(!Bukkit.isPrimaryThread()) {
    override fun getHandlers(): HandlerList = HANDLERS

    /** Bukkit handler list holder. */
    companion object {
        private val HANDLERS = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
