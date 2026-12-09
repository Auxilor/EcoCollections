package com.exanthiax.ecocollections.collections.ui

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import com.exanthiax.ecocollections.display.MenuNavigation
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.StringUtils

/** A collection's tier menu, from `gui.detail` in config.yml. */
class CollectionMenu(
    private val plugin: EcoPlugin,
    private val store: ProgressStore,
    private val text: CollectionText,
    private val navigation: MenuNavigation
) {
    fun open(player: Player, collection: Collection) {
        val config = plugin.configYml
        val centerSlot = buildCenterSlot(player, collection)
        val component = TierProgressionComponent(plugin, store, collection)
        val pageChangeSound = PlayableSound.create(config.getSubsection("gui.detail.buttons.page-change-sound"))

        menu(config.getGUIRows("gui.detail")) {
            val title = config.getString("gui.detail.title")

            setTitle(StringUtils.format(title.replace(oldValue = "%collection_name%", newValue = collection.name)))

            setMask(config, "gui.detail")

            maxPages(component.menuPages)
            addComponent(1, 1, component)

            defaultPage {
                component.getMenuPageOf(store.tier(it, collection.keys))
            }

            for (location in config.getSlotLocations("gui.detail.info-icon")) {
                setSlot(row = location.row, column = location.column, slot = centerSlot)
            }

            addPageChanger(config, "gui.detail.buttons.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
            addPageChanger(config, "gui.detail.buttons.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            addComponent(
                ConfigButton(config.getSubsection("gui.detail.buttons.back")) { _, _, _, _ ->
                    navigation.openParent(player, collection)
                }
            )

            if (config.getBool("gui.detail.buttons.rank.enabled")) {
                for (location in config.getSlotLocations("gui.detail.buttons.rank")) {
                    setSlot(row = location.row, column = location.column, slot = buildRankSlot(player, collection))
                }
            }

            addCustomSlots(config, "gui.detail")
        }.open(player)
    }

    private fun buildCenterSlot(player: Player, collection: Collection): Slot {
        val iconItem = collection.display.icon.getItem().clone()
        val meta = iconItem.itemMeta

        if (meta != null) {
            val tier = store.tier(player, collection.keys)
            val count = store.count(player, collection)

            meta.setDisplayName(StringUtils.format(collection.name))
            val description = collection.display.description.map {
                StringUtils.format(text.fill(it, collection, tier, count))
            }

            meta.lore = description + listOf("", StringUtils.format(text.rankLine(player, collection)))
            iconItem.itemMeta = meta
        }

        return slot(iconItem)
    }

    private fun buildRankSlot(player: Player, collection: Collection): Slot {
        val rankItem = Items.lookup(plugin.configYml.getString("gui.detail.buttons.rank.item")).getItem().clone()
        val meta = rankItem.itemMeta

        if (meta != null) {
            meta.setDisplayName(StringUtils.format(plugin.configYml.getString("gui.detail.buttons.rank.name")))
            meta.lore = listOf(StringUtils.format(text.rankLine(player, collection)))
            rankItem.itemMeta = meta
        }

        return slot(rankItem)
    }
}
