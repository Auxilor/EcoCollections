package wiki.ecohub.ecocollections.effectssystem

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecocollections.collections.service.CollectionService
import wiki.ecohub.ecocollections.collections.service.progress.ProgressStore
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionCollectionComplete(
    private val collections: CollectionService,
    private val store: ProgressStore
) : Condition<NoCompileData>("collection_complete") {
    override val description = "Passes when the player has completed all tiers of the specified collection."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "collection",
            message = "You must specify the collection!",
            description = "The collection to check for completion.",
            type = ArgType.STRING
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false
        return collections.getCollection(config.getString("collection").lowercase())
            ?.let { collection -> store.isCompleted(player, collection) } == true
    }
}
