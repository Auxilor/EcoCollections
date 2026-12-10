package com.exanthiax.ecocollections.collections.service.leaderboard

import com.exanthiax.ecocollections.api.collection.Collection
import com.exanthiax.ecocollections.api.leaderboard.LeaderboardsManager
import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardRank
import java.util.logging.Level
import java.util.logging.Logger

/**
 * The leaderboard of each collection's count, and of every player's total tiers. Swapped whole
 * on reload and read from every region on Folia.
 */
class LeaderboardService(
    private val logger: Logger,
    private val enabled: () -> Boolean
) : LeaderboardsManager {
    @Volatile
    private var boards = emptyMap<String, Leaderboard>()

    /** Ranks players by their total collection tiers; null before the first reload. */
    @Volatile
    var totals: Leaderboard? = null
        private set

    fun replace(boards: Map<String, Leaderboard>, totals: Leaderboard) {
        this.boards = boards
        this.totals = totals
    }

    /** [collection]'s leaderboard; null while leaderboards are disabled. */
    fun boardOf(collection: Collection): Leaderboard? = boards[collection.id]

    fun rank(player: OfflinePlayer, collection: Collection): LeaderboardRank =
        boardOf(collection)?.getRank(player.uniqueId) ?: LeaderboardRank.unranked()

    fun refresh(collection: Collection) {
        boardOf(collection)?.let(::refreshLogged)
    }

    /** [collections]' leaderboards and the totals leaderboard. */
    fun refreshAll(collections: List<Collection>) {
        (collections.mapNotNull(::boardOf) + listOfNotNull(totals)).forEach(::refreshLogged)
    }

    override fun isEnabled(): Boolean = enabled()

    override fun getPosition(player: OfflinePlayer, collection: Collection): Int? =
        boardOf(collection)?.getPosition(player.uniqueId)

    override fun getTop(collection: Collection, position: Int): OfflinePlayer? =
        boardOf(collection)?.getTop(position)?.player

    override fun getTotalPosition(player: OfflinePlayer): Int? =
        if (isEnabled()) totals?.getPosition(player.uniqueId) else null

    override fun getTotalTop(position: Int): OfflinePlayer? =
        if (isEnabled()) totals?.getTop(position)?.player else null

    private fun refreshLogged(leaderboard: Leaderboard) {
        leaderboard.refresh().exceptionally { error ->
            logger.log(Level.WARNING, "Failed to refresh a leaderboard", error)
            null
        }
    }
}
