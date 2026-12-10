package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.model.RewardMessages
import com.exanthiax.ecocollections.collections.model.TierRequirements
import com.exanthiax.ecocollections.collections.model.Visibility
import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.CollectionDisplay
import com.exanthiax.ecocollections.collections.service.CollectionRewards
import com.exanthiax.ecocollections.collections.service.CollectionRules
import com.exanthiax.ecocollections.collections.service.Gate
import com.exanthiax.ecocollections.core.event.EventDispatcher
import com.exanthiax.ecocollections.core.registry.ConfigDrivenRegistry
import com.exanthiax.ecocollections.core.persistence.CollectionKeys
import com.exanthiax.ecocollections.display.MenuPosition
import io.mockk.every
import io.mockk.mockk
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import wiki.ecohub.core.registry.KRegistrable
import java.util.concurrent.CopyOnWriteArrayList

/** A gate that is configured and met or not, or not configured at all. */
fun gate(configured: Boolean = false, met: Boolean = true): Gate = mockk {
    every { isConfigured } returns configured
    every { isMet(any()) } returns (!configured || met)
    every { descriptions } returns emptyList()
}

fun collection(
    id: String = "wheat",
    groupId: String = "farming",
    requirements: List<Double> = listOf(10.0, 20.0, 30.0),
    unlock: Gate = gate(),
    progress: Gate = gate()
): Collection = Collection(
    id = id,
    name = "Wheat",
    display = CollectionDisplay(
        groupId = groupId,
        icon = mockk(),
        position = MenuPosition(row = 1, column = 1, page = 1),
        lore = emptyList(),
        description = emptyList(),
        visibility = Visibility(hideWhenLocked = false, hideBeforeTier1 = false)
    ),
    rules = CollectionRules(TierRequirements(requirements), emptyList(), unlock, progress, emptyList()),
    rewards = CollectionRewards(null, emptyMap(), null, RewardMessages(emptyMap())),
    keys = CollectionKeys(mockk(), mockk(), mockk(), mockk())
)

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}

/** A registry mock holding [values], found by ID. */
fun <T : KRegistrable> registryOf(vararg values: T): ConfigDrivenRegistry<T> = mockk {
    every { all() } returns values.toList()
    every { find(any()) } answers { values.firstOrNull { value -> value.id == firstArg<String>() } }
}
