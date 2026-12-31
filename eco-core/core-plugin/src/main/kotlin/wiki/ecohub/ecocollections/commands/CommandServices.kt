package wiki.ecohub.ecocollections.commands

import wiki.ecohub.ecocollections.collections.service.CollectionService
import wiki.ecohub.ecocollections.collections.service.leaderboard.LeaderboardService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressAdminService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressService
import wiki.ecohub.ecocollections.collections.service.progress.UnlockService
import wiki.ecohub.ecocollections.groups.service.GroupService

/** What the commands read and change. */
class CommandServices(
    val collections: CollectionService,
    val groups: GroupService,
    val progress: ProgressService,
    val unlocks: UnlockService,
    val admin: ProgressAdminService,
    val leaderboards: LeaderboardService
)
