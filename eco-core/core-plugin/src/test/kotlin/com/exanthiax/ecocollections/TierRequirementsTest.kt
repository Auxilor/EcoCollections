package com.exanthiax.ecocollections

import com.exanthiax.ecocollections.collections.model.TierRequirements
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class TierRequirementsTest {
    private val requirements = TierRequirements(listOf(10.0, 20.0, 40.0))

    @Test
    fun `tier counts reached steps`() {
        assertEquals(0, requirements.tierFor(9.0))
        assertEquals(1, requirements.tierFor(10.0))
        assertEquals(2, requirements.tierFor(39.0))
        assertEquals(3, requirements.tierFor(1000.0))
    }

    @Test
    fun `no tier below zero count`() {
        assertEquals(0, requirements.tierFor(0.0))
        assertEquals(0, requirements.tierFor(Double.NaN))
    }

    @Test
    fun `count for tier`() {
        assertEquals(0.0, requirements.countFor(0))
        assertEquals(20.0, requirements.countFor(2))
    }

    @Test
    fun `next requirement stops at max`() {
        assertEquals(10.0, requirements.nextRequirement(0))
        assertNull(requirements.nextRequirement(3))
    }

    @Test
    fun `percent to next tier`() {
        assertEquals(50, requirements.percentToNext(1, 15.0))
        assertEquals(0, requirements.percentToNext(1, 5.0))
        assertEquals(100, requirements.percentToNext(3, 0.0))
    }

    @Test
    fun `percent of whole requirement`() {
        assertEquals(75, requirements.percentOf(2, 15.0))
        assertEquals(100, requirements.percentOf(1, 50.0))
    }

    @Test
    fun `reachable cuts at a non-rise`() {
        assertEquals(listOf(5.0, 8.0), TierRequirements.reachable(listOf(5.0, 8.0, 8.0, 20.0)).values)
        assertEquals(emptyList<Double>(), TierRequirements.reachable(listOf(0.0, 5.0)).values)
        assertEquals(listOf(1.0), TierRequirements.reachable(listOf(1.0, Double.POSITIVE_INFINITY)).values)
    }
}
