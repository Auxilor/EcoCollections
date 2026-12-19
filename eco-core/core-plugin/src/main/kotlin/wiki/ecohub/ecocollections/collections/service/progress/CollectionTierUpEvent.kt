package wiki.ecohub.ecocollections.collections.service.progress

import wiki.ecohub.ecocollections.api.event.PlayerCollectionTierUpEvent
import wiki.ecohub.ecocollections.collections.service.Collection
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.LevelUpEvent

/** [PlayerCollectionTierUpEvent] as the progression module's level-up event, for the collection levelled kind. */
class CollectionTierUpEvent(
    player: Player,
    override val levelled: Collection,
    previousTier: Int,
    tier: Int
) : PlayerCollectionTierUpEvent(player, levelled, previousTier, tier), LevelUpEvent<Collection> {
    override val newLevel: Int
        get() = tier
}
