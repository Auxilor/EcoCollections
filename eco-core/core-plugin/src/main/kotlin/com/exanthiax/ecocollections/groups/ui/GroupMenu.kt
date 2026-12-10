package com.exanthiax.ecocollections.groups.ui

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.display.MenuNavigation
import com.exanthiax.ecocollections.groups.service.CollectionGroup
import com.exanthiax.ecocollections.groups.service.GroupService
import org.bukkit.entity.Player
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlot
import wiki.ecohub.modules.menus.helper.addPage
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.page.PageBuilder
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.ui.text.StringUtils

/**
 * A group's collections, from `gui.group` in config.yml. The Back button is left off in bypass mode
 * and for hidden groups, since the collections menu does not list them.
 */
class GroupMenu(
    private val context: GroupMenuContext,
    private val groups: GroupService,
    private val icons: CollectionIcons,
    private val navigation: MenuNavigation
) {
    fun open(player: Player, group: CollectionGroup, bypassMode: Boolean = false, page: Int = 1) {
        val config = context.plugin.configYml
        val collections = groups.getCollectionsIn(group)
        val maxPage = collections.maxOfOrNull { it.display.position.page }?.coerceAtLeast(1) ?: 1
        val pageChangeSound = PlayableSound.create(config.getSubsection("gui.group.page-change-sound"))
        val view = GroupView(player, collections) { reopenPage -> open(player, group, bypassMode, reopenPage) }

        menu(config.getGUIRows("gui.group")) {
            setTitle(
                StringUtils.format(
                    config.getString("gui.group.title").replace(oldValue = "%group_name%", newValue = group.name)
                )
            )

            maxPages(maxPage)
            defaultPage { page.coerceIn(minimumValue = 1, maximumValue = maxPage) }

            addPageChanger(config, "gui.group.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
            addPageChanger(config, "gui.group.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            for (menuPage in 1..maxPage) {
                addPage(menuPage) {
                    setMask(config, "gui.group")

                    if (!bypassMode && !group.isHidden) {
                        addBackButton(player)
                    }

                    addCollections(view, menuPage)
                    addCustomSlots(menuPage)

                    if (context.manualCollect.isEnabled) {
                        addCollectAll(view)
                    }
                }
            }
        }.open(player)
    }

    private fun PageBuilder.addBackButton(player: Player) {
        val config = context.plugin.configYml.getSubsection("gui.group.back")

        addComponent(
            ConfigButton(config, invalidItem = "arrow") { _, _, _, _ ->
                navigation.openCollectionsMenu(player)
            }
        )
    }

    private fun PageBuilder.addCollections(view: GroupView, menuPage: Int) {
        val showRank = context.plugin.configYml.getBool("leaderboards.show-in-group-gui")

        for (collection in view.collections.filter { it.display.position.page == menuPage }) {
            val position = collection.display.position

            icons.collection(view.player, collection, showRank, view.reopen)?.let {
                setSlot(row = position.row, column = position.column, slot = it)
            }
        }
    }

    private fun PageBuilder.addCustomSlots(menuPage: Int) {
        for (slotConfig in context.plugin.configYml.getSubsections("gui.group.custom-slots")) {
            if (slotConfig.getInt("page").coerceAtLeast(1) == menuPage) {
                addCustomSlot(slotConfig)
            }
        }
    }

    private fun PageBuilder.addCollectAll(view: GroupView) {
        val unlocked = view.collections.filter { context.unlocks.isUnlocked(view.player, it) }

        for (location in context.plugin.configYml.getSlotLocations("gui.group.collect-all")) {
            setSlot(
                row = location.row,
                column = location.column,
                slot = icons.collectAll(view.player, unlocked, view.reopen)
            )
        }
    }

    private class GroupView(
        val player: Player,
        val collections: List<Collection>,
        val reopen: (Int) -> Unit
    )
}
