package com.exanthiax.ecocollections.core.persistence

import wiki.ecohub.data.PersistentDataKey

/** What a player has in one collection. */
class CollectionKeys(
    val count: PersistentDataKey<Double>,
    val tier: PersistentDataKey<Int>,
    val completed: PersistentDataKey<Boolean>,
    val unlocked: PersistentDataKey<Boolean>
)
