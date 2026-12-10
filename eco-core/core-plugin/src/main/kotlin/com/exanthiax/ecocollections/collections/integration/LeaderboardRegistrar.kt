package com.exanthiax.ecocollections.collections.integration

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.leaderboard.LeaderboardService
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards
import wiki.ecohub.modules.leaderboards.placeholder.registerCategoryTopPlaceholders
import wiki.ecohub.modules.leaderboards.placeholder.registerStandardPlaceholders
import wiki.ecohub.modules.leaderboards.placeholder.registerTopPlaceholders
import wiki.ecohub.ui.text.formatEco
import java.util.UUID

/**
 * Registers every leaderboard and its placeholders, after unregistering the old ones so a renamed
 * or deleted collection leaves nothing behind. With `leaderboards.enabled` off, only the totals
 * leaderboard is registered, and it ranks nobody. Players with no count are left off a collection's
 * leaderboard, which also keeps them out of its percentile denominator. Total tiers take one bulk
 * read per collection.
 */
class LeaderboardRegistrar(
    private val plugin: EcoPlugin,
    private val collections: CollectionService,
    private val store: ProgressStore,
    private val leaderboards: LeaderboardService
) {
    private val enabled: Boolean
        get() = plugin.configYml.getBool("leaderboards.enabled")

    fun register() {
        Leaderboards.unregisterAll(plugin)

        val emptyPosition = plugin.langYml.getString("top.empty-position").formatEco()
        val boards = if (enabled) {
            collections.getCollections().associate { it.id to collectionLeaderboard(it, emptyPosition) }
        } else {
            emptyMap()
        }
        val totals = Leaderboards.register(plugin, "total_tiers") { players ->
            if (enabled) totalTiers(players) else emptyMap()
        }

        leaderboards.replace(boards, totals)

        if (enabled) {
            totals.registerTopPlaceholders(plugin, emptyPosition, listOf("tiers", "amount"))
            registerCategoryTopPlaceholders(plugin, emptyPosition, listOf("count", "amount")) { id ->
                collections.getCollection(id)?.let(leaderboards::boardOf)
            }
        }
    }

    private fun collectionLeaderboard(collection: Collection, emptyPosition: String): Leaderboard =
        Leaderboards.ofKey(plugin, collection.id, collection.keys.count).apply {
            registerStandardPlaceholders(
                plugin = plugin,
                prefix = "${collection.id}_leaderboard",
                emptyText = emptyPosition
            ) { value -> value.toLong().toString() }
        }

    private fun totalTiers(players: Set<UUID>): Map<UUID, Double> {
        val totals = HashMap<UUID, Double>()

        for (collection in collections.getCollections()) {
            for ((player, tier) in store.tiers(players, collection)) {
                totals.merge(player, tier.toDouble(), Double::plus)
            }
        }

        return totals.filterValues { it > 0.0 }
    }
}
