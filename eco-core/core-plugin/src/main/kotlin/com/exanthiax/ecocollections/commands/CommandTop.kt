package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.collections.Collections
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.modules.leaderboards.Leaderboard
import wiki.ecohub.modules.leaderboards.TopListing
import wiki.ecohub.modules.leaderboards.topSubcommand
import com.exanthiax.ecocollections.plugin as ecoCollections

/**
 * `top [page]` shows the totals leaderboard, `top <collection> [page]` one collection's.
 */
internal fun CommandBuilder<CommandSender>.topCommand() {
    topSubcommand(
        permission = "ecocollections.command.top",
        invalidKey = "commands.no-such-collection",
        ids = ::collectionIds,
        listing = { id -> Collections.getByID(id)?.let { amounts(it.leaderboard, it.name) } },
        defaultListing = {
            amounts(ecoCollections.totalsLeaderboard, ecoCollections.langYml.getString("top.totals-name"))
        }
    )
}

private fun amounts(leaderboard: Leaderboard?, name: String) = TopListing(leaderboard, mapOf("collection" to name)) {
    mapOf("value" to it.value.toLong().toString())
}
