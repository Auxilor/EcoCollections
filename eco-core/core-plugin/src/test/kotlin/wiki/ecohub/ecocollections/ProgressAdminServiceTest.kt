package wiki.ecohub.ecocollections

import wiki.ecohub.ecocollections.collections.service.leaderboard.LeaderboardService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressAdminService
import wiki.ecohub.ecocollections.api.event.CollectionCountSetEvent
import wiki.ecohub.ecocollections.api.event.CollectionResetEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ProgressAdminServiceTest {
    private val player = mockk<Player>()
    private val leaderboards = mockk<LeaderboardService>(relaxed = true)
    private val collection = collection()
    private val fake = FakeStore(collection)
    private val events = RecordingEvents()
    private val admin = ProgressAdminService(fake.store, leaderboards, events)

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `set count sets tier`() {
        admin.setCount(player, collection, 25.0)

        assertEquals(25.0, fake.count)
        assertEquals(2, fake.tier)
        assertFalse(fake.completed)
        verify { leaderboards.refresh(collection) }

        val event = events.fired.single() as CollectionCountSetEvent

        assertEquals(0.0, event.previousCount)
        assertEquals(25.0, event.count)
        assertEquals(2, event.tier)
    }

    @Test
    fun `set count to max completes`() {
        admin.setCount(player, collection, 30.0)

        assertTrue(fake.completed)
    }

    @Test
    fun `set tier is clamped`() {
        assertEquals(3, admin.setTier(player, collection, 9))

        assertEquals(30.0, fake.count)
        assertEquals(3, fake.tier)

        assertEquals(0, admin.setTier(player, collection, -1))

        assertEquals(0.0, fake.count)
        assertEquals(0, fake.tier)
    }

    @Test
    fun `reset clears everything`() {
        fake.count = 12.0
        fake.unlocked = true

        admin.reset(player, collection)

        assertEquals(0.0, fake.count)
        assertFalse(fake.unlocked)
        verify { leaderboards.refresh(collection) }
        assertSame(collection, (events.fired.single() as CollectionResetEvent).collection)
    }
}
