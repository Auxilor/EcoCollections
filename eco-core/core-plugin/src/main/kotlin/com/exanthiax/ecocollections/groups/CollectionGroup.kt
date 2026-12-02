package com.exanthiax.ecocollections.groups

import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.TestableItem

class CollectionGroup(
    override val id: String,
    val config: Config
) : KRegistrable {

    val name: String = config.getFormattedString("name")

    val permission: String = config.getString("permission")

    val icon: TestableItem = Items.lookup(config.getString("gui.icon"))

    val guiRow: Int = config.getInt("gui.position.row")

    val guiColumn: Int = config.getInt("gui.position.column")

    val guiPage: Int = config.getInt("gui.position.page").coerceAtLeast(1)

    val guiLore: List<String> = config.getStrings("gui.lore")

    /** Hidden groups are left out of the collections menu and only open through a command. */
    val isHidden: Boolean = config.getBool("gui.hidden")

    /** Whether [player] meets this group's permission. An empty permission lets everyone in. */
    fun canAccess(player: Player): Boolean = permission.isEmpty() || player.hasPermission(permission)
}
