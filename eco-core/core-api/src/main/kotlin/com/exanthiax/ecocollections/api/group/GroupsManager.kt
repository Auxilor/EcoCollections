package com.exanthiax.ecocollections.api.group

import com.exanthiax.ecocollections.api.collection.Collection

/** Every loaded collection group, and which collections each holds. */
interface GroupsManager {
    /** Every loaded group. */
    fun getGroups(): List<CollectionGroup>

    /** The group with config id [id]; null when none exists. */
    fun getGroup(id: String): CollectionGroup?

    /** The group [collection] is shown in; null when that group does not exist. */
    fun getGroupOf(collection: Collection): CollectionGroup?

    /** The collections shown in [group]. */
    fun getCollectionsIn(group: CollectionGroup): List<Collection>
}
