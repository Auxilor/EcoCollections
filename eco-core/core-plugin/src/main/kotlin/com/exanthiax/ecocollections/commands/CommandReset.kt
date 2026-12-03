package com.exanthiax.ecocollections.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext

internal fun CommandBuilder<CommandSender>.resetCommand(services: CommandServices) = subcommand(
    name = "reset",
    permission = "ecocollections.command.reset"
) {
    executes {
        reset(services)
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> listOf("all") + services.collectionIds()
            else -> emptyList()
        }
    }
}

private fun CommandContext<CommandSender>.reset(services: CommandServices) {
    if (args.size < 2) {
        reject("&cUsage: /ecocollections reset <player> <collection|all>")
    }

    val target = knownTarget(args[0])
    val all = args[1].equals("all", ignoreCase = true)
    val collections = if (all) {
        services.collections.getCollections()
    } else {
        listOf(collection(services, args[1].lowercase()))
    }

    for (collection in collections) {
        services.admin.reset(target, collection)
    }

    sender.sendMessage(
        message(
            "commands.reset-success",
            "player" to (target.name ?: args[0]),
            "collection" to if (all) "all collections" else collections.first().name
        )
    )
}
