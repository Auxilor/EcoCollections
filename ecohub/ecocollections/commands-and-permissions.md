---
title: "Commands and Permissions"
sidebar_position: 4
---

Every EcoCollections command and the permission node it needs. Players open the GUI with `/collections`; the rest are admin commands under `/ecocollections`.

| Command                                                           | Description                             | Permission                           |
|-------------------------------------------------------------------|-----------------------------------------|--------------------------------------|
| `/collections` (aliases `/coll`, `/collection`)                   | Open the Collections GUI                | `ecocollections.command.collections` |
| `/collections <group>`                                            | Open a group's menu directly            | `ecocollections.command.collections` |
| `/collections top [collection] [page]`                            | Show the leaderboard by total tiers, or for one collection | `ecocollections.command.top` |
| `/ecocollections`                                                 | The base command                        | `ecocollections.command.ecocollections` |
| `/ecocollections reload`                                          | Reloads the plugin                      | `ecocollections.command.reload`      |
| `/ecocollections give <player> <collection> <amount>`             | Give a player collection count          | `ecocollections.command.give`        |
| `/ecocollections set <count\|tier> <player> <collection> <value>` | Set a player's collection count or tier | `ecocollections.command.set`         |
| `/ecocollections reset <player> <collection\|all>`                | Reset a player's collection progress    | `ecocollections.command.reset`       |
| `/ecocollections unlock <player> <collection>`                    | Force-unlock a collection for a player  | `ecocollections.command.unlock`      |
| `/ecocollections leaderboard refresh [collection]`                | Refresh the collection leaderboard(s)   | `ecocollections.command.leaderboard` |
| `/ecocollections open <player> <group>`                           | Open a group's menu for a player        | `ecocollections.command.open`        |

`/collections`, `/collections top` and `/ecocollections` are for everyone by default; the rest are for operators. `ecocollections.command.*` grants every command, and `ecocollections.*` every permission.

Both ways of opening a group still check the group's own `permission` against the player who would see the menu.

<hr/>

## Where to go next

- **Make a collection:** [How to Make a Collection](how-to-make-a-collection) is the place to start.
- **Placeholders:** [PlaceholderAPI](placeholderapi) lists every exposed placeholder.