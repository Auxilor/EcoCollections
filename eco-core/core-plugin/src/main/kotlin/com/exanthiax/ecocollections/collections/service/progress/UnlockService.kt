package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.api.event.PlayerCollectionUnlockEvent
import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.core.event.EventDispatcher
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Unlocking collections. A collection with no unlock conditions is always unlocked. */
class UnlockService(
    private val store: ProgressStore,
    private val events: EventDispatcher,
    private val feedback: ProgressFeedback
) {
    fun isUnlocked(player: OfflinePlayer, collection: Collection): Boolean =
        !collection.rules.unlock.isConfigured || store.isUnlocked(player, collection)

    /** Unlocks [collection] if [player] meets its unlock conditions. @return If it is unlocked afterwards. */
    fun tryUnlock(player: Player, collection: Collection): Boolean = when {
        store.isUnlocked(player, collection) -> true
        !collection.rules.unlock.isMet(player) -> false
        else -> forceUnlock(player, collection)
    }

    /**
     * Unlocks [collection] without checking its unlock conditions. Still fires
     * [PlayerCollectionUnlockEvent], so every unlock path can be vetoed by the same listener.
     *
     * @return If it is unlocked afterwards.
     */
    fun forceUnlock(player: Player, collection: Collection): Boolean = when {
        store.isUnlocked(player, collection) -> {
            true
        }

        !events.dispatch(PlayerCollectionUnlockEvent(player, collection)) -> {
            false
        }

        else -> {
            store.setUnlocked(player, collection)
            feedback.unlocked(player, collection)
            true
        }
    }

    /** Unlocks [collection] for an offline player, with no event and no messages. */
    fun unlockOffline(player: OfflinePlayer, collection: Collection) {
        store.setUnlocked(player, collection)
    }
}
