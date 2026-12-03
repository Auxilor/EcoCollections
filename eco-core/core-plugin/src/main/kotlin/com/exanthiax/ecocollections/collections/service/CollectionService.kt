package com.exanthiax.ecocollections.collections.service

import com.exanthiax.ecocollections.api.collection.CollectionsManager
import com.exanthiax.ecocollections.core.registry.ConfigDrivenRegistry

/** Collection lookups. */
class CollectionService(private val registry: ConfigDrivenRegistry<Collection>) : CollectionsManager {
    override fun getCollections(): List<Collection> = registry.all().toList()

    override fun getCollection(id: String): Collection? = registry.find(id)
}
