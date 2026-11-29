package com.exanthiax.ecocollections.groups

import com.willfp.eco.core.config.interfaces.Config
import com.willfp.eco.core.items.Items
import com.willfp.eco.core.items.TestableItem
import com.willfp.eco.core.registry.KRegistrable
import org.bukkit.entity.Player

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
