package com.exanthiax.ecocollections.libreforge

import com.exanthiax.ecocollections.collections.integration.CollectionLevelling
import com.exanthiax.ecocollections.collections.service.CollectionService
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoCollections adds. */
class LibreforgeRegistrations(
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
