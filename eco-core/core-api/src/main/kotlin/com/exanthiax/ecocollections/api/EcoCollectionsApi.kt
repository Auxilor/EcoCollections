package com.exanthiax.ecocollections.api

import com.exanthiax.ecocollections.api.collection.CollectionsManager
import org.bukkit.Bukkit

interface EcoCollectionsApi {
    /** Every collection. */
    val collections: CollectionsManager

    companion object {
        @JvmStatic
        fun get(): EcoCollectionsApi =
            Bukkit.getServicesManager().load(EcoCollectionsApi::class.java) ?: error("EcoCollections is not enabled")
    }
}
