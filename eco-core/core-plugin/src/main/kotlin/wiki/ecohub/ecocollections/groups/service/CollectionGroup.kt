package wiki.ecohub.ecocollections.groups.service

import wiki.ecohub.ecocollections.api.group.CollectionGroup as CollectionGroupApi
import org.bukkit.entity.Player
import wiki.ecohub.core.registry.KRegistrable

/** One loaded group config. */
class CollectionGroup(
    override val id: String,
    override val name: String,
    override val permission: String,
    val display: GroupDisplay
) : CollectionGroupApi, KRegistrable {
    override val isHidden: Boolean
        get() = display.isHidden

    override fun canAccess(player: Player): Boolean = permission.isEmpty() || player.hasPermission(permission)
}
