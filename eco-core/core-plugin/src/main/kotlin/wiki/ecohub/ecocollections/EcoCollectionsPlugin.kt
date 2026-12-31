package wiki.ecohub.ecocollections

import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecocollections.api.EcoCollectionsApi
import wiki.ecohub.ecocollections.collections.integration.CollectionLevelling
import wiki.ecohub.ecocollections.collections.integration.CollectionLoader
import wiki.ecohub.ecocollections.collections.integration.CollectionPlaceholders
import wiki.ecohub.ecocollections.collections.integration.LeaderboardRegistrar
import wiki.ecohub.ecocollections.collections.integration.ProgressSettings
import wiki.ecohub.ecocollections.collections.service.Collection
import wiki.ecohub.ecocollections.collections.service.CollectionService
import wiki.ecohub.ecocollections.collections.service.counting.CountBindingService
import wiki.ecohub.ecocollections.collections.service.counting.ManualCollectService
import wiki.ecohub.ecocollections.collections.service.leaderboard.LeaderboardService
import wiki.ecohub.ecocollections.collections.service.progress.CollectionProgressService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressAdminService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressStore
import wiki.ecohub.ecocollections.collections.service.progress.RewardService
import wiki.ecohub.ecocollections.collections.service.progress.TotalsService
import wiki.ecohub.ecocollections.collections.service.progress.UnlockService
import wiki.ecohub.ecocollections.collections.ui.CollectionMenu
import wiki.ecohub.ecocollections.collections.ui.CollectionMessages
import wiki.ecohub.ecocollections.collections.ui.CollectionText
import wiki.ecohub.ecocollections.commands.CommandServices
import wiki.ecohub.ecocollections.commands.collectionsCommand
import wiki.ecohub.ecocollections.commands.ecoCollectionsCommand
import wiki.ecohub.ecocollections.core.api.EcoCollectionsServices
import wiki.ecohub.ecocollections.core.error.LoadReport
import wiki.ecohub.ecocollections.core.event.BukkitEventDispatcher
import wiki.ecohub.ecocollections.core.persistence.CollectionDataKeys
import wiki.ecohub.ecocollections.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecocollections.core.registry.CategoryOptions
import wiki.ecohub.ecocollections.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecocollections.display.MenuNavigation
import wiki.ecohub.ecocollections.effectssystem.EffectsSystemRegistrations
import wiki.ecohub.ecocollections.effectssystem.TriggerCollectionComplete
import wiki.ecohub.ecocollections.effectssystem.TriggerCollectionUnlock
import wiki.ecohub.ecocollections.groups.integration.GroupLoader
import wiki.ecohub.ecocollections.groups.integration.MissingGroupWarnings
import wiki.ecohub.ecocollections.groups.service.CollectionGroup
import wiki.ecohub.ecocollections.groups.service.GroupService
import wiki.ecohub.ecocollections.groups.ui.CollectionIcons
import wiki.ecohub.ecocollections.groups.ui.CollectionsMenu
import wiki.ecohub.ecocollections.groups.ui.GroupMenu
import wiki.ecohub.ecocollections.groups.ui.GroupMenuContext
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ecocollections.api.collection.Collection as CollectionApi
import wiki.ecohub.ecocollections.api.group.CollectionGroup as CollectionGroupApi

/** Composition root: wiring only. */
class EcoCollectionsPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val keys = CollectionDataKeys(this)
    private val settings = ProgressSettings(this)
    private val store = ProgressStore()

    private val groupRegistry = ConfigDrivenRegistry<CollectionGroup>(
        id = "group",
        directory = "groups",
        displayName = "groups",
        loader = GroupLoader(),
        report = report
    )
    private val collectionRegistry = ConfigDrivenRegistry<Collection>(
        id = "collection",
        directory = "collections",
        displayName = "collections",
        loader = CollectionLoader(this, keys, settings, store),
        report = report,
        options = CategoryOptions(onBeforeReload = ::unbindCounts)
    )

    private val collections = CollectionService(collectionRegistry)
    private val groups = GroupService(groupRegistry, collections) {
        StringUtils.format(langYml.getString("groups.default-group-name"))
    }
    private val leaderboards = LeaderboardService(logger) { configYml.getBool("leaderboards.enabled") }
    private val messages = CollectionMessages(this)
    private val unlocks = UnlockService(store, BukkitEventDispatcher, messages)
    private val rewards = RewardService(::levelUpTrigger, TriggerCollectionComplete)
    private val progress = ProgressService(store, unlocks, BukkitEventDispatcher, rewards, messages)
    private val admin = ProgressAdminService(store, leaderboards, BukkitEventDispatcher)
    private val totals = TotalsService(collections, store, unlocks)
    private val levelling: CollectionLevelling = CollectionLevelling(collections, store, progress)
    private val counts = CountBindingService { levelling.countAccumulator(this, it, settings::canGain) }
    private val manualCollect = ManualCollectService(
        store = store,
        progress = progress,
        canGain = settings::canGain,
        preventOverCount = { settings.preventOverCount },
        enabled = { settings.manualCollect }
    )

    private val text = CollectionText(this, leaderboards)
    private val navigation = Navigation()
    private val collectionMenu = CollectionMenu(this, store, text, navigation)
    private val groupMenuContext = GroupMenuContext(this, store, unlocks, manualCollect, messages, text)
    private val collectionIcons = CollectionIcons(groupMenuContext, navigation)
    private val groupMenu = GroupMenu(groupMenuContext, groups, collectionIcons, navigation)
    private val collectionsMenu = CollectionsMenu(this, groups, store, navigation)

    private val commandServices = CommandServices(collections, groups, progress, unlocks, admin, leaderboards)

    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val leaderboardRegistrar = LeaderboardRegistrar(this, collections, store, leaderboards)
    private val missingGroups = MissingGroupWarnings(logger, collections, groups)

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        groupRegistry,
        collectionRegistry
    )

    override fun handleEnable() {
        EffectsSystemRegistrations(this, levelling, collections, store, unlocks).register()

        server.servicesManager.register(
            EcoCollectionsApi::class.java,
            EcoCollectionsServices(
                collections = collections,
                groups = groups,
                progress = CollectionProgressService(collections, store, progress, unlocks, admin, totals),
                leaderboards = leaderboards,
                menus = navigation
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        counts.bind(collections.getCollections())
        missingGroups.warn()
        leaderboardRegistrar.register()
        placeholderRegistrar.registerAll(
            listOf(CollectionPlaceholders(collections, store, unlocks, totals))
        )

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoCollectionsCommand(commandServices, navigation),
        collectionsCommand(commandServices, navigation)
    )

    override fun loadListeners(): List<Listener> = listOf(
        TriggerCollectionComplete,
        TriggerCollectionUnlock
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_collections") { collectionRegistry.all().size },
        EcoMetricsChart.SingleLine("total_collection_groups") { groupRegistry.all().size },
        EcoMetricsChart.SimplePie("prevent_while_afk") {
            if (configYml.getBool("collections.prevent-while-afk")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("prevent_while_creative") {
            if (configYml.getBool("collections.prevent-while-creative")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("warn_on_missing_dupe_filter") {
            if (configYml.getBool("collections.warn-on-missing-dupe-filter")) "enabled" else "disabled"
        },
        EcoMetricsChart.SingleLine("disabled_worlds") {
            configYml.getStrings("collections.disabled-worlds").size
        }
    )

    private fun levelUpTrigger(): Trigger = levelling.levelUpTrigger

    private fun unbindCounts() {
        counts.unbindAll()
    }

    private inner class Navigation : MenuNavigation {
        override fun openCollectionsMenu(player: Player) {
            collectionsMenu.open(player)
        }

        override fun openGroupMenu(player: Player, group: CollectionGroupApi) {
            openGroup(player, groups.getGroup(group.id) ?: groups.defaultGroup())
        }

        override fun openCollectionMenu(player: Player, collection: CollectionApi) {
            collectionMenu.open(player, collections.loaded(collection))
        }

        override fun openGroup(player: Player, group: CollectionGroup, bypassMode: Boolean, page: Int) {
            groupMenu.open(player, group, bypassMode, page)
        }

        override fun openParent(player: Player, collection: Collection) {
            groups.getGroupOf(collection)?.let { openGroup(player, it) } ?: openCollectionsMenu(player)
        }
    }
}
