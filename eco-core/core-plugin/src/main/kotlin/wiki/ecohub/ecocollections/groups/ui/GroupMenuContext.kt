package wiki.ecohub.ecocollections.groups.ui

import wiki.ecohub.ecocollections.collections.service.counting.ManualCollectService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressStore
import wiki.ecohub.ecocollections.collections.service.progress.UnlockService
import wiki.ecohub.ecocollections.collections.ui.CollectionMessages
import wiki.ecohub.ecocollections.collections.ui.CollectionText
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
