package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.display.MenuNavigation
import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.collectionsCommand(services: CommandServices, navigation: MenuNavigation) = command(
    name = "collections",
    permission = "ecocollections.command.collections"
) {
    topCommand(this@collectionsCommand, services)

    executes {
        val player = sender as? Player ?: fail("not-player")
        val groupId = args.firstOrNull()

        if (groupId == null) {
            navigation.openCollectionsMenu(player)
        } else {
            val group = group(services, groupId.lowercase())

            if (!group.canAccess(player)) {
                fail("no-permission")
            }

            navigation.openGroupMenu(player, group)
        }
    }

    completes {
        val player = sender as? Player

        if (args.size != 1 || player == null) {
            emptyList()
        } else {
            services.groups.getGroups().filter { it.canAccess(player) }.map { it.id }
        }
    }
}
