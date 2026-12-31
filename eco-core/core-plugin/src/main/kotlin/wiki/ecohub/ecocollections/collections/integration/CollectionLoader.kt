package wiki.ecohub.ecocollections.collections.integration

import wiki.ecohub.ecocollections.collections.model.RewardMessages
import wiki.ecohub.ecocollections.collections.model.TierRequirements
import wiki.ecohub.ecocollections.collections.model.Visibility
import wiki.ecohub.ecocollections.collections.service.Collection
import wiki.ecohub.ecocollections.collections.service.CollectionDisplay
import wiki.ecohub.ecocollections.collections.service.CollectionRewards
import wiki.ecohub.ecocollections.collections.service.CollectionRules
import wiki.ecohub.ecocollections.collections.service.Gate
import wiki.ecohub.ecocollections.collections.service.progress.ProgressStore
import wiki.ecohub.ecocollections.core.error.LoadContext
import wiki.ecohub.ecocollections.core.persistence.CollectionDataKeys
import wiki.ecohub.ecocollections.core.persistence.CollectionKeys
import wiki.ecohub.ecocollections.core.registry.ConfigLoader
import wiki.ecohub.ecocollections.display.MenuPosition
import wiki.ecohub.ecocollections.display.MenuText
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.progression.level.LevelInjectable
import wiki.ecohub.rules.chain.Chain
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.placeholder.type.PlayerStaticPlaceholder

class CollectionLoader(
    private val plugin: EcoPlugin,
    private val keys: CollectionDataKeys,
    private val settings: ProgressSettings,
    private val store: ProgressStore
) : ConfigLoader<Collection> {
    override fun load(id: String, config: Config, context: LoadContext): Collection? {
        val collectionKeys = keys.forCollection(id)
        injectTierPlaceholders(config, collectionKeys)

        val requirements = requirements(id, config, context) ?: return null
        warnMissingDupeFilters(id, config)

        return Collection(
            id = id,
            name = config.getFormattedString("name"),
            display = display(config),
            rules = rules(config, requirements, context.violationContext),
            rewards = rewards(config, context.violationContext),
            keys = collectionKeys
        )
    }

    private fun injectTierPlaceholders(config: Config, collectionKeys: CollectionKeys) {
        config.injectPlaceholders(
            PlayerStaticPlaceholder("tier") { player -> store.tier(player, collectionKeys).toString() },
            PlayerStaticPlaceholder("tier_numeral") { player -> store.tier(player, collectionKeys).toNumeral() }
        )
    }

    private fun requirements(id: String, config: Config, context: LoadContext): TierRequirements? {
        val formula = config.getStringOrNull("tier-formula")
        val maxTier = config.getIntOrNull("max-tier")
        val configured = when {
            formula == null -> config.getDoubles("tier-requirements")
            maxTier == null -> null
            else -> (1..maxTier).map { tier ->
                evaluateExpression(formula, placeholderContext(injectable = LevelInjectable(tier, "tier")))
            }
        }

        if (configured == null) {
            context.violationContext.log(
                ConfigViolation(param = "max-tier", message = "Collection $id has tier-formula but no max-tier")
            )
        }

        return configured?.let { reachable(id, it) }
    }

    private fun reachable(id: String, configured: List<Double>): TierRequirements {
        val requirements = TierRequirements.reachable(configured)
        val index = requirements.maxTier

        if (index < configured.size) {
            plugin.logger.warning(
                "Collection $id: the requirement for tier ${index + 1} is ${configured[index]}, which is " +
                    "not greater than ${if (index == 0) "0" else "the previous tier"} - tiers ${index + 1} " +
                    "to ${configured.size} are unreachable and have been ignored"
            )
        }

        return requirements
    }

    private fun display(config: Config) = CollectionDisplay(
        groupId = config.getString("group"),
        icon = Items.lookup(config.getString("gui.icon")),
        position = MenuPosition(
            row = config.getInt("gui.position.row"),
            column = config.getInt("gui.position.column"),
            page = config.getInt("gui.position.page").coerceAtLeast(1)
        ),
        text = MenuText(
            name = config.getString("name"),
            lore = config.getStrings("gui.lore"),
            description = config.getStrings("description")
        ),
        visibility = Visibility(
            hideWhenLocked = config.getBool("hide-when-locked"),
            hideBeforeTier1 = config.getBool("hide-before-tier-1")
        )
    )

    private fun rules(config: Config, requirements: TierRequirements, context: ViolationContext): CollectionRules {
        val unlockConditions = config.getSubsections("unlock-conditions")
        val conditions = config.getSubsections("conditions")

        return CollectionRules(
            requirements = requirements,
            countMethods = if (settings.manualCollect) {
                emptyList()
            } else {
                config.getSubsections("count-methods").mapNotNull {
                    Counters.compile(it, context.with("count-methods"))
                }
            },
            unlock = Gate(
                Conditions.compile(unlockConditions, context.with("unlock-conditions")),
                isConfigured = unlockConditions.isNotEmpty(),
                descriptions = unlockConditions.map { it.getStringOrNull("description") ?: it.getString("id") }
            ),
            progress = Gate(Conditions.compile(conditions, context.with("conditions")), conditions.isNotEmpty()),
            manualCollectItems = config.getStrings("manual-collect.items").map { Items.lookup(it) }
        )
    }

    private fun rewards(config: Config, context: ViolationContext): CollectionRewards {
        var everyTier: Chain? = null
        val byTier = mutableMapOf<Int, Chain?>()

        for (section in config.getSubsections("tier-up-effects")) {
            val tier = section.getString("tier")

            if (tier.equals("all", ignoreCase = true)) {
                everyTier = chain(section.getSubsections("effects"), context.with("tier-up-effects (all)"))
            } else {
                tier.toIntOrNull()?.let {
                    byTier[it] = chain(section.getSubsections("effects"), context.with("tier-up-effects (tier $it)"))
                }
            }
        }

        val messages = config.getSubsection("reward-messages")

        return CollectionRewards(
            everyTier = everyTier,
            byTier = byTier.toMap(),
            completion = chain(config.getSubsections("completion-effects"), context.with("completion-effects")),
            messages = RewardMessages(messages.getKeys(false).associateWith { messages.getStrings(it) })
        )
    }

    private fun chain(effects: List<Config>, context: ViolationContext): Chain? =
        Effects.compileChain(effects, NormalExecutorFactory.create(), context)

    private fun warnMissingDupeFilters(id: String, config: Config) {
        if (!settings.warnOnMissingDupeFilter || settings.manualCollect) {
            return
        }

        for (section in config.getSubsections("count-methods")) {
            val trigger = section.getString("trigger").lowercase()

            if (trigger in BLOCK_TRIGGERS && !section.has("filters.player_placed")) {
                plugin.logger.warning(
                    "Collection '$id' uses trigger '$trigger' without a 'player_placed' filter. " +
                        "This may allow duplication exploits. " +
                        "Add 'player_placed: false' to the filters section."
                )
            }
        }
    }

    private companion object {
        val BLOCK_TRIGGERS = setOf("mine_block", "mine_block_cascade", "break_block")
    }
}
