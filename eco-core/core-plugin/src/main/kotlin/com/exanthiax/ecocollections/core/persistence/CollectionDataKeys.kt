package com.exanthiax.ecocollections.core.persistence

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** Every persistent data key the plugin writes, created in one place. */
class CollectionDataKeys(private val plugin: EcoPlugin) {
    fun forCollection(id: String) = CollectionKeys(
        count = PersistentDataKey(plugin.createNamespacedKey("${id}_count"), PersistentDataKeyType.DOUBLE, 0.0),
        tier = PersistentDataKey(plugin.createNamespacedKey("${id}_tier"), PersistentDataKeyType.INT, 0),
        completed = PersistentDataKey(
            plugin.createNamespacedKey("${id}_completed"),
            PersistentDataKeyType.BOOLEAN,
            false
        ),
        unlocked = PersistentDataKey(plugin.createNamespacedKey("${id}_unlocked"), PersistentDataKeyType.BOOLEAN, false)
    )
}
