package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.collections.service.CollectionService
import org.bukkit.OfflinePlayer

/** A player's progress across every collection. */
class TotalsService(
    private val collections: CollectionService,
    private val store: ProgressStore,
    private val unlocks: UnlockService
) {
    fun totalTiers(player: OfflinePlayer): Int = collections.getCollections().sumOf { store.tier(player, it.keys) }

    fun completedCount(player: OfflinePlayer): Int =
        collections.getCollections().count { store.isCompleted(player, it) }

    fun unlockedCount(player: OfflinePlayer): Int =
        collections.getCollections().count { unlocks.isUnlocked(player, it) }
}
