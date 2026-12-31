package wiki.ecohub.ecocollections.groups.integration

import wiki.ecohub.ecocollections.core.error.LoadContext
import wiki.ecohub.ecocollections.core.registry.ConfigLoader
import wiki.ecohub.ecocollections.display.MenuPosition
import wiki.ecohub.ecocollections.display.MenuText
import wiki.ecohub.ecocollections.groups.service.CollectionGroup
import wiki.ecohub.ecocollections.groups.service.GroupDisplay
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items

class GroupLoader : ConfigLoader<CollectionGroup> {
    override fun load(id: String, config: Config, context: LoadContext): CollectionGroup = CollectionGroup(
        id = id,
        name = config.getFormattedString("name"),
        permission = config.getString("permission"),
        display = GroupDisplay(
            icon = Items.lookup(config.getString("gui.icon")),
            position = MenuPosition(
                row = config.getInt("gui.position.row"),
                column = config.getInt("gui.position.column"),
                page = config.getInt("gui.position.page").coerceAtLeast(1)
            ),
            text = MenuText(name = config.getString("name"), lore = config.getStrings("gui.lore")),
            isHidden = config.getBool("gui.hidden")
        )
    )
}
