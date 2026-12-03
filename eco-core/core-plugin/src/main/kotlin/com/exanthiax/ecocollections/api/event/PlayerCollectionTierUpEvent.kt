package com.exanthiax.ecocollections.api.event

import com.exanthiax.ecocollections.collections.Collection
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import wiki.ecohub.modules.progression.LevelUpEvent

class PlayerCollectionTierUpEvent(
    player: Player,
    val collection: Collection,
    val previousTier: Int,
    val tier: Int
) : PlayerEvent(player), Cancellable, LevelUpEvent<Collection> {
    override val levelled: Collection
        get() = collection

    override val newLevel: Int
        get() = tier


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
