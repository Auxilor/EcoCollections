package com.exanthiax.ecocollections.collections.model

/** When a collection is left out of its group's menu. */
data class Visibility(
    val hideWhenLocked: Boolean,
    val hideBeforeTier1: Boolean
) {
    /** If the collection is shown to a player with it [unlocked] at [tier], before `show-locked-collections`. */
    fun isShown(unlocked: Boolean, tier: Int): Boolean =
        if (unlocked) !(hideBeforeTier1 && tier == 0) else !hideWhenLocked
}
