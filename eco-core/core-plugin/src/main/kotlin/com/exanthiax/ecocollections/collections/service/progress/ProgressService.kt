package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.api.event.PlayerCollectionCompleteEvent
import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.core.event.EventDispatcher
import org.bukkit.entity.Player

/** Players gaining count in collections, climbing tiers and completing them. */
class ProgressService(
    private val store: ProgressStore,
    private val unlocks: UnlockService,
    private val events: EventDispatcher,
    private val rewards: RewardService,
    private val feedback: ProgressFeedback
) {
    /**
     * Gives [amount] count as count methods and manual collecting do: unlocks the collection first
     * if its conditions are met, then checks its conditions and fires [CollectionCountGainEvent].
     */
    fun giveCount(player: Player, collection: Collection, amount: Double) {
        if (amount <= 0 || !unlocks.tryUnlock(player, collection) || !collection.rules.progress.isMet(player)) {
            return
        }

        val event = CollectionCountGainEvent(player, collection, amount)

        if (events.dispatch(event) && event.amount > 0) {
            grant(player, collection, event.amount)
        }
    }

    private fun grant(player: Player, collection: Collection, amount: Double) {
        val count = store.count(player, collection) + amount
        store.setCount(player, collection, count)
        feedback.countGained(player, collection, amount)

        val previousTier = store.tier(player, collection.keys)
        val newTier = collection.rules.requirements.tierFor(count)

        if (newTier == previousTier) {
            return
        }

        var committed = previousTier

        for (tier in previousTier + 1..newTier) {
            if (!events.dispatch(CollectionTierUpEvent(player, collection, tier - 1, tier))) {
                break
            }

            store.setTier(player, collection, tier)
            committed = tier
            rewards.tierReached(player, collection, tier)
            feedback.tierReached(player, collection, tier - 1, tier)
        }

        if (committed == collection.maxTier && !store.isCompleted(player, collection)) {
            complete(player, collection)
        }
    }

    private fun complete(player: Player, collection: Collection) {
        if (events.dispatch(PlayerCollectionCompleteEvent(player, collection))) {
            store.setCompleted(player, collection, true)
            rewards.completed(player, collection)
            feedback.completed(player, collection)
        }
    }
}
