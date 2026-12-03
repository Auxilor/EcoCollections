package com.exanthiax.ecocollections.collections.integration

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import com.exanthiax.ecocollections.collections.service.progress.TotalsService
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import com.exanthiax.ecocollections.core.placeholders.PlaceholderSource
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.toNumeral
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder

/** `%ecocollections_*%` for each collection, and the totals across every collection. */
class CollectionPlaceholders(
    private val collections: CollectionService,
    private val store: ProgressStore,
    private val unlocks: UnlockService,
    private val totals: TotalsService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        collections.getCollections().flatMap { placeholdersFor(plugin, it) } + totalPlaceholders(plugin)

    private fun placeholdersFor(plugin: EcoPlugin, collection: Collection): List<Placeholder> {
        val id = collection.id
        val requirements = collection.rules.requirements

        return listOf(
            PlayerPlaceholder(plugin, id) { player -> store.tier(player, collection.keys).toString() },
            PlayerPlaceholder(plugin, "${id}_numeral") { player -> store.tier(player, collection.keys).toNumeral() },
            PlayerPlaceholder(plugin, "${id}_count") { player -> store.count(player, collection).toLong().toString() },
            PlayerPlaceholder(plugin, "${id}_required") { player ->
                requirements.nextCount(store.tier(player, collection.keys))?.toString()
                    ?: plugin.langYml.getString("placeholders.max-tier")
            },
            PlayerPlaceholder(plugin, "${id}_percent") { player ->
                requirements.percentToNext(store.tier(player, collection.keys), store.count(player, collection))
                    .toString()
            },
            PlayerPlaceholder(plugin, "${id}_max_tier") { _ -> collection.maxTier.toString() },
            PlayerPlaceholder(plugin, "${id}_max_tier_numeral") { _ -> collection.maxTier.toNumeral() },
            PlayerPlaceholder(plugin, "${id}_completed") { player ->
                plugin.langYml.getString("placeholders.completed-${store.isCompleted(player, collection)}")
            },
            PlayerPlaceholder(plugin, "${id}_unlocked") { player ->
                plugin.langYml.getString("placeholders.unlocked-${unlocks.isUnlocked(player, collection)}")
            },
            PlayerPlaceholder(plugin, "${id}_name") { _ -> collection.name }
        )
    }

    private fun totalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerPlaceholder(plugin, "total_tiers") { player -> totals.totalTiers(player).toString() },
        PlayerPlaceholder(plugin, "completed_count") { player -> totals.completedCount(player).toString() },
        PlayerPlaceholder(plugin, "unlocked_count") { player -> totals.unlockedCount(player).toString() }
    )
}
