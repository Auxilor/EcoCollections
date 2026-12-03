package com.exanthiax.ecocollections.groups.service

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.core.registry.ConfigDrivenRegistry
import com.exanthiax.ecocollections.display.MenuPosition
import org.bukkit.entity.Player
import wiki.ecohub.game.item.Items

/** Group lookups, and which collections each group holds. */
class GroupService(
    private val registry: ConfigDrivenRegistry<CollectionGroup>,
    private val collections: CollectionService,
    private val defaultName: () -> String
) {
    fun getGroups(): List<CollectionGroup> = registry.all().toList()

    fun getGroup(id: String): CollectionGroup? = registry.find(id)

    /** The groups the collections menu lists for [player]: not hidden, and with their permission. */
    fun listedFor(player: Player): List<CollectionGroup> = getGroups().filter { !it.isHidden && it.canAccess(player) }

    /** The group [collection] is in, or null when its group does not exist. */
    fun groupOf(collection: Collection): CollectionGroup? = getGroup(collection.display.groupId)

    /** [group]'s collections; the [default group][defaultGroup] holds every collection. */
    fun collectionsIn(group: CollectionGroup): List<Collection> =
        if (group.id == DEFAULT_ID && getGroups().isEmpty()) {
            collections.getCollections()
        } else {
            collections.getCollections().filter { groupOf(it)?.id == group.id }
        }

    /** The group shown in place of the collections menu when no group is configured. */
    fun defaultGroup(): CollectionGroup = CollectionGroup(
        id = DEFAULT_ID,
        name = defaultName(),
        permission = "",
        display = GroupDisplay(
            icon = Items.lookup("barrier"),
            position = MenuPosition(row = 1, column = 1, page = 1),
            lore = emptyList(),
            isHidden = false
        )
    )

    private companion object {
        const val DEFAULT_ID = "default"
    }
}
