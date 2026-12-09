package com.exanthiax.ecocollections.libreforge

import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectUnlockCollection(
    private val collections: CollectionService,
    private val store: ProgressStore,
    private val unlocks: UnlockService
) : Effect<NoCompileData>("unlock_collection") {
    override val description = "Unlocks the specified collection for the player if it is not already unlocked."

    override val categories = setOf("player")

    override val additionalInfo = listOf(
        "Has no effect if the player has already unlocked the collection.",
        "Has no effect if the unlock event is cancelled."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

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
            description = "The collection to unlock for the player.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player ?: return false
        return collections.getCollection(config.getString("collection").lowercase())
            ?.let { collection ->
                !store.isUnlocked(player, collection) && unlocks.forceUnlock(player, collection)
            } == true
    }
}
