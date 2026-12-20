---
title: "PlaceholderAPI"
sidebar_position: 3
---

EcoCollections registers these PlaceholderAPI placeholders for use in any plugin that resolves them, such as scoreboards, tab lists, and holograms. Swap `<id>` for a collection's ID (its file name) and `<n>` for a leaderboard position.

| Placeholder                                    | Description                                               | Options                      |
|------------------------------------------------|-----------------------------------------------------------|------------------------------|
| `%ecocollections_<id>%`                        | The player's current tier in the collection.              | add `_numeral` for Roman numerals |
| `%ecocollections_<id>_count%`                  | The player's current item count in the collection.        |                              |
| `%ecocollections_<id>_required%`               | The count required to reach the next tier.                |                              |
| `%ecocollections_<id>_percent%`                | The percentage progress toward the next tier.             |                              |
| `%ecocollections_<id>_max_tier%`               | The max tier of the collection.                           | add `_numeral` for Roman numerals |
| `%ecocollections_<id>_completed%`              | Whether the player has maxed the collection.              |                              |
| `%ecocollections_<id>_unlocked%`               | Whether the player has unlocked the collection.           |                              |
| `%ecocollections_<id>_name%`                   | The display name of the collection.                       |                              |
| `%ecocollections_<id>_leaderboard_rank%`       | The player's leaderboard rank for the collection.         |                              |
| `%ecocollections_total_tiers%`                 | The player's total tiers across all collections.          |                              |
| `%ecocollections_completed_count%`             | The number of collections the player has completed.       |                              |
| `%ecocollections_unlocked_count%`              | The number of collections the player has unlocked.        |                              |
| `%ecocollections_top_<N>_<name/tiers/amount>%` | The player at position N by total tiers, and their total tiers. | |
| `%ecocollections_top_<id>_<N>_<name/count/amount>%` | The player at position N for one collection, and their count. | |
| `%ecocollections_<id>_leaderboard_rank_display%` | The player's standing for the collection, as `#3` or a top percentage, set in eco's `leaderboards:` config. | |
| `%ecocollections_<id>_leaderboard_tracked%` | How many players are ranked for the collection. | |
| `%ecocollections_<id>_leaderboard_top_<N>_name%` / `_value%` | The name and count at position N for the collection. | |

The leaderboard placeholders only exist while `leaderboards.enabled` is on in [Plugin Config](plugin-config).

<hr/>

## Where to go next

- **Internal placeholders:** [How to Make a Collection](how-to-make-a-collection) lists the placeholders for use inside collection lore.
- **Commands:** [Commands and Permissions](commands-and-permissions) covers the in-game commands.