package com.exanthiax.ecocollections.commands

import com.willfp.eco.core.command.impl.PluginCommand
import com.exanthiax.ecocollections.groups.CollectionGroups
import com.exanthiax.ecocollections.gui.CollectionsGUI
import com.exanthiax.ecocollections.gui.GroupGUI
import com.exanthiax.ecocollections.plugin
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

object CommandCollections : PluginCommand(
    plugin,
    "collections",
    "ecocollections.command.collections",
    false
) {
    init {
        this.addSubcommand(CommandTop)
    }

    override fun onExecute(sender: CommandSender, args: List<String>) {
        if (sender !is Player) {
            sender.sendMessage(plugin.langYml.getMessage("not-player"))
            return
        }
        val groupId = args.firstOrNull()
        val group = groupId?.let { CollectionGroups.getByID(it.lowercase()) }

        when {
            groupId == null -> CollectionsGUI.open(sender)
            group == null -> sender.sendMessage(
                plugin.langYml.getFormattedString("commands.no-such-group")
                    .replace(oldValue = "%id%", newValue = groupId)
            )
            !group.canAccess(sender) -> sender.sendMessage(plugin.langYml.getMessage("no-permission"))
            else -> GroupGUI.open(sender, group)
        }
    }

    override fun tabComplete(sender: CommandSender, args: List<String>): List<String> {
        if (args.size != 1 || sender !is Player) {
            return emptyList()
        }

        return CollectionGroups.values()
            .asSequence()
            .filter { it.canAccess(sender) }
            .map { it.id }
            .filter { it.startsWith(args[0].lowercase()) }
            .toList()
    }
}
