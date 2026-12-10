package com.exanthiax.ecocollections.api.progress

import com.exanthiax.ecocollections.api.collection.Collection
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' counts, tiers, completions and unlocks. */
interface CollectionProgressManager {
    /** The player's count in [collection]. */
    fun getCount(player: OfflinePlayer, collection: Collection): Double

    /** The tier the player has reached in [collection]; 0 for none. */
    fun getTier(player: OfflinePlayer, collection: Collection): Int

    /** If the player has reached the max tier and the completion was not cancelled. */
    fun isCompleted(player: OfflinePlayer, collection: Collection): Boolean

    /** If the collection has no unlock conditions, or the player has unlocked it. */
    fun isUnlocked(player: OfflinePlayer, collection: Collection): Boolean

    /**
     * Adds to the count as a count method would: checks the unlock and progress conditions, fires the
     * count gain, tier up and completion events, and gives each tier's rewards.
     */
    fun giveCount(player: Player, collection: Collection, amount: Double)

    /**
     * Unlocks the collection without checking its unlock conditions. Fires the unlock event.
     *
     * @return If the collection is unlocked afterwards.
     */
    fun unlock(player: Player, collection: Collection): Boolean

    /** Sets the count, and the tier and completion it reaches. Gives no rewards. */
    fun setCount(player: OfflinePlayer, collection: Collection, count: Double)

    /** Sets the count to what reaches [tier], clamped between 0 and the max tier. Gives no rewards. */
    fun setTier(player: OfflinePlayer, collection: Collection, tier: Int)

    /** Count, tier, completion and unlock back to their defaults. */
    fun reset(player: OfflinePlayer, collection: Collection)

    /** The player's progress added up across every collection. */
    fun getTotals(player: OfflinePlayer): ProgressTotals
}
