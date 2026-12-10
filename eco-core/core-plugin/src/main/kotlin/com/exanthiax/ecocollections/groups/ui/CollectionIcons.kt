package com.exanthiax.ecocollections.groups.ui

import com.exanthiax.ecocollections.collections.model.CollectResult
import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.display.MenuNavigation
import org.bukkit.entity.Player
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.onRightClick
import wiki.ecohub.modules.menus.helper.onShiftRightClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.StringUtils

/** The icons in a group menu. [reopen] opens the group menu again on a page, after a click changed something. */
class CollectionIcons(
    private val context: GroupMenuContext,
    private val navigation: MenuNavigation
) {
    private val config
        get() = context.plugin.configYml

    /** [collection]'s icon, or null when it is hidden from [player]. */
    fun collection(player: Player, collection: Collection, showRank: Boolean, reopen: (Int) -> Unit): Slot? {
        val unlocked = context.unlocks.isUnlocked(player, collection)
        val tier = context.store.tier(player, collection.keys)

        return when {
            !collection.display.visibility.isShown(unlocked, tier) -> null
            unlocked -> unlocked(player, collection, tier, showRank, reopen)
            config.getBool("gui.locked.show-locked-collections") -> locked(player, collection, reopen)
            else -> null
        }
    }

    /** The Collect All button, for [collections] the player has unlocked. */
    fun collectAll(player: Player, collections: List<Collection>, reopen: (Int) -> Unit): Slot {
        val item = Items.lookup(config.getString("gui.group.collect-all.item")).getItem().clone()
        val meta = item.itemMeta

        if (meta != null) {
            meta.setDisplayName(StringUtils.format(config.getString("gui.group.collect-all.name")))
            item.itemMeta = meta
        }

        return slot(item) {
            onLeftClick { _, _, _, menu ->
                handle(player, context.manualCollect.collectAll(player, collections)) { reopen(menu.getPage(player)) }
            }
        }
    }

    private fun unlocked(
        player: Player,
        collection: Collection,
        tier: Int,
        showRank: Boolean,
        reopen: (Int) -> Unit
    ): Slot {
        val item = collection.display.icon.getItem().clone()
        val meta = item.itemMeta
        val manualCollect = context.manualCollect.isEnabled

        if (meta != null) {
            meta.setDisplayName(StringUtils.format(collection.name))
            meta.lore = unlockedLore(player, collection, tier, showRank, manualCollect)
            item.itemMeta = meta
        }

        return slot(item) {
            onLeftClick { _, _, _, _ ->
                navigation.openCollectionMenu(player, collection)
            }

            if (manualCollect) {
                onRightClick { _, _, _, menu ->
                    collect(player, collection, false) { reopen(menu.getPage(player)) }
                }
                onShiftRightClick { _, _, _, menu ->
                    collect(player, collection, true) { reopen(menu.getPage(player)) }
                }
            }
        }
    }

    private fun unlockedLore(
        player: Player,
        collection: Collection,
        tier: Int,
        showRank: Boolean,
        manualCollect: Boolean
    ): List<String> {
        val count = context.store.count(player, collection)
        val lore = collection.display.lore.flatMap { line ->
            if (line.contains("%description%")) collection.display.description else listOf(line)
        }.map { StringUtils.format(context.text.fill(it, collection, tier, count)) }.toMutableList()

        if (manualCollect) {
            val lang = context.plugin.langYml
            lore += (lang.getStrings("lore.manual-collect-one") + lang.getStrings("lore.manual-collect-all"))
                .map { StringUtils.format(it) }
        }

        if (showRank) {
            lore += StringUtils.format(context.text.rankLine(player, collection))
        }

        return lore
    }

    private fun locked(player: Player, collection: Collection, reopen: (Int) -> Unit): Slot {
        val item = Items.lookup(config.getString("gui.locked.icon.item")).getItem().clone()
        val meta = item.itemMeta
        val clickSound = PlayableSound.create(config.getSubsection("gui.locked.click-sound"))

        if (meta != null) {
            val requirementLine = context.plugin.langYml.getString("placeholders.unlock-requirement-line")
            val requirements = collection.rules.unlock.descriptions.map {
                requirementLine.replace(oldValue = "%requirement%", newValue = it)
            }

            meta.setDisplayName(StringUtils.format(config.getString("gui.locked.icon.name")))
            meta.lore = config.getStrings("gui.locked.icon.lore").flatMap { line ->
                if (line.contains("%unlock_requirements%")) requirements else listOf(line)
            }.map { StringUtils.format(it) }
            item.itemMeta = meta
        }

        return slot(item) {
            onLeftClick { _, _, _, menu ->
                if (context.unlocks.tryUnlock(player, collection)) {
                    reopen(menu.getPage(player))
                } else {
                    clickSound?.playTo(player)
                }
            }
        }
    }

    private fun collect(player: Player, collection: Collection, all: Boolean, reopen: () -> Unit) {
        handle(player, context.manualCollect.collect(player, collection, all), reopen)
    }

    private fun handle(player: Player, result: CollectResult, reopen: () -> Unit) {
        when (result) {
            CollectResult.DENIED -> context.messages.manualCollectDenied(player)
            CollectResult.COLLECTED -> reopen()
            CollectResult.NOTHING -> Unit
        }
    }
}
