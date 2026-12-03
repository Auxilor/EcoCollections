package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.api.collection.Collection as CollectionApi
import com.exanthiax.ecocollections.api.progress.CollectionProgressManager
import com.exanthiax.ecocollections.api.progress.ProgressTotals
import com.exanthiax.ecocollections.collections.service.CollectionService
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' counts, tiers, completions and unlocks, for the API. */
class CollectionProgressService(
    private val collections: CollectionService,
    private val store: ProgressStore,
    private val progress: ProgressService,
    private val unlocks: UnlockService,
    private val admin: ProgressAdminService,
    private val totals: TotalsService
) : CollectionProgressManager {
    override fun getCount(player: OfflinePlayer, collection: CollectionApi): Double =
        store.count(player, collections.loaded(collection))

    override fun getTier(player: OfflinePlayer, collection: CollectionApi): Int =
        store.tier(player, collections.loaded(collection).keys)

    override fun isCompleted(player: OfflinePlayer, collection: CollectionApi): Boolean =
        store.isCompleted(player, collections.loaded(collection))

    override fun isUnlocked(player: OfflinePlayer, collection: CollectionApi): Boolean =
        unlocks.isUnlocked(player, collections.loaded(collection))

    override fun giveCount(player: Player, collection: CollectionApi, amount: Double) {
        progress.giveCount(player, collections.loaded(collection), amount)
    }

    override fun unlock(player: Player, collection: CollectionApi): Boolean =
        unlocks.forceUnlock(player, collections.loaded(collection))

    override fun setCount(player: OfflinePlayer, collection: CollectionApi, count: Double) {
        admin.setCount(player, collections.loaded(collection), count)
    }

    override fun setTier(player: OfflinePlayer, collection: CollectionApi, tier: Int) {
        admin.setTier(player, collections.loaded(collection), tier)
    }

    override fun reset(player: OfflinePlayer, collection: CollectionApi) {
        admin.reset(player, collections.loaded(collection))
    }

    override fun getTotals(player: OfflinePlayer): ProgressTotals = ProgressTotals(
        tiers = totals.totalTiers(player),
        completed = totals.completedCount(player),
        unlocked = totals.unlockedCount(player)
    )
}
