package wiki.ecohub.ecocollections.collections.service.progress

import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecocollections.api.event.CollectionCountSetEvent
import wiki.ecohub.ecocollections.api.event.CollectionResetEvent
import wiki.ecohub.ecocollections.collections.service.Collection
import wiki.ecohub.ecocollections.collections.service.leaderboard.LeaderboardService
import wiki.ecohub.ecocollections.core.event.EventDispatcher
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer

/**
 * Direct changes to a player's progress, from commands and the API. They give no rewards and fire
 * only [CollectionCountSetEvent] and [CollectionResetEvent], after the change.
 */
class ProgressAdminService(
    private val store: ProgressStore,
    private val leaderboards: LeaderboardService,
    private val events: EventDispatcher
) {
    /** Sets the count, and the tier and completion it reaches. */
    fun setCount(player: OfflinePlayer, collection: Collection, count: Double) {
        val tier = collection.rules.requirements.tierFor(count)
        val previousCount = store.count(player, collection)

        store.setCount(player, collection, count)
        store.setTier(player, collection, tier)
        store.setCompleted(player, collection, tier == collection.maxTier)
        leaderboards.refresh(collection)
        val isAsync = !Bukkit.getServer().isTickThread()
        events.dispatch(CollectionCountSetEvent(player, collection, previousCount, count, tier, isAsync))
    }

    /**
     * Sets the count to what reaches [tier], clamped between 0 and the max tier.
     *
     * @return The tier set.
     */
    fun setTier(player: OfflinePlayer, collection: Collection, tier: Int): Int {
        val clamped = tier.coerceIn(minimumValue = 0, maximumValue = collection.maxTier)

        setCount(player, collection, collection.rules.requirements.countFor(clamped))

        return clamped
    }

    /** Count, tier, completion and unlock back to their defaults. */
    fun reset(player: OfflinePlayer, collection: Collection) {
        store.reset(player, collection)
        leaderboards.refresh(collection)
        events.dispatch(CollectionResetEvent(player, collection, isAsync = !Bukkit.getServer().isTickThread()))
    }
}
