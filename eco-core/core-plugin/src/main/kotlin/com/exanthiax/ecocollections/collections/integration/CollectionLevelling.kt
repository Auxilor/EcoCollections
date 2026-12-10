package com.exanthiax.ecocollections.collections.integration

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.progress.CollectionCountGainEvent
import com.exanthiax.ecocollections.collections.service.progress.CollectionTierUpEvent
import com.exanthiax.ecocollections.collections.service.progress.ProgressService
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.progression.level.LevelledKind
import wiki.ecohub.rules.counter.Accumulator

/**
 * Collections as a levelled kind, levelling in tiers through count: `has_collection_tier`
 * (still also `collection_tier_at_least`), `tier_up_collection`, `gain_collection_count`,
 * `give_collection_count` and `collection_count_multiplier`.
 */
class CollectionLevelling(
    private val collections: CollectionService,
    private val store: ProgressStore,
    private val progress: ProgressService
) : LevelledKind<Collection>(
    name = "collection",
    plural = "collections",
    levelUpEvent = CollectionTierUpEvent::class.java,
    xpGainEvent = CollectionCountGainEvent::class.java,
    levelWord = "tier",
    xpWord = "count",
    oldIds = mapOf("has_collection_tier" to setOf("collection_tier_at_least"))
) {
    override fun get(id: String): Collection? = collections.getCollection(id)

    override fun all(): List<Collection> = collections.getCollections()

    override fun levelOf(player: Player, levelled: Collection): Int = store.tier(player, levelled.keys)

    override fun giveXp(player: Player, levelled: Collection, amount: Double) {
        progress.giveCount(player, levelled, amount)
    }

    /** Gives [collection] the count from its count methods, for players who [can gain][canGain] it. */
    fun countAccumulator(plugin: EcoPlugin, collection: Collection, canGain: (Player) -> Boolean): Accumulator =
        xpAccumulator(plugin, canGain = canGain) { player, count -> giveXp(player, collection, count) }
}
