package com.exanthiax.ecocollections.collections.service.counting

import com.exanthiax.ecocollections.collections.model.CollectResult
import com.exanthiax.ecocollections.collections.service.Collection
import com.exanthiax.ecocollections.collections.service.progress.ProgressService
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * Manual collect mode: takes a collection's items from a player's inventory and counts them. With
 * `prevent-over-count`, it stops at the count of the last tier.
 */
class ManualCollectService(
    private val store: ProgressStore,
    private val progress: ProgressService,
    private val canGain: (Player) -> Boolean,
    private val preventOverCount: () -> Boolean,
    private val enabled: () -> Boolean
) {
    /** `manual-collect-mode.enabled`: count comes from collecting items in the group menu, not count methods. */
    val isEnabled: Boolean
        get() = enabled()

    /** Takes one matching item, or every one when [all], from [player]'s inventory into [collection]. */
    fun collect(player: Player, collection: Collection, all: Boolean): CollectResult =
        if (!canGain(player) || !collection.rules.progress.isMet(player)) {
            CollectResult.DENIED
        } else {
            take(player, collection, all)
        }

    /** Takes every matching item for each of [collections] whose conditions [player] meets. */
    fun collectAll(player: Player, collections: List<Collection>): CollectResult {
        if (!canGain(player)) {
            return CollectResult.DENIED
        }

        var collected = false

        for (collection in collections) {
            if (collection.rules.progress.isMet(player) && take(player, collection, true) == CollectResult.COLLECTED) {
                collected = true
            }
        }

        return if (collected) CollectResult.COLLECTED else CollectResult.NOTHING
    }

    private fun take(player: Player, collection: Collection, all: Boolean): CollectResult {
        val removed = removeItems(player, collection, all)

        if (removed > 0) {
            progress.giveCount(player, collection, removed.toDouble())
        }

        return if (removed > 0) CollectResult.COLLECTED else CollectResult.NOTHING
    }

    private fun removeItems(player: Player, collection: Collection, all: Boolean): Int {
        val room = roomLeft(player, collection)
        val wanted = when {
            room <= 0.0 -> 0
            all -> room.toInt()
            else -> 1
        }
        val inventory = player.inventory
        var remaining = wanted

        for (slot in inventory.storageContents.indices) {
            val item = inventory.getItem(slot)

            if (remaining > 0 && item != null && isCollectable(item, collection)) {
                val taken = minOf(a = item.amount, b = remaining)
                item.amount -= taken
                remaining -= taken
                inventory.setItem(slot, if (item.amount <= 0) null else item)
            }
        }

        return wanted - remaining
    }

    private fun roomLeft(player: Player, collection: Collection): Double {
        val current = store.count(player, collection)

        return if (preventOverCount()) {
            (collection.rules.requirements.values.lastOrNull() ?: current) - current
        } else {
            Double.POSITIVE_INFINITY
        }
    }

    private fun isCollectable(item: ItemStack, collection: Collection): Boolean =
        !item.type.isAir && collection.rules.manualCollectItems.any { item.isSimilar(it.getItem()) }
}
