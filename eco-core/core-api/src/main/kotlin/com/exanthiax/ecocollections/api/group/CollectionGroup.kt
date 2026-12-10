package com.exanthiax.ecocollections.api.group

import org.bukkit.entity.Player

/** A collection group loaded from config. */
interface CollectionGroup {
    /** The group's config id. */
    val id: String

    /** The display name, as configured. */
    val name: String

    /** The permission needed to open this group; empty when everyone can. */
    val permission: String

    /** If the collections menu leaves this group off. */
    val isHidden: Boolean

    /** If [player] has this group's [permission]. */
    fun canAccess(player: Player): Boolean
}
