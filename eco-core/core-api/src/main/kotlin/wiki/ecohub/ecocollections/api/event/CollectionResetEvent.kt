package wiki.ecohub.ecocollections.api.event

import wiki.ecohub.ecocollections.api.collection.Collection
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's count, tier, completion and unlock in a collection go back to their
 * defaults. Asynchronous when fired off a server thread, as Bukkit requires.
 *
 * @property player The player whose progress was reset.
 * @property collection The collection.
 * @param isAsync Whether the event is fired off a server thread.
 */
class CollectionResetEvent(
    val player: OfflinePlayer,
    val collection: Collection,
    isAsync: Boolean
) : Event(isAsync) {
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
