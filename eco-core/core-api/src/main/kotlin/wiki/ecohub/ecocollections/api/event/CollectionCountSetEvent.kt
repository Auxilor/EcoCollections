package wiki.ecohub.ecocollections.api.event

import wiki.ecohub.ecocollections.api.collection.Collection
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a count is set directly, by a command or the API, with the tier and completion that
 * count reaches. Asynchronous when fired off a server thread, as Bukkit requires.
 *
 * @property player The player whose count was set.
 * @property collection The collection.
 * @property previousCount The count before.
 * @property count The new count.
 * @property tier The tier the new count reaches.
 * @param isAsync Whether the event is fired off a server thread.
 */
class CollectionCountSetEvent(
    val player: OfflinePlayer,
    val collection: Collection,
    val previousCount: Double,
    val count: Double,
    val tier: Int,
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
