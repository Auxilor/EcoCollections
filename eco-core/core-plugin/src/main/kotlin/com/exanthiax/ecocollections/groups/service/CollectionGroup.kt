package com.exanthiax.ecocollections.groups.service

import org.bukkit.entity.Player
import wiki.ecohub.core.registry.KRegistrable

/** One loaded group config. */
class CollectionGroup(
    override val id: String,
    val name: String,
    val permission: String,
    val display: GroupDisplay
) : KRegistrable {
    val isHidden: Boolean
        get() = display.isHidden

    /** Whether [player] meets this group's permission. An empty permission lets everyone in. */
    fun canAccess(player: Player): Boolean = permission.isEmpty() || player.hasPermission(permission)
}
