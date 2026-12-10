package com.exanthiax.ecocollections.api.menu

import com.exanthiax.ecocollections.api.collection.Collection
import com.exanthiax.ecocollections.api.group.CollectionGroup
import org.bukkit.entity.Player

/** Opening the collection menus. */
interface MenusManager {
    /** The menu listing every group the player can open. */
    fun openCollectionsMenu(player: Player)

    /** [group]'s collections, without checking the group's permission. */
    fun openGroupMenu(player: Player, group: CollectionGroup)

    /** [collection]'s tiers and rewards. */
    fun openCollectionMenu(player: Player, collection: Collection)
}
