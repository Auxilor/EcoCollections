package com.exanthiax.ecocollections.api.collection

/** A collection loaded from config. */
interface Collection {
    /** The collection's config id. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The ID of the group this collection is shown in. */
    val groupId: String

    /** The count that reaches each tier, tier 1 first. */
    val requirements: List<Double>

    /** The highest tier, the number of [requirements]. */
    val maxTier: Int

    /** If players must meet unlock conditions before this collection counts. */
    val hasUnlockConditions: Boolean
}
