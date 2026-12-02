package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.EcoCollectionsPlugin
import com.exanthiax.ecocollections.collections.Collections
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.ui.text.StringUtils

internal fun EcoCollectionsPlugin.ecoCollectionsCommand() = command(
    name = "ecocollections",
    permission = "ecocollections.command.ecocollections"
) {
    giveCommand()
    setCommand()
    resetCommand()
    unlockCommand()
    reloadSubcommand(
        "ecocollections.command.reload",
        "count" to { Collections.values().size },
        key = "commands.reloaded"
    )
    leaderboardCommand()
    openCommand()

    executes {
        sender.sendMessage(
            StringUtils.format("&eEcoCollections &7- Subcommands: give, set, reset, unlock, reload, leaderboard, open")
        )
    }
}
