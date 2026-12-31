package wiki.ecohub.ecocollections.effectssystem

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecocollections.collections.integration.CollectionLevelling
import wiki.ecohub.ecocollections.collections.service.CollectionService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressStore
import wiki.ecohub.ecocollections.collections.service.progress.UnlockService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.Triggers

/** Every effects system node EcoCollections adds. */
class EffectsSystemRegistrations(
    private val plugin: EcoPlugin,
    private val levelling: CollectionLevelling,
    private val collections: CollectionService,
    private val store: ProgressStore,
    private val unlocks: UnlockService
) {
    fun register() {
        levelling.register(plugin)
        Triggers.register(TriggerCollectionComplete)
        Triggers.register(TriggerCollectionUnlock)
        Conditions.register(ConditionCollectionComplete(collections, store))
        Conditions.register(ConditionCollectionUnlocked(collections, unlocks))
        Effects.register(EffectUnlockCollection(collections, store, unlocks))
    }
}
