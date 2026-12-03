package com.exanthiax.ecocollections.core.api

import com.exanthiax.ecocollections.api.EcoCollectionsApi
import com.exanthiax.ecocollections.api.collection.CollectionsManager
import com.exanthiax.ecocollections.api.group.GroupsManager
import com.exanthiax.ecocollections.api.leaderboard.LeaderboardsManager
import com.exanthiax.ecocollections.api.menu.MenusManager
import com.exanthiax.ecocollections.api.progress.CollectionProgressManager

/** The API, as registered with the services manager. */
class EcoCollectionsServices(
    override val collections: CollectionsManager,
    override val groups: GroupsManager,
    override val progress: CollectionProgressManager,
    override val leaderboards: LeaderboardsManager,
    override val menus: MenusManager
) : EcoCollectionsApi
