package com.exanthiax.ecocollections.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.command.TopListing
import wiki.ecohub.modules.leaderboards.command.topSubcommand

/**
 * `top [page]` shows the totals leaderboard, `top <collection> [page]` one collection's.
 */
internal fun CommandBuilder<CommandSender>.topCommand(plugin: EcoPlugin, services: CommandServices) {
    topSubcommand(
        permission = "ecocollections.command.top",
        invalidKey = "commands.no-such-collection",
        ids = services::collectionIds,
        listing = { id ->
            services.collections.getCollection(id)?.let { amounts(services.leaderboards.boardOf(it), it.name) }
        },
        defaultListing = {
            amounts(services.leaderboards.totals, plugin.langYml.getString("top.totals-name"))
        }
    )
}

private fun amounts(leaderboard: Leaderboard?, name: String) = TopListing(leaderboard, mapOf("collection" to name)) {
    mapOf("value" to it.value.toLong().toString())
}
