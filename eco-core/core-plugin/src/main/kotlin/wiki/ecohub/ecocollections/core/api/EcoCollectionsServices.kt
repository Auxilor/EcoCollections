package wiki.ecohub.ecocollections.core.api

import wiki.ecohub.ecocollections.api.EcoCollectionsApi
import wiki.ecohub.ecocollections.api.collection.CollectionsManager
import wiki.ecohub.ecocollections.api.group.GroupsManager
import wiki.ecohub.ecocollections.api.leaderboard.LeaderboardsManager
import wiki.ecohub.ecocollections.api.menu.MenusManager
import wiki.ecohub.ecocollections.api.progress.CollectionProgressManager

/** The API, as registered with the services manager. */
class EcoCollectionsServices(
    override val collections: CollectionsManager,
    override val groups: GroupsManager,
    override val progress: CollectionProgressManager,
    override val leaderboards: LeaderboardsManager,
    override val menus: MenusManager
) : EcoCollectionsApi
