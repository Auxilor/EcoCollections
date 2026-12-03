package com.exanthiax.ecocollections.collections.service.counting

import com.exanthiax.ecocollections.collections.service.Collection
import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.counter.Counter

/** Binds each collection's count methods, so the triggers they listen for give count. */
class CountBindingService(private val accumulatorFor: (Collection) -> Accumulator) {
    @Volatile
    private var bound = emptyList<Counter>()

    /** Unbinds what was bound before, then binds [collections]' count methods. */
    fun bind(collections: List<Collection>) {
        unbindAll()

        bound = collections.flatMap { collection ->
            val accumulator = accumulatorFor(collection)
            collection.rules.countMethods.onEach { it.bind(accumulator) }
        }
    }

    fun unbindAll() {
        bound.forEach(Counter::unbind)
        bound = emptyList()
    }
}
