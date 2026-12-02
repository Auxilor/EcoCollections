package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.EcoCollectionsPlugin
import com.exanthiax.ecocollections.groups.CollectionGroups
import com.exanthiax.ecocollections.gui.CollectionsGUI
import com.exanthiax.ecocollections.gui.GroupGUI
import org.bukkit.entity.Player
import wiki.ecohub.core.command.command

internal fun EcoCollectionsPlugin.collectionsCommand() = command(
    name = "collections",
    permission = "ecocollections.command.collections"
) {
    topCommand()

    executes {
        val player = sender as? Player ?: fail("not-player")
        val groupId = args.firstOrNull()

        if (groupId == null) {
            CollectionsGUI.open(player)
        } else {
            val group = group(groupId.lowercase())

            if (!group.canAccess(player)) {
                fail("no-permission")
            }

            GroupGUI.open(player, group)
        }
    }

    completes {
        val player = sender as? Player

        if (args.size != 1 || player == null) {
            emptyList()
        } else {
            CollectionGroups.values().filter { it.canAccess(player) }.map { it.id }
        }
    }
}
