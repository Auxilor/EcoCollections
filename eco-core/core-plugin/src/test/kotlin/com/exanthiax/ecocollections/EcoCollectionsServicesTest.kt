package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.api.collection.CollectionsManager
import com.exanthiax.ecocollections.api.group.GroupsManager
import com.exanthiax.ecocollections.api.leaderboard.LeaderboardsManager
import com.exanthiax.ecocollections.api.menu.MenusManager
import com.exanthiax.ecocollections.api.progress.CollectionProgressManager
import com.exanthiax.ecocollections.core.api.EcoCollectionsServices
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class EcoCollectionsServicesTest {
    @Test
    fun `api exposes each manager`() {
        val collections = mockk<CollectionsManager>()
        val groups = mockk<GroupsManager>()
        val progress = mockk<CollectionProgressManager>()
        val leaderboards = mockk<LeaderboardsManager>()
        val menus = mockk<MenusManager>()

        val api = EcoCollectionsServices(collections, groups, progress, leaderboards, menus)

        assertSame(collections, api.collections)
        assertSame(groups, api.groups)
        assertSame(progress, api.progress)
        assertSame(leaderboards, api.leaderboards)
        assertSame(menus, api.menus)
    }
}
