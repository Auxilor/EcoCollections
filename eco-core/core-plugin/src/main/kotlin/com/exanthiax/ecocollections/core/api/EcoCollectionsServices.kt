package com.exanthiax.ecocollections.core.api

import com.exanthiax.ecocollections.api.EcoCollectionsApi
import com.exanthiax.ecocollections.api.collection.CollectionsManager

/** The API, as registered with the services manager. */
class EcoCollectionsServices(
    override val collections: CollectionsManager
) : EcoCollectionsApi
