package com.exanthiax.ecocollections.libreforge

import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionCollectionUnlocked(
    private val collections: CollectionService,
    private val unlocks: UnlockService
) : Condition<NoCompileData>("collection_unlocked") {
    override val description = "Passes when the player has unlocked the specified collection."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "collection",
            message = "You must specify the collection!",
            getter = Config::getString
        ) {
            collections.getCollection(it.lowercase()) != null
        }
        describe(
            "collection",
            description = "The collection to check the unlock status of.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        return collections.getCollection(config.getString("collection").lowercase())
            ?.let { collection -> unlocks.isUnlocked(player, collection) } == true
    }
}
