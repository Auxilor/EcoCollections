package wiki.ecohub.ecocollections.collections.service

import wiki.ecohub.ecocollections.api.collection.Collection as CollectionApi
import wiki.ecohub.ecocollections.api.collection.CollectionsManager
import wiki.ecohub.ecocollections.core.registry.ConfigDrivenRegistry

/** Collection lookups. */
class CollectionService(private val registry: ConfigDrivenRegistry<Collection>) : CollectionsManager {
    override fun getCollections(): List<Collection> = registry.all().toList()

    override fun getCollection(id: String): Collection? = registry.find(id)

    /** The loaded collection with the ID of [collection], which the API may hand back from an earlier load. */
    fun loaded(collection: CollectionApi): Collection =
        requireNotNull(getCollection(collection.id)) { "Collection ${collection.id} is not loaded" }
}
