package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.leaderboard.LeaderboardService
import org.bukkit.OfflinePlayer

/** Admin changes to a player's progress. They fire no events and give no rewards. */
class ProgressAdminService(
    private val store: ProgressStore,
    private val leaderboards: LeaderboardService
) {
    /** Sets the count, and the tier and completion it reaches. */
    fun setCount(player: OfflinePlayer, collection: Collection, count: Double) {
        val tier = collection.rules.requirements.tierFor(count)

        store.setCount(player, collection, count)
        store.setTier(player, collection, tier)
        store.setCompleted(player, collection, tier == collection.maxTier)
        leaderboards.refresh(collection)
    }

    /** Sets the count to what reaches [tier], clamped between 0 and the max tier. */
    fun setTier(player: OfflinePlayer, collection: Collection, tier: Int) {
        val clamped = tier.coerceIn(minimumValue = 0, maximumValue = collection.maxTier)

        setCount(player, collection, collection.rules.requirements.countFor(clamped))
    }

    /** Count, tier, completion and unlock back to their defaults. */
    fun reset(player: OfflinePlayer, collection: Collection) {
        store.reset(player, collection)
        leaderboards.refresh(collection)
    }
}
