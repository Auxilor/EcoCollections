package com.exanthiax.ecocollections.gui

import com.exanthiax.ecocollections.api.getCollectionCount
import com.exanthiax.ecocollections.api.getCollectionTier
import com.exanthiax.ecocollections.collections.Collection
import com.exanthiax.ecocollections.plugin
import org.bukkit.entity.Player
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.menus.addCustomSlots
import wiki.ecohub.modules.menus.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.getGUIRows
import wiki.ecohub.modules.menus.getSlotLocations
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.setMask
import wiki.ecohub.modules.menus.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.StringUtils

object CollectionDetailGUI {

    fun open(player: Player, collection: Collection) {
        val titleTemplate = plugin.configYml.getString("gui.detail.title")
            .replace("%collection_name%", collection.name)
        val rows = plugin.configYml.getGUIRows("gui.detail")

        val playerTier = player.getCollectionTier(collection)
        val playerCount = player.getCollectionCount(collection)

        val centerSlot = buildCenterSlot(player, collection, playerTier, playerCount)
        val component = TierProgressionComponent(collection)

        val formattedTitle = StringUtils.format(titleTemplate)
        val pageChangeSound = PlayableSound.create(plugin.configYml.getSubsection("gui.detail.buttons.page-change-sound"))

        val theMenu = menu(rows) {
            setTitle(formattedTitle)

            setMask(plugin.configYml, "gui.detail")

            maxPages(component.menuPages)
            addComponent(1, 1, component)

            defaultPage {
                component.getMenuPageOf(it.getCollectionTier(collection))
            }

            for (location in plugin.configYml.getSlotLocations("gui.detail.info-icon")) {
                setSlot(row = location.row, column = location.column, slot = centerSlot)
            }

            addPageChanger(plugin.configYml, "gui.detail.buttons.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
            addPageChanger(plugin.configYml, "gui.detail.buttons.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            addComponent(
                ConfigButton(plugin.configYml.getSubsection("gui.detail.buttons.back")) { _, _, _, _ ->
                    val group = collection.group
                    if (group != null) GroupGUI.open(player, group) else CollectionsGUI.open(player)
                }
            )

            if (plugin.configYml.getBool("gui.detail.buttons.rank.enabled")) {
                for (location in plugin.configYml.getSlotLocations("gui.detail.buttons.rank")) {
                    setSlot(row = location.row, column = location.column, slot = buildRankSlot(player, collection))
                }
            }

            addCustomSlots(plugin.configYml, "gui.detail")
        }

        theMenu.open(player)
    }

    private fun buildCenterSlot(
        player: Player,
        collection: Collection,
        playerTier: Int,
        playerCount: Double
    ): Slot {
        val iconItem = collection.icon.getItem().clone()
        val meta = iconItem.itemMeta

        if (meta != null) {
            meta.setDisplayName(StringUtils.format(collection.name))

            val lore = mutableListOf<String>()

            for (line in collection.descriptionLines) {
                lore.add(
                    StringUtils.format(
                        substituteDetailPlaceholders(line, collection, playerTier, playerCount)
                    )
                )
            }

            val rankLine = GroupGUI.formatRankLore(player, collection)
            if (rankLine != null) {
                lore.add("")
                lore.add(StringUtils.format(rankLine))
            }

            meta.lore = lore
            iconItem.itemMeta = meta
        }

        return slot(iconItem)
    }

    private fun buildRankSlot(player: Player, collection: Collection): Slot {
        val rankItem = Items.lookup(plugin.configYml.getString("gui.detail.buttons.rank.item")).getItem().clone()
        val meta = rankItem.itemMeta

        if (meta != null) {
            meta.setDisplayName(StringUtils.format(plugin.configYml.getString("gui.detail.buttons.rank.name")))

            val lore = mutableListOf<String>()
            val rankLine = GroupGUI.formatRankLore(player, collection)
            if (rankLine != null) {
                lore.add(StringUtils.format(rankLine))
            }

            meta.lore = lore
            rankItem.itemMeta = meta
        }

        return slot(rankItem)
    }

    private fun substituteDetailPlaceholders(
        text: String,
        collection: Collection,
        tier: Int,
        count: Double
    ): String {
        val maxTier = collection.maxTier
        val required = if (tier >= maxTier) {
            plugin.langYml.getString("placeholders.max-tier")
        } else {
            collection.tierRequirements[tier].toLong().toString()
        }

        val percent = if (tier >= maxTier) {
            "100"
        } else {
            val req = collection.tierRequirements[tier]
            val prevReq = if (tier > 0) collection.tierRequirements[tier - 1] else 0.0
            ((count - prevReq) / (req - prevReq) * 100)
                .coerceIn(0.0, 100.0)
                .toInt()
                .toString()
        }

        val previousTier = (tier - 1).coerceAtLeast(0)
        val nextTier = (tier + 1).coerceAtMost(maxTier)

        return text
            .replace("%tier%", tier.toString())
            .replace("%tier_numeral%", tier.toNumeral())
            .replace("%previous_tier%", previousTier.toString())
            .replace("%previous_tier_numeral%", previousTier.toNumeral())
            .replace("%next_tier%", nextTier.toString())
            .replace("%next_tier_numeral%", nextTier.toNumeral())
            .replace("%max_tier%", maxTier.toString())
            .replace("%max_tier_numeral%", maxTier.toNumeral())
            .replace("%count%", count.toLong().toString())
            .replace("%required%", required)
            .replace("%percent%", percent)
            .replace("%collection_name%", collection.name)
    }
}
