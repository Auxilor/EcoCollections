package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.model.CollectResult
import com.exanthiax.ecocollections.collections.model.RewardMessages
import com.exanthiax.ecocollections.collections.model.TierRequirements
import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.CollectionRewards
import com.exanthiax.ecocollections.collections.service.CollectionRules
import com.exanthiax.ecocollections.collections.service.counting.CountBindingService
import com.exanthiax.ecocollections.collections.service.counting.ManualCollectService
import com.exanthiax.ecocollections.collections.service.progress.ProgressService
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.counter.Counter

class CountingTest {
    private val player = mockk<Player>()

    private fun counted(counter: Counter): Collection {
        val base = collection()

        return Collection(
            id = base.id,
            name = base.name,
            display = base.display,
            rules = CollectionRules(TierRequirements(listOf(1.0)), listOf(counter), gate(), gate(), emptyList()),
            rewards = CollectionRewards(null, emptyMap(), null, RewardMessages(emptyMap())),
            keys = base.keys
        )
    }

    @Test
    fun `binds and unbinds counters`() {
        val counter = mockk<Counter>(relaxed = true)
        val accumulator = mockk<Accumulator>()
        val bindings = CountBindingService { accumulator }

        bindings.bind(listOf(counted(counter)))
        bindings.unbindAll()

        verify { counter.bind(accumulator) }
        verify(exactly = 1) { counter.unbind() }
    }

    @Test
    fun `rebinding unbinds first`() {
        val counter = mockk<Counter>(relaxed = true)
        val bindings = CountBindingService { mockk() }

        bindings.bind(listOf(counted(counter)))
        bindings.bind(emptyList())

        verify(exactly = 1) { counter.unbind() }
    }

    @Test
    fun `manual collect denied`() {
        val collection = collection()
        val progress = mockk<ProgressService>(relaxed = true)
        val manual = ManualCollectService(FakeStore(collection).store, progress, { false }, { true }, { true })

        assertEquals(CollectResult.DENIED, manual.collect(player, collection, all = true))
        assertEquals(CollectResult.DENIED, manual.collectAll(player, listOf(collection)))
        verify(exactly = 0) { progress.giveCount(any(), any(), any()) }
    }

    @Test
    fun `manual collect conditions`() {
        val collection = collection(progress = gate(configured = true, met = false))
        val manual = ManualCollectService(FakeStore(collection).store, mockk(), { true }, { true }, { true })

        assertEquals(CollectResult.DENIED, manual.collect(player, collection, all = false))
    }
}
