package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.groups.CollectionGroups
import com.exanthiax.ecocollections.gui.GroupGUI
import com.exanthiax.ecocollections.plugin
import com.exanthiax.ecocollections.runOwned
import com.willfp.eco.core.command.impl.Subcommand
import com.willfp.eco.util.StringUtils
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender

/**
 * Opens a group's menu for a player, for consoles, NPCs and other menus to send players
 * straight to a group, hidden or not. The group's permission still applies to the player.
 */
object SubcommandOpen : Subcommand(
    plugin,
    "open",
    "ecocollections.command.open",
    false
) {
    override fun onExecute(sender: CommandSender, args: List<String>) {
        val target = args.getOrNull(0)?.let { Bukkit.getPlayerExact(it) }
        val group = args.getOrNull(1)?.let { CollectionGroups.getByID(it.lowercase()) }

        val message = when {
            args.size < 2 -> {
                "&cUsage: /ecocollections open <player> <group>"
            }
            target == null -> {
                plugin.langYml.getString("commands.no-such-player")
                    .replace(oldValue = "%name%", newValue = args[0])
            }
            group == null -> {
                plugin.langYml.getString("commands.no-such-group")
                    .replace(oldValue = "%id%", newValue = args[1])
            }
            !group.canAccess(target) -> {
                plugin.langYml.getString("commands.group-no-permission")
                    .replace(oldValue = "%player%", newValue = target.name)
                    .replace(oldValue = "%group%", newValue = group.name)
            }
            else -> {
                target.runOwned { GroupGUI.open(target, group) }
                null
            }
        }

        message?.let { sender.sendMessage(StringUtils.format(it)) }
    }

    override fun tabComplete(sender: CommandSender, args: List<String>): List<String> {
        return when (args.size) {
            1 -> Bukkit.getOnlinePlayers().map { it.name }
                .filter { it.lowercase().startsWith(args[0].lowercase()) }
            2 -> CollectionGroups.values().map { it.id }
                .filter { it.startsWith(args[1].lowercase()) }
            else -> emptyList()
        }
    }
}
