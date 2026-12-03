package com.exanthiax.ecocollections.api

import com.exanthiax.ecocollections.api.collection.CollectionsManager
import com.exanthiax.ecocollections.api.group.GroupsManager
import com.exanthiax.ecocollections.api.leaderboard.LeaderboardsManager
import com.exanthiax.ecocollections.api.menu.MenusManager
import com.exanthiax.ecocollections.api.progress.CollectionProgressManager
import org.bukkit.Bukkit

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

    companion object {
        @JvmStatic
        fun get(): EcoCollectionsApi =
            Bukkit.getServicesManager().load(EcoCollectionsApi::class.java) ?: error("EcoCollections is not enabled")
    }
}
