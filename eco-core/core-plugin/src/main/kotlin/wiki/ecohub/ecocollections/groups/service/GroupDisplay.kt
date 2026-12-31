package wiki.ecohub.ecocollections.groups.service

import wiki.ecohub.ecocollections.display.MenuPosition
import wiki.ecohub.ecocollections.display.MenuText
import wiki.ecohub.game.item.lookup.TestableItem

/** How a group shows in the collections menu. */
class GroupDisplay(
    val icon: TestableItem,
    val position: MenuPosition,
    val text: MenuText,
    /** Hidden groups are left out of the collections menu and only open through a command. */
    val isHidden: Boolean
)
