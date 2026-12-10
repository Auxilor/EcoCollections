package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.api.event.PlayerCollectionCountGainEvent
import com.exanthiax.ecocollections.collections.service.Collection
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.XpGainEvent

/** [PlayerCollectionCountGainEvent] as the progression module's XP gain event, for the collection levelled kind. */
class CollectionCountGainEvent(
    player: Player,
    override val levelled: Collection,
    amount: Double
) : PlayerCollectionCountGainEvent(player, levelled, amount), XpGainEvent<Collection> {
    override var xp: Double
        get() = amount
        set(value) {
            amount = value
        }
}
