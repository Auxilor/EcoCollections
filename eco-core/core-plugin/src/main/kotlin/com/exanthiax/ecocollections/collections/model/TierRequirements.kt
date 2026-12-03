package com.exanthiax.ecocollections.collections.model

/** The cumulative count needed for each tier, tier 1 first, each greater than the one before. */
class TierRequirements(val values: List<Double>) {
    val maxTier: Int
        get() = values.size

    /** The tier [count] reaches. */
    fun tierFor(count: Double): Int =
        if (!count.isFinite() || count <= 0.0) 0 else values.count { it <= count }

    /** The count that reaches [tier], 0 for tier 0. */
    fun countFor(tier: Int): Double = if (tier <= 0) 0.0 else values[tier - 1]

    /** The count needed for the tier after [tier], or null at the max tier. */
    fun nextRequirement(tier: Int): Double? = values.getOrNull(tier)

    /** [nextRequirement] as a whole count, or null at the max tier. */
    fun nextCount(tier: Int): Long? = nextRequirement(tier)?.toLong()

    /** How far [count] is from [tier] to the next, from 0 to 100; 100 at the max tier. */
    fun percentToNext(tier: Int, count: Double): Int {
        if (tier >= maxTier) {
            return PERCENT
        }

        val required = values[tier]
        val previous = if (tier > 0) values[tier - 1] else 0.0

        return toPercent((count - previous) / (required - previous))
    }

    /** How much of [tier]'s whole requirement [count] covers, from 0 to 100. */
    fun percentOf(tier: Int, count: Double): Int {
        val requirement = values[tier - 1]

        return if (requirement > 0) {
            toPercent(count / requirement)
        } else {
            PERCENT
        }
    }

    private fun toPercent(fraction: Double): Int =
        (fraction * PERCENT).coerceIn(minimumValue = 0.0, maximumValue = PERCENT.toDouble()).toInt()

    companion object {
        private const val PERCENT = 100

        /**
         * [configured] cut off at the first requirement that is not finite and strictly greater than
         * the one before it (or than 0 for tier 1). Such a tier can never be reached.
         */
        fun reachable(configured: List<Double>): TierRequirements {
            var previous = 0.0

            return TierRequirements(
                configured.takeWhile { requirement ->
                    (requirement.isFinite() && requirement > previous).also { previous = requirement }
                }
            )
        }
    }
}
