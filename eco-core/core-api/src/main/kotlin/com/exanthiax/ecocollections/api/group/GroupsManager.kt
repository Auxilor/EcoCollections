package com.exanthiax.ecocollections.api.group

import com.exanthiax.ecocollections.api.collection.Collection

interface GroupsManager {
    fun getGroups(): List<CollectionGroup>

    fun getGroup(id: String): CollectionGroup?

    /** The group [collection] is shown in; null when that group does not exist. */
    fun getGroupOf(collection: Collection): CollectionGroup?

    /** The collections shown in [group]. */
    fun getCollectionsIn(group: CollectionGroup): List<Collection>
}
