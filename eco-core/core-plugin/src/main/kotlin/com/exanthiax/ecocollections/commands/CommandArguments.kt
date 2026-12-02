package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.collections.Collection
import com.exanthiax.ecocollections.collections.Collections
import com.exanthiax.ecocollections.groups.CollectionGroup
import com.exanthiax.ecocollections.groups.CollectionGroups
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandContext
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

internal fun CommandContext<*>.knownTarget(name: String): OfflinePlayer {
    @Suppress("DEPRECATION")
    val target = Bukkit.getOfflinePlayer(name)

    if (!target.hasPlayedBefore() && !target.isOnline) {
        reject(noSuchPlayer(name))
    }

    return target
}

internal fun CommandContext<*>.collection(id: String): Collection =
    Collections.getByID(id)
        ?: reject(plugin.langYml.getString("commands.no-such-collection").replace(oldValue = "%id%", newValue = id))

internal fun CommandContext<*>.group(id: String): CollectionGroup =
    CollectionGroups.getByID(id)
        ?: reject(plugin.langYml.getString("commands.no-such-group").replace(oldValue = "%id%", newValue = id))

private fun CommandContext<*>.noSuchPlayer(name: String): String =
    plugin.langYml.getString("commands.no-such-player").replace(oldValue = "%name%", newValue = name)

internal fun collectionIds(): List<String> = Collections.values().map { it.id }

internal fun groupIds(): List<String> = CollectionGroups.values().map { it.id }
