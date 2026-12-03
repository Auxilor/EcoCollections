package com.exanthiax.ecocollections.groups.integration

import com.exanthiax.ecocollections.core.error.LoadContext
import com.exanthiax.ecocollections.core.registry.ConfigLoader
import com.exanthiax.ecocollections.display.MenuPosition
import com.exanthiax.ecocollections.groups.service.CollectionGroup
import com.exanthiax.ecocollections.groups.service.GroupDisplay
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
            lore = config.getStrings("gui.lore"),
            isHidden = config.getBool("gui.hidden")
        )
    )
}
