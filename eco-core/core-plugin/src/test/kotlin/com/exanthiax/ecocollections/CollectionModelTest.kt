package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.model.RewardMessages
import com.exanthiax.ecocollections.collections.model.Visibility
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CollectionModelTest {
    @Test
    fun `reward lines all then tier`() {
        val messages = RewardMessages(mapOf("all" to listOf("a"), "2" to listOf("b")))

        assertEquals(listOf("a", "b"), messages.forTier(2))
        assertEquals(listOf("a"), messages.forTier(3))
    }

    @Test
    fun `no reward lines`() {
        assertEquals(emptyList<String>(), RewardMessages(emptyMap()).forTier(1))
    }

    @Test
    fun `hidden before tier 1`() {
        val visibility = Visibility(hideWhenLocked = false, hideBeforeTier1 = true)

        assertFalse(visibility.isShown(unlocked = true, tier = 0))
        assertTrue(visibility.isShown(unlocked = true, tier = 1))
        assertTrue(visibility.isShown(unlocked = false, tier = 0))
    }

    @Test
    fun `hidden when locked`() {
        val visibility = Visibility(hideWhenLocked = true, hideBeforeTier1 = false)

        assertFalse(visibility.isShown(unlocked = false, tier = 0))
        assertTrue(visibility.isShown(unlocked = true, tier = 0))
    }
}
