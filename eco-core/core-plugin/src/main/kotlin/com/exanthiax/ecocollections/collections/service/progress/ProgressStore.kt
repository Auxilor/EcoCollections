package com.exanthiax.ecocollections.collections.service.progress

import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.core.persistence.CollectionKeys
import org.bukkit.OfflinePlayer
import wiki.ecohub.core.Eco
import wiki.ecohub.game.entity.player.profile
import java.util.UUID

/** Reads and writes what a player has in each collection. */
class ProgressStore {
    fun count(player: OfflinePlayer, collection: Collection): Double = player.profile.read(collection.keys.count)

    fun setCount(player: OfflinePlayer, collection: Collection, count: Double) {
        player.profile.write(collection.keys.count, count)
    }

    fun tier(player: OfflinePlayer, keys: CollectionKeys): Int = player.profile.read(keys.tier)

    fun setTier(player: OfflinePlayer, collection: Collection, tier: Int) {
        player.profile.write(collection.keys.tier, tier)
    }

    fun isCompleted(player: OfflinePlayer, collection: Collection): Boolean =
        player.profile.read(collection.keys.completed)

    fun setCompleted(player: OfflinePlayer, collection: Collection, completed: Boolean) {
        player.profile.write(collection.keys.completed, completed)
    }

    /** The saved unlock flag, whether or not the collection has unlock conditions. */
    fun isUnlocked(player: OfflinePlayer, collection: Collection): Boolean =
        player.profile.read(collection.keys.unlocked)

    fun setUnlocked(player: OfflinePlayer, collection: Collection) {
        player.profile.write(collection.keys.unlocked, true)
    }

    /** Count, tier, completion and unlock back to their defaults. */
    fun reset(player: OfflinePlayer, collection: Collection) {
        player.profile.write(collection.keys.count, 0.0)
        player.profile.write(collection.keys.tier, 0)
        player.profile.write(collection.keys.completed, false)
        player.profile.write(collection.keys.unlocked, false)
    }

    /** Each of [players]' tier in [collection], in one bulk read. */
    fun tiers(players: Set<UUID>, collection: Collection): Map<UUID, Int> =
        Eco.get().readAllProfileValues(players, collection.keys.tier)
}
