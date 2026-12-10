package com.exanthiax.ecocollections.api.collection

/** Every loaded collection. */
interface CollectionsManager {
    /** Every loaded collection. */
    fun getCollections(): List<Collection>

    /** The collection with config id [id]; null when none exists. */
    fun getCollection(id: String): Collection?
}
