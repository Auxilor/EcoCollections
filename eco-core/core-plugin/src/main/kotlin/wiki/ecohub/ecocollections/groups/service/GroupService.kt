package wiki.ecohub.ecocollections.groups.service

import wiki.ecohub.ecocollections.api.collection.Collection as CollectionApi
import wiki.ecohub.ecocollections.api.group.CollectionGroup as CollectionGroupApi
import wiki.ecohub.ecocollections.api.group.GroupsManager
import wiki.ecohub.ecocollections.collections.service.Collection
import wiki.ecohub.ecocollections.collections.service.CollectionService
import wiki.ecohub.ecocollections.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocollections.display.MenuPosition
import wiki.ecohub.ecocollections.display.MenuText
import org.bukkit.entity.Player
import wiki.ecohub.game.item.Items

/** Group lookups, and which collections each group holds. */
class GroupService(
    private val registry: ConfigDrivenRegistry<CollectionGroup>,
    private val collections: CollectionService,
    private val defaultName: () -> String
) : GroupsManager {
    override fun getGroups(): List<CollectionGroup> = registry.all().toList()

    override fun getGroup(id: String): CollectionGroup? = registry.find(id)

    /** The groups the collections menu lists for [player]: not hidden, and with their permission. */
    fun listedFor(player: Player): List<CollectionGroup> = getGroups().filter { !it.isHidden && it.canAccess(player) }

    override fun getGroupOf(collection: CollectionApi): CollectionGroup? = getGroup(collection.groupId)

    /** The [default group][defaultGroup] holds every collection. */
    override fun getCollectionsIn(group: CollectionGroupApi): List<Collection> =
        if (group.id == DEFAULT_ID && getGroups().isEmpty()) {
            collections.getCollections()
        } else {
            collections.getCollections().filter { getGroupOf(it)?.id == group.id }
        }

    /** The group shown in place of the collections menu when no group is configured. */
    fun defaultGroup(): CollectionGroup = defaultGroup(defaultName())

    private fun defaultGroup(name: String): CollectionGroup = CollectionGroup(
        id = DEFAULT_ID,
        name = name,
        permission = "",
        display = GroupDisplay(
            icon = Items.lookup("barrier"),
            position = MenuPosition(row = 1, column = 1, page = 1),
            text = MenuText(name = name, lore = emptyList()),
            isHidden = false
        )
    )

    private companion object {
        const val DEFAULT_ID = "default"
    }
}
