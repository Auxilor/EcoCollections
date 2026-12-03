package com.exanthiax.ecocollections.collections.service

import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.holder.EmptyProvidedHolder

/**
 * Conditions a player must meet. With none configured every player meets them, even when a
 * configured one failed to compile.
 */
class Gate(
    private val conditions: ConditionList,
    val isConfigured: Boolean,
    /** One line per configured condition: its `description`, or else its id. */
    val descriptions: List<String> = emptyList()
) {
    fun isMet(player: Player): Boolean =
        !isConfigured || conditions.areMet(player.toDispatcher(), EmptyProvidedHolder)
}
