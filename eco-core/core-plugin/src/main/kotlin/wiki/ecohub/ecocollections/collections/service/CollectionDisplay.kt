package wiki.ecohub.ecocollections.collections.service

import wiki.ecohub.ecocollections.collections.model.Visibility
import wiki.ecohub.ecocollections.display.MenuPosition
import wiki.ecohub.ecocollections.display.MenuText
import wiki.ecohub.game.item.lookup.TestableItem

/** How a collection shows in its group's menu. */
class CollectionDisplay(
    val groupId: String,
    val icon: TestableItem,
    val position: MenuPosition,
    val text: MenuText,
    val visibility: Visibility
)
