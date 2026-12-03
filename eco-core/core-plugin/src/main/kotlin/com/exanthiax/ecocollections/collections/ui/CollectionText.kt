package com.exanthiax.ecocollections.collections.ui

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.leaderboard.LeaderboardService
import com.exanthiax.ecocollections.core.text.replaceEach
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.toNumeral

/** Collection lore text: the tier placeholders and the leaderboard rank line. */
class CollectionText(
    private val plugin: EcoPlugin,
    private val leaderboards: LeaderboardService
) {
    /** [text] with the placeholders for a player at [tier] with [count]. */
    fun fill(text: String, collection: Collection, tier: Int, count: Double): String {
        val requirements = collection.rules.requirements
        val maxTier = collection.maxTier
        val previousTier = (tier - 1).coerceAtLeast(0)
        val nextTier = (tier + 1).coerceAtMost(maxTier)

        val required = requirements.nextCount(tier)?.toString()
            ?: plugin.langYml.getString("placeholders.max-tier")

        return text.replaceEach(
            "%tier%" to tier.toString(),
            "%tier_numeral%" to tier.toNumeral(),
            "%previous_tier%" to previousTier.toString(),
            "%previous_tier_numeral%" to previousTier.toNumeral(),
            "%next_tier%" to nextTier.toString(),
            "%next_tier_numeral%" to nextTier.toNumeral(),
            "%max_tier%" to maxTier.toString(),
            "%max_tier_numeral%" to maxTier.toNumeral(),
            "%count%" to count.toLong().toString(),
            "%required%" to required,
            "%percent%" to requirements.percentToNext(tier, count).toString(),
            "%collection_name%" to collection.name
        )
    }

    /** [player]'s place on [collection]'s leaderboard, from the `leaderboard-rank-*` lang lines. */
    fun rankLine(player: Player, collection: Collection): String {
        val rank = leaderboards.rank(player, collection)

        return when {
            rank.isExact -> plugin.langYml.getString("leaderboard-rank-exact")
                .replace(oldValue = "%rank%", newValue = rank.rank?.toString().orEmpty())

            rank.isPercent -> plugin.langYml.getString("leaderboard-rank-percent")
                .replace(oldValue = "%percent%", newValue = rank.percent?.toString().orEmpty())

            else -> plugin.langYml.getString("leaderboard-rank-unranked")
        }
    }
}
