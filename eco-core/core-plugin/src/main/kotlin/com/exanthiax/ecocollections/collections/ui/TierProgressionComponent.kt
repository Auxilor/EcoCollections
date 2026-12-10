package com.exanthiax.ecocollections.collections.ui

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.menus.component.LevelComponent
import wiki.ecohub.modules.menus.component.LevelState
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.ui.text.StringUtils
import kotlin.math.ceil

/** One icon per tier, laid out by `gui.detail.progression-slots.pattern`. */
class TierProgressionComponent(
    private val plugin: EcoPlugin,
    private val store: ProgressStore,
    private val collection: Collection
) : LevelComponent() {
    override val pattern: List<String> = plugin.configYml.getStrings("gui.detail.progression-slots.pattern")

    override val maxLevel = collection.maxTier

    /** Page count with at least one slot per page, as before the eco level component. */
    val menuPages: Int
        get() = ceil(maxLevel.toDouble() / levelsPerPage.coerceAtLeast(1)).toInt().coerceAtLeast(1)

    /** Page of [tier] with at least one slot per page, as before the eco level component. */
    fun getMenuPageOf(tier: Int): Int =
        ceil(tier.toDouble() / levelsPerPage.coerceAtLeast(1)).toInt().coerceAtLeast(1)

    override fun getLevelState(player: Player, level: Int): LevelState =
        LevelState.of(level, store.tier(player, collection.keys))

    override fun getLevelItem(player: Player, menu: Menu, level: Int, levelState: LevelState): ItemStack {
        val configKey = getConfigKey(level, levelState)

        val tierItem = Items.lookup(plugin.configYml.getString("$configKey.item")).getItem().clone()
        val meta = tierItem.itemMeta ?: return tierItem

        val placeholders = getPlaceholders(player, level)

        meta.setDisplayName(
            StringUtils.format(plugin.configYml.getString("$configKey.name").applyPlaceholders(placeholders))
        )

        val rewardMessages = collection.rewards.messages.forTier(level).map {
            StringUtils.format(it.applyPlaceholders(placeholders))
        }

        meta.lore = plugin.configYml.getStrings("$configKey.lore").flatMap { line ->
            if (line.contains("%rewards%")) {
                val margin = line.length - line.trimStart().length
                rewardMessages.map { " ".repeat(margin) + it }
            } else {
                listOf(StringUtils.format(line.applyPlaceholders(placeholders)))
            }
        }
        tierItem.itemMeta = meta

        return tierItem
    }

    private fun getConfigKey(level: Int, levelState: LevelState): String = when (levelState) {
        LevelState.UNLOCKED -> if (level == collection.maxTier) {
            "gui.detail.progression-slots.completed"
        } else {
            "gui.detail.progression-slots.reached"
        }

        LevelState.IN_PROGRESS -> "gui.detail.progression-slots.in-progress"
        LevelState.LOCKED -> "gui.detail.progression-slots.locked"
    }

    private fun getPlaceholders(player: Player, level: Int): List<Pair<String, String>> {
        val playerCount = store.count(player, collection)
        val requirements = collection.rules.requirements

        return listOf(
            "%tier%" to level.toString(),
            "%tier_numeral%" to level.toNumeral(),
            "%count%" to playerCount.toLong().toString(),
            "%required%" to requirements.countFor(level).toLong().toString(),
            "%percent%" to requirements.percentOf(level, playerCount).toString(),
            "%collection_name%" to collection.name
        )
    }

    private fun String.applyPlaceholders(placeholders: List<Pair<String, String>>): String =
        placeholders.fold(this) { text, (placeholder, value) -> text.replace(oldValue = placeholder, newValue = value) }
}
