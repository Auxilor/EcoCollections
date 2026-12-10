package com.exanthiax.ecocollections.commands

import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.leaderboard.LeaderboardService
import com.exanthiax.ecocollections.collections.service.progress.ProgressAdminService
import com.exanthiax.ecocollections.collections.service.progress.ProgressService
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import com.exanthiax.ecocollections.groups.service.GroupService

/** What the commands read and change. */
class CommandServices(
    val collections: CollectionService,
    val groups: GroupService,
    val progress: ProgressService,
    val unlocks: UnlockService,
    val admin: ProgressAdminService,
    val leaderboards: LeaderboardService
)
