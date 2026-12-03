package com.exanthiax.ecocollections.gui

import com.exanthiax.ecocollections.api.isCollectionComplete
import com.exanthiax.ecocollections.collections.Collection
import com.exanthiax.ecocollections.collections.Collections
import com.exanthiax.ecocollections.groups.CollectionGroup
import com.exanthiax.ecocollections.groups.CollectionGroups
import com.exanthiax.ecocollections.plugin
import org.bukkit.entity.Player
import wiki.ecohub.config.section.BuildableConfig
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.addCustomSlot
import wiki.ecohub.modules.menus.addPage
import wiki.ecohub.modules.menus.addPageChanger
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.getGUIRows
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.onLeftClick
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.setMask
import wiki.ecohub.modules.menus.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.StringUtils

object CollectionsGUI {

    /**
     * Opens the collections menu. Hidden groups and groups [player] cannot access are left out,
     * and when only one group is left it opens straight away instead.
     */
    fun open(player: Player) {
        val groups = CollectionGroups.values().filter { !it.isHidden && it.canAccess(player) }

        when {
            CollectionGroups.values().isEmpty() -> {
                val syntheticGroup = createSyntheticDefaultGroup()
                GroupGUI.open(player, syntheticGroup, bypassMode = true)
            }

            groups.size == 1 -> {
                GroupGUI.open(player, groups.first(), bypassMode = true)
            }

            else -> {
                openRootGUI(player)
            }
        }
    }

    private fun createSyntheticDefaultGroup(): CollectionGroup {
        val displayName = plugin.langYml.getString("groups.default-group-name")

        val config = BuildableConfig()
        config["name"] = displayName
        config["permission"] = ""
        config["gui.icon"] = "barrier"
        config["gui.position.row"] = 1
        config["gui.position.column"] = 1
        config["gui.lore"] = emptyList<String>()

        return CollectionGroup("default", config)
    }

    private fun openRootGUI(player: Player) {
        val titleTemplate = plugin.configYml.getString("gui.collections.title")
        val rows = plugin.configYml.getGUIRows("gui.collections")

        val visibleGroups = CollectionGroups.values().filter {
            !it.isHidden && it.canAccess(player)
        }
        val maxPage = visibleGroups.maxOfOrNull { it.guiPage }?.coerceAtLeast(1) ?: 1

        val formattedTitle = StringUtils.format(titleTemplate)
        val pageChangeSound = PlayableSound.create(plugin.configYml.getSubsection("gui.collections.page-change-sound"))

        val theMenu = menu(rows) {
            setTitle(formattedTitle)

            maxPages(maxPage)

            addPageChanger(plugin.configYml, "gui.collections.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
            addPageChanger(plugin.configYml, "gui.collections.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            for (page in 1..maxPage) {
                addPage(page) {
                    setMask(plugin.configYml, "gui.collections")

                    addComponent(
                        closeButton(plugin.configYml.getSubsection("gui.collections.close"), invalidItem = "barrier")
                    )

                    for (group in visibleGroups) {
                        if (group.guiPage != page) {
                            continue
                        }

                        val groupIcon = buildGroupIcon(player, group)
                        setSlot(row = group.guiRow, column = group.guiColumn, slot = groupIcon)
                    }

                    for (config in plugin.configYml.getSubsections("gui.collections.custom-slots")) {
                        if (config.getInt("page").coerceAtLeast(1) != page) {
                            continue
                        }

                        addCustomSlot(config)
                    }
                }
            }
        }

        theMenu.open(player)
    }

    private fun buildGroupIcon(player: Player, group: CollectionGroup): Slot {
        val iconItem = group.icon.getItem().clone()
        val meta = iconItem.itemMeta

        if (meta != null) {
            meta.setDisplayName(StringUtils.format(group.name))

            val collectionsInGroup = getCollectionsInGroup(group)
            val maxedCount = collectionsInGroup.count { player.isCollectionComplete(it) }
            val totalCount = collectionsInGroup.size

            val lore = mutableListOf<String>()
            for (line in group.guiLore) {
                lore.add(StringUtils.format(line))
            }
            lore.add("")
            lore.add(
                StringUtils.format(
                    plugin.langYml.getString("groups.progress")
                        .replace("%maxed%", maxedCount.toString())
                        .replace("%total%", totalCount.toString())
                )
            )

            meta.lore = lore
            iconItem.itemMeta = meta
        }

        return slot(iconItem) {
            onLeftClick { _, _, _, _ ->
                GroupGUI.open(player, group)
            }
        }
    }

    internal fun getCollectionsInGroup(group: CollectionGroup): List<Collection> {
        if (group.id == "default" && CollectionGroups.values().isEmpty()) {
            return Collections.values().toList()
        }
        return Collections.values().filter { it.group?.id == group.id }
    }
}
