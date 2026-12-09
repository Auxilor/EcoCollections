package com.exanthiax.ecocollections.groups.ui

import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import com.exanthiax.ecocollections.core.text.replaceEach
import com.exanthiax.ecocollections.display.MenuNavigation
import com.exanthiax.ecocollections.groups.service.CollectionGroup
import com.exanthiax.ecocollections.groups.service.GroupService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.modules.menus.helper.addCustomSlot
import wiki.ecohub.modules.menus.helper.addPage
import wiki.ecohub.modules.menus.helper.addPageChanger
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.page.PageChanger
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.StringUtils

/** Every group, from `gui.collections` in config.yml. */
class CollectionsMenu(
    private val plugin: EcoPlugin,
    private val groups: GroupService,
    private val store: ProgressStore,
    private val navigation: MenuNavigation
) {
    /**
     * Opens the collections menu. Hidden groups and groups [player] cannot access are left out,
     * and when only one group is left it opens straight away instead.
     */
    fun open(player: Player) {
        val listed = groups.listedFor(player)

        when {
            groups.getGroups().isEmpty() -> navigation.openGroup(player, groups.defaultGroup(), bypassMode = true)
            listed.size == 1 -> navigation.openGroup(player, listed.first(), bypassMode = true)
            else -> openRoot(player, listed)
        }
    }

    private fun openRoot(player: Player, listed: List<CollectionGroup>) {
        val config = plugin.configYml
        val maxPage = listed.maxOfOrNull { it.display.position.page }?.coerceAtLeast(1) ?: 1
        val pageChangeSound = PlayableSound.create(config.getSubsection("gui.collections.page-change-sound"))

        menu(config.getGUIRows("gui.collections")) {
            setTitle(StringUtils.format(config.getString("gui.collections.title")))

            maxPages(maxPage)

            addPageChanger(config, "gui.collections.prev-page", PageChanger.Direction.BACKWARDS, pageChangeSound)
            addPageChanger(config, "gui.collections.next-page", PageChanger.Direction.FORWARDS, pageChangeSound)

            for (page in 1..maxPage) {
                addPage(page) {
                    setMask(config, "gui.collections")

                    addComponent(closeButton(config.getSubsection("gui.collections.close"), invalidItem = "barrier"))

                    for (group in listed.filter { it.display.position.page == page }) {
                        val position = group.display.position

                        setSlot(row = position.row, column = position.column, slot = icon(player, group))
                    }

                    for (slotConfig in config.getSubsections("gui.collections.custom-slots")) {
                        if (slotConfig.getInt("page").coerceAtLeast(1) == page) {
                            addCustomSlot(slotConfig)
                        }
                    }
                }
            }
        }.open(player)
    }

    private fun icon(player: Player, group: CollectionGroup): Slot {
        val item = group.display.icon.getItem().clone()
        val meta = item.itemMeta

        if (meta != null) {
            val collections = groups.getCollectionsIn(group)
            val progress = plugin.langYml.getString("groups.progress").replaceEach(
                "%maxed%" to collections.count { store.isCompleted(player, it) }.toString(),
                "%total%" to collections.size.toString()
            )

            meta.setDisplayName(StringUtils.format(group.name))
            meta.lore = group.display.lore.map { StringUtils.format(it) } + listOf("", StringUtils.format(progress))
            item.itemMeta = meta
        }

        return slot(item) {
            onLeftClick { _, _, _, _ ->
                navigation.openGroup(player, group)
            }
        }
    }
}
