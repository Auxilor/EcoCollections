package com.exanthiax.ecocollections.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.ui.text.StringUtils

internal fun CommandBuilder<CommandSender>.leaderboardCommand(services: CommandServices) = subcommand(
    name = "leaderboard",
    permission = "ecocollections.command.leaderboard"
) {
    executes {
        if (args.firstOrNull()?.lowercase() != "refresh") {
            reject("&cUsage: /ecocollections leaderboard refresh [collection]")
        }

        val collection = args.getOrNull(1)?.let { collection(services, it.lowercase()) }

        services.leaderboards.refreshAll(collection?.let { listOf(it) } ?: services.collections.getCollections())

        val reply = if (collection == null) {
            "&aRefreshed all leaderboards."
        } else {
            "&aRefreshed leaderboard for &e${collection.name}&a."
        }

        sender.sendMessage(StringUtils.format(reply))
    }

    completes {
        when (args.size) {
            1 -> listOf("refresh")
            2 -> services.collectionIds()
            else -> emptyList()
        }
    }
}
