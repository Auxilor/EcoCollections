package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.display.MenuNavigation
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

/**
 * Opens a group's menu for a player, for consoles, NPCs and other menus to send players
 * straight to a group, hidden or not. The group's permission still applies to the player.
 */
internal fun CommandBuilder<CommandSender>.openCommand(
    services: CommandServices,
    navigation: MenuNavigation
) = subcommand(
    name = "open",
    permission = "ecocollections.command.open"
) {
    executes {
        if (args.size < 2) {
            reject("&cUsage: /ecocollections open <player> <group>")
        }

        val target = onlineTarget(args[0])
        val group = group(services, args[1].lowercase())

        if (!group.canAccess(target)) {
            reject(message("commands.group-no-permission", "player" to target.name, "group" to group.name))
        }

        target.runOwned(plugin) { navigation.openGroupMenu(target, group) }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.groupIds()
            else -> emptyList()
        }
    }
}
