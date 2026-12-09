package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.collections.service.Collection
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.progression.level.LevelUpDispatcher
import wiki.ecohub.rules.trigger.DispatchedTrigger
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData

/** Runs a collection's tier-up and completion effects. */
class RewardService(
    private val tierUpTrigger: () -> Trigger,
    private val completeTrigger: Trigger
) {
    /**
     * The `all` chain, then [tier]'s own, once for each tier crossed so each run describes its
     * own tier. The placeholders are `%tier%`, `%tier_2%` and so on, as everything an owner
     * writes is phrased in tiers, and the trigger value is the tier reached.
     */
    fun tierReached(player: Player, collection: Collection, tier: Int) {
        for (chain in listOf(collection.rewards.everyTier, collection.rewards.byTier[tier])) {
            LevelUpDispatcher.dispatch(
                player.toDispatcher(),
                tierUpTrigger(),
                chain ?: continue,
                tier,
                TriggerData(player = player, location = player.location, value = tier.toDouble()),
                type = "tier"
            )
        }
    }

    fun completed(player: Player, collection: Collection) {
        collection.rewards.completion?.trigger(
            DispatchedTrigger(
                player.toDispatcher(),
                completeTrigger,
                TriggerData(player = player, location = player.location)
            )
        )
    }
}
