package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot

/** A [ProgressStore] mock that keeps one player's values for one collection in memory. */
class FakeStore(collection: Collection) {
    var count = 0.0
    var tier = 0
    var completed = false
    var unlocked = false

    val store: ProgressStore = mockk {
        val countSlot = slot<Double>()
        val tierSlot = slot<Int>()
        val completedSlot = slot<Boolean>()

        every { count(any(), collection) } answers { count }
        every { setCount(any(), collection, capture(countSlot)) } answers { count = countSlot.captured }
        every { tier(any(), collection.keys) } answers { tier }
        every { setTier(any(), collection, capture(tierSlot)) } answers { tier = tierSlot.captured }
        every { isCompleted(any(), collection) } answers { completed }
        every { setCompleted(any(), collection, capture(completedSlot)) } answers { completed = completedSlot.captured }
        every { isUnlocked(any(), collection) } answers { unlocked }
        every { setUnlocked(any(), collection) } answers { unlocked = true }
        every { reset(any(), collection) } answers {
            count = 0.0
            tier = 0
            completed = false
            unlocked = false
        }
    }
}
