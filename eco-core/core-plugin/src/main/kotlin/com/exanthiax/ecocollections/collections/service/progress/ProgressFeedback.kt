package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.collections.service.Collection
import org.bukkit.entity.Player

/** What a player is told as they progress, at the moment each change is saved. */
interface ProgressFeedback {
    fun countGained(player: Player, collection: Collection, amount: Double)

    fun tierReached(player: Player, collection: Collection, previousTier: Int, tier: Int)

    fun completed(player: Player, collection: Collection)

    fun unlocked(player: Player, collection: Collection)
}
