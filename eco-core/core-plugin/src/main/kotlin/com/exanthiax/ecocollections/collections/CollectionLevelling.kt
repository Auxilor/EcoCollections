package com.exanthiax.ecocollections.collections

import com.exanthiax.ecocollections.api.event.PlayerCollectionCountGainEvent
import com.exanthiax.ecocollections.api.event.PlayerCollectionTierUpEvent
import com.exanthiax.ecocollections.api.getCollectionTier
import com.exanthiax.ecocollections.api.giveCollectionCount
import com.exanthiax.ecocollections.plugin
import org.bukkit.GameMode
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.LevelledKind
import wiki.ecohub.provider.protection.ExternalAFKService
import kotlin.collections.Collection as Elements

/**
 * Collections as a levelled kind, levelling in tiers through count: `has_collection_tier`
 * (still also `collection_tier_at_least`), `tier_up_collection`, `gain_collection_count`,
 * `give_collection_count` and `collection_count_multiplier`.
 */
internal object CollectionLevelling : LevelledKind<Collection>(
    name = "collection",
    plural = "collections",
    levelUpEvent = PlayerCollectionTierUpEvent::class.java,
    xpGainEvent = PlayerCollectionCountGainEvent::class.java,
    levelWord = "tier",
    xpWord = "count",
    oldIds = mapOf("has_collection_tier" to setOf("collection_tier_at_least"))
) {
    override fun get(id: String): Collection? = Collections.getByID(id)

    override fun all(): Elements<Collection> = Collections.values()

    override fun levelOf(player: Player, levelled: Collection): Int = player.getCollectionTier(levelled)

    override fun giveXp(player: Player, levelled: Collection, amount: Double) {
        player.giveCollectionCount(levelled, amount)
    }
}

/** If the player can gain progress in collections, from the `collections` section of config.yml. */
fun Player.canGainCollectionProgress(): Boolean {
    val config = plugin.configYml
    val disabledWorld = world.name in config.getStrings("collections.disabled-worlds")
    val creative = config.getBool("collections.prevent-while-creative") && gameMode in NO_PROGRESS_MODES
    val afk = config.getBool("collections.prevent-while-afk") && ExternalAFKService.isAfk(this)

    return !disabledWorld && !creative && !afk
}

private val NO_PROGRESS_MODES = setOf(GameMode.CREATIVE, GameMode.SPECTATOR)
