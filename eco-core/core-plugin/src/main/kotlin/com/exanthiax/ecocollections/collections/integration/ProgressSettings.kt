package com.exanthiax.ecocollections.collections.integration

import org.bukkit.GameMode
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.protection.ExternalAFKService

/** The `collections` section of config.yml, read live so a reload applies. */
class ProgressSettings(private val plugin: EcoPlugin) {
    val manualCollect: Boolean
        get() = plugin.configYml.getBool("collections.manual-collect-mode.enabled")

    val preventOverCount: Boolean
        get() = plugin.configYml.getBool("collections.manual-collect-mode.prevent-over-count")

    val warnOnMissingDupeFilter: Boolean
        get() = plugin.configYml.getBool("collections.warn-on-missing-dupe-filter")

    /** If [player] can gain progress: not in a disabled world, and not creative or AFK when those are prevented. */
    fun canGain(player: Player): Boolean {
        val config = plugin.configYml
        val disabledWorld = player.world.name in config.getStrings("collections.disabled-worlds")
        val creative = config.getBool("collections.prevent-while-creative") && player.gameMode in NO_PROGRESS_MODES
        val afk = config.getBool("collections.prevent-while-afk") && ExternalAFKService.isAfk(player)

        return !disabledWorld && !creative && !afk
    }

    private companion object {
        val NO_PROGRESS_MODES = setOf(GameMode.CREATIVE, GameMode.SPECTATOR)
    }
}
