package com.exanthiax.ecocollections.api.progress

/** A player's progress added up across every collection. */
data class ProgressTotals(
    /** Tiers, added up. */
    val tiers: Int,

    /** Collections completed. */
    val completed: Int,

    /** Collections unlocked, counting those with no unlock conditions. */
    val unlocked: Int
)
