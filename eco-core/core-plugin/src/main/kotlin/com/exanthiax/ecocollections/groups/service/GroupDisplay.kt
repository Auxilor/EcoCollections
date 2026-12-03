package com.exanthiax.ecocollections.groups.service

import com.exanthiax.ecocollections.display.MenuPosition
import wiki.ecohub.game.item.lookup.TestableItem

/** How a group shows in the collections menu. */
class GroupDisplay(
    val icon: TestableItem,
    val position: MenuPosition,
    val lore: List<String>,
    /** Hidden groups are left out of the collections menu and only open through a command. */
    val isHidden: Boolean
)
