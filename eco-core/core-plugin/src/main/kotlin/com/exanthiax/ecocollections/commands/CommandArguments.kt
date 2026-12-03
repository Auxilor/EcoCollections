package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.groups.service.CollectionGroup
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.game.entity.player.findKnownPlayer
import wiki.ecohub.ui.text.StringUtils

/**
 * The lang string [key] with [replacements], colour codes translated.
 */
internal fun CommandContext<*>.message(key: String, vararg replacements: Pair<String, String>): String =
    StringUtils.format(
        replacements.fold(plugin.langYml.getString(key)) { text, (placeholder, value) ->
            text.replace(oldValue = "%$placeholder%", newValue = value)
        }
    )

internal fun CommandContext<*>.onlineTarget(name: String): Player =
    Bukkit.getPlayer(name) ?: reject(noSuchPlayer(name))

internal fun CommandContext<*>.knownTarget(name: String): OfflinePlayer =
    findKnownPlayer(name) ?: reject(noSuchPlayer(name))

internal fun CommandContext<*>.collection(services: CommandServices, id: String): Collection =
    services.collections.getCollection(id)
        ?: reject(plugin.langYml.getString("commands.no-such-collection").replace(oldValue = "%id%", newValue = id))

internal fun CommandContext<*>.group(services: CommandServices, id: String): CollectionGroup =
    services.groups.getGroup(id)
        ?: reject(plugin.langYml.getString("commands.no-such-group").replace(oldValue = "%id%", newValue = id))

private fun CommandContext<*>.noSuchPlayer(name: String): String =
    plugin.langYml.getString("commands.no-such-player").replace(oldValue = "%name%", newValue = name)

internal fun CommandServices.collectionIds(): List<String> = collections.getCollections().map { it.id }

internal fun CommandServices.groupIds(): List<String> = groups.getGroups().map { it.id }
