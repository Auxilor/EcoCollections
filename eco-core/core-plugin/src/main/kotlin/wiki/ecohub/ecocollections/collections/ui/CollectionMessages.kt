package wiki.ecohub.ecocollections.collections.ui

import wiki.ecohub.ecocollections.collections.service.Collection
import wiki.ecohub.ecocollections.collections.service.progress.ProgressFeedback
import wiki.ecohub.ecocollections.core.text.replaceEach
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.progression.placeholder.ProgressionPlaceholders
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco

/** The chat, title and sound messages under `messages` in config.yml, with their text in the lang file. */
class CollectionMessages(private val plugin: EcoPlugin) : ProgressFeedback {
    override fun countGained(player: Player, collection: Collection, amount: Double) {
        send(player, "count-up") { fill(it, player, collection, Gain(amount = amount)) }
    }

    override fun tierReached(player: Player, collection: Collection, previousTier: Int, tier: Int) {
        send(player, "tier-up") { fill(it, player, collection, Gain(previousTier = previousTier, tier = tier)) }
    }

    override fun completed(player: Player, collection: Collection) {
        send(player, "complete") { fill(it, player, collection) }

        if (plugin.configYml.getBool("messages.complete.enabled") &&
            plugin.configYml.getBool("messages.complete.broadcast")
        ) {
            Bukkit.broadcastMessage(fill(plugin.langYml.getString("messages.complete.broadcast"), player, collection))
        }
    }

    override fun unlocked(player: Player, collection: Collection) {
        send(player, "unlock") { fill(it, player, collection) }
    }

    /** Tells [player] they cannot manually collect right now. */
    fun manualCollectDenied(player: Player) {
        send(player, "manual-collect-denied") { StringUtils.format(it) }
    }

    private fun send(player: Player, message: String, format: (String) -> String) {
        val config = plugin.configYml

        if (!config.getBool("messages.$message.enabled")) {
            return
        }

        if (config.getBool("messages.$message.chat")) {
            player.sendMessage(format(plugin.langYml.getString("messages.$message.chat")))
        }

        if (config.getBool("messages.$message.title")) {
            player.sendTitle(
                format(plugin.langYml.getString("messages.$message.title")),
                format(plugin.langYml.getString("messages.$message.subtitle")),
                TITLE_FADE_IN,
                TITLE_STAY,
                TITLE_FADE_OUT
            )
        }

        PlayableSound.create(config.getSubsection("messages.$message.sound"))?.playTo(player)
    }

    private fun fill(message: String, player: Player, collection: Collection, gain: Gain = Gain()): String {
        var result = message.replaceEach(
            "%player%" to player.name,
            "%collection_name%" to collection.name,
            "%collection_id%" to collection.id,
            "%max_tier%" to collection.maxTier.toString(),
            "%max_tier_numeral%" to collection.maxTier.toNumeral()
        )

        if (gain.previousTier != null) {
            result = result.replaceEach(
                "%previous_tier%" to gain.previousTier.toString(),
                "%previous_tier_numeral%" to gain.previousTier.toNumeral()
            )
        }

        if (gain.tier != null) {
            result = ProgressionPlaceholders.inject(text = result, type = "tier", value = gain.tier)
        }

        if (gain.amount != null) {
            result = result.replace(oldValue = "%amount%", newValue = gain.amount.toLong().toString())
        }

        return result.formatEco(player, formatPlaceholders = true)
    }

    /** What the player just gained; a value left out is not filled in. */
    private data class Gain(val previousTier: Int? = null, val tier: Int? = null, val amount: Double? = null)

    private companion object {
        const val TITLE_FADE_IN = 10
        const val TITLE_STAY = 40
        const val TITLE_FADE_OUT = 10
    }
}
