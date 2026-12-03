package com.exanthiax.ecocollections.collections.model

/** A collection's `reward-messages`: the `all` lines for every tier, then each tier's own. */
class RewardMessages(private val lines: Map<String, List<String>>) {
    fun forTier(tier: Int): List<String> = lines[ALL].orEmpty() + lines[tier.toString()].orEmpty()

    private companion object {
        const val ALL = "all"
    }
}
