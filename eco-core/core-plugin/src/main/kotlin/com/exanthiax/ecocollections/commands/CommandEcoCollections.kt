package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.display.MenuNavigation
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.StringUtils

internal fun EcoPlugin.ecoCollectionsCommand(services: CommandServices, navigation: MenuNavigation) = command(
    name = "ecocollections",
    permission = "ecocollections.command.ecocollections"
) {
    giveCommand(services)
    setCommand(services)
    resetCommand(services)
    unlockCommand(services)
    reloadSubcommand(
        "ecocollections.command.reload",
        "count" to { services.collections.getCollections().size },
        key = "commands.reloaded"
    )
    leaderboardCommand(services)
    openCommand(services, navigation)

    executes {
        sender.sendMessage(
            StringUtils.format("&eEcoCollections &7- Subcommands: give, set, reset, unlock, reload, leaderboard, open")
        )
    }
}
