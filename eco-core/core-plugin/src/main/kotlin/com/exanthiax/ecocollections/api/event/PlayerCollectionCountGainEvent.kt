package com.exanthiax.ecocollections.api.event

import com.exanthiax.ecocollections.collections.Collection
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import wiki.ecohub.modules.progression.XpGainEvent

/**
 * Fired when a player is about to gain progress in a collection. Listeners may change [amount] or
 * cancel the gain.
 */
class PlayerCollectionCountGainEvent(
    player: Player,
    val collection: Collection,
    var amount: Double
) : PlayerEvent(player), Cancellable, XpGainEvent<Collection> {
    override val levelled: Collection
        get() = collection

    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }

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
