package com.exanthiax.ecocollections.collections.service

import com.exanthiax.ecocollections.api.collection.Collection as CollectionApi
import com.exanthiax.ecocollections.core.persistence.CollectionKeys
import wiki.ecohub.core.registry.KRegistrable

/** One loaded collection config. */
class Collection(
    override val id: String,
    override val name: String,
    val display: CollectionDisplay,
    val rules: CollectionRules,
    val rewards: CollectionRewards,
    val keys: CollectionKeys
) : CollectionApi, KRegistrable {
    val maxTier: Int
        get() = rules.requirements.maxTier
}
