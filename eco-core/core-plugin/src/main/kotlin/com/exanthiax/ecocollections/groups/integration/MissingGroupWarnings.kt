package com.exanthiax.ecocollections.groups.integration

import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.groups.service.GroupService
import java.util.logging.Logger

/** Warns about collections in a group that does not exist, while any group is configured. */
class MissingGroupWarnings(
    private val logger: Logger,
    private val collections: CollectionService,
    private val groups: GroupService
) {
    fun warn() {
        if (groups.getGroups().isEmpty()) {
            return
        }

        for (collection in collections.getCollections().filter { groups.getGroupOf(it) == null }) {
            logger.warning(
                "Collection ${collection.id} is in group '${collection.display.groupId}', which does not " +
                    "exist - it will not appear in any GUI"
            )
        }
    }
}
