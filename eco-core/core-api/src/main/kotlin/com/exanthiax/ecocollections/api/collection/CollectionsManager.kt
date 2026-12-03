package com.exanthiax.ecocollections.api.collection

interface CollectionsManager {
    fun getCollections(): List<Collection>

    fun getCollection(id: String): Collection?
}
