package com.exanthiax.ecocollections.collections.model

/** What a manual collect did. */
enum class CollectResult {
    /** The player may not gain progress now, so nothing was taken. */
    DENIED,

    /** No matching items were taken. */
    NOTHING,

    /** Items were taken and counted. */
    COLLECTED
}
