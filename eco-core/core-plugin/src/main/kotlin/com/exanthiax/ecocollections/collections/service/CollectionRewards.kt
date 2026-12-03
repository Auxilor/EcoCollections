package com.exanthiax.ecocollections.collections.service

import com.exanthiax.ecocollections.collections.model.RewardMessages
import wiki.ecohub.rules.chain.Chain

/** What a collection gives as it is progressed. */
class CollectionRewards(
    /** The `tier: all` tier-up effects. */
    val everyTier: Chain?,
    val byTier: Map<Int, Chain?>,
    val completion: Chain?,
    val messages: RewardMessages
)
