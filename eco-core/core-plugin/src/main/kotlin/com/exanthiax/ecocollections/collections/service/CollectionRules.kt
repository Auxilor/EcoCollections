package com.exanthiax.ecocollections.collections.service

import com.exanthiax.ecocollections.collections.model.TierRequirements
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.counter.Counter

/** How a collection is progressed. */
class CollectionRules(
    val requirements: TierRequirements,
    /** Empty in manual collect mode. */
    val countMethods: List<Counter>,
    val unlock: Gate,
    val progress: Gate,
    val manualCollectItems: List<TestableItem>
)
