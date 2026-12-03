package com.exanthiax.ecocollections.display

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.groups.service.CollectionGroup
import org.bukkit.entity.Player

/** Opens the plugin's menus, so menus and commands can open each other without holding each other. */
interface MenuNavigation {
    /** The collections menu, or a group's menu straight away when only one can be shown. */
    fun openCollections(player: Player)

    /** A group's menu. The Back button is left off in [bypassMode] and for hidden groups. */
    fun openGroup(player: Player, group: CollectionGroup, bypassMode: Boolean = false, page: Int = 1)

    /** A collection's tier menu. */
    fun openCollection(player: Player, collection: Collection)

    /** The menu a collection's tier menu goes back to: its group's, or the collections menu. */
    fun openParent(player: Player, collection: Collection)
}
