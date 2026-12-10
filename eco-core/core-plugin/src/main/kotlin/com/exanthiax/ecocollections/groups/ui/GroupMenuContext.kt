package com.exanthiax.ecocollections.groups.ui

import com.exanthiax.ecocollections.collections.service.counting.ManualCollectService
import com.exanthiax.ecocollections.collections.service.progress.ProgressStore
import com.exanthiax.ecocollections.collections.service.progress.UnlockService
import com.exanthiax.ecocollections.collections.ui.CollectionMessages
import com.exanthiax.ecocollections.collections.ui.CollectionText
import wiki.ecohub.core.plugin.EcoPlugin

/** What a group menu reads and acts through. */
class GroupMenuContext(
    val plugin: EcoPlugin,
    val store: ProgressStore,
    val unlocks: UnlockService,
    val manualCollect: ManualCollectService,
    val messages: CollectionMessages,
    val text: CollectionText
)
