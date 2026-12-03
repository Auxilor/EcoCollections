package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.groups.service.GroupService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class GroupServiceTest {
    private val wheat = collection("wheat", groupId = "farming")
    private val stone = collection("stone", groupId = "mining")
    private val orphan = collection("orphan", groupId = "missing")
    private val collections = CollectionService(registryOf(wheat, stone, orphan))

    @Test
    fun `group of collection`() {
        val farming = group("farming")
        val groups = GroupService(registryOf(farming, group("mining")), collections) { "Default" }

        assertSame(farming, groups.getGroupOf(wheat))
        assertNull(groups.getGroupOf(orphan))
    }

    @Test
    fun `collections in group`() {
        val farming = group("farming")
        val groups = GroupService(registryOf(farming, group("mining")), collections) { "Default" }

        assertEquals(listOf(wheat), groups.getCollectionsIn(farming))
    }

    @Test
    fun `default group holds all`() {
        val groups = GroupService(registryOf(), collections) { "Default" }

        assertEquals(listOf(wheat, stone, orphan), groups.getCollectionsIn(group("default")))
    }

    @Test
    fun `listed skips hidden and locked`() {
        val open = group("open")
        val locked = group("locked", permission = "perm")
        val hidden = group("hidden", hidden = true)
        val groups = GroupService(registryOf(open, locked, hidden), collections) { "Default" }
        val player = mockk<Player> { every { hasPermission("perm") } returns false }

        assertEquals(listOf(open), groups.listedFor(player))
    }
}
