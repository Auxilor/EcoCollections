package wiki.ecohub.ecocollections.api

import wiki.ecohub.ecocollections.api.collection.CollectionsManager
import wiki.ecohub.ecocollections.api.group.GroupsManager
import wiki.ecohub.ecocollections.api.leaderboard.LeaderboardsManager
import wiki.ecohub.ecocollections.api.menu.MenusManager
import wiki.ecohub.ecocollections.api.progress.CollectionProgressManager
import org.bukkit.Bukkit

/** The public EcoCollections API, registered with the Bukkit services manager. */
interface EcoCollectionsApi {
    /** Every collection. */
    val collections: CollectionsManager

    /** Every collection group, and which collections each holds. */
    val groups: GroupsManager

    /** Players' counts, tiers, completions and unlocks. */
    val progress: CollectionProgressManager

    /** Each collection's count leaderboard, and the total tiers leaderboard. */
    val leaderboards: LeaderboardsManager

    /** Opening the collection menus. */
    val menus: MenusManager

    /** Access to the registered API. */
    companion object {
        /**
         * Get the registered API.
         *
         * @return The API.
         * @throws IllegalStateException If EcoCollections is not enabled.
         */
        @JvmStatic
        fun get(): EcoCollectionsApi =
            Bukkit.getServicesManager().load(EcoCollectionsApi::class.java) ?: error("EcoCollections is not enabled")
    }
}
