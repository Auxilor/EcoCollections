package wiki.ecohub.ecocollections

import wiki.ecohub.ecocollections.api.collection.Collection as CollectionApi
import wiki.ecohub.ecocollections.collections.service.CollectionService
import wiki.ecohub.ecocollections.display.MenuPosition
import wiki.ecohub.ecocollections.display.MenuText
import wiki.ecohub.ecocollections.groups.service.CollectionGroup
import wiki.ecohub.ecocollections.groups.service.GroupDisplay
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ApiModelTest {
    @Test
    fun `collection is readable`() {
        val collection: CollectionApi = collection(unlock = gate(configured = true))

        assertEquals("wheat", collection.id)
        assertEquals("Wheat", collection.name)
        assertEquals("farming", collection.groupId)
        assertEquals(listOf(10.0, 20.0, 30.0), collection.requirements)
        assertEquals(3, collection.maxTier)
        assertTrue(collection.hasUnlockConditions)
    }

    @Test
    fun `no unlock conditions`() {
        assertFalse(collection().hasUnlockConditions)
    }

    @Test
    fun `group is readable`() {
        val group = group("farming", permission = "collections.farming", hidden = true)
        val allowed = mockk<Player> { every { hasPermission("collections.farming") } returns true }
        val denied = mockk<Player> { every { hasPermission("collections.farming") } returns false }

        assertEquals("Farming", group.name)
        assertEquals("collections.farming", group.permission)
        assertTrue(group.isHidden)
        assertTrue(group.canAccess(allowed))
        assertFalse(group.canAccess(denied))
    }

    @Test
    fun `empty permission lets all in`() {
        assertTrue(group("farming").canAccess(mockk()))
    }

    @Test
    fun `collections resolve loaded`() {
        val loaded = collection()
        val service = CollectionService(registryOf(loaded))
        val stale = mockk<CollectionApi> { every { id } returns "wheat" }
        val missing = mockk<CollectionApi> { every { id } returns "gone" }

        assertSame(loaded, service.loaded(stale))
        assertEquals(listOf(loaded), service.getCollections())
        assertThrows(IllegalArgumentException::class.java) { service.loaded(missing) }
    }
}

fun group(id: String, permission: String = "", hidden: Boolean = false): CollectionGroup = CollectionGroup(
    id = id,
    name = id.replaceFirstChar { it.uppercase() },
    permission = permission,
    display = GroupDisplay(
        icon = mockk(),
        position = MenuPosition(row = 1, column = 1, page = 1),
        text = MenuText(name = "", lore = emptyList()),
        isHidden = hidden
    )
)
