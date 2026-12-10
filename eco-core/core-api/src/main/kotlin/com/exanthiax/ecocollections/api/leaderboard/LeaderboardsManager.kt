package com.exanthiax.ecocollections.api.leaderboard

import com.exanthiax.ecocollections.api.collection.Collection
import org.bukkit.OfflinePlayer

/** Each collection's count leaderboard and the total tiers leaderboard, refreshed on a schedule by eco. */
interface LeaderboardsManager {
    /** `leaderboards.enabled`; while off, every other function returns null. */
    fun isEnabled(): Boolean

    /** [player]'s place on [collection]'s leaderboard, from 1; null when unranked. */
    fun getPosition(player: OfflinePlayer, collection: Collection): Int?

    /** Who holds [position] on [collection]'s leaderboard, from 1; null when nobody does. */
    fun getTop(collection: Collection, position: Int): OfflinePlayer?

    /** [player]'s place on the total tiers leaderboard, from 1; null when unranked. */
    fun getTotalPosition(player: OfflinePlayer): Int?

    /** Who holds [position] on the total tiers leaderboard, from 1; null when nobody does. */
    fun getTotalTop(position: Int): OfflinePlayer?
}
