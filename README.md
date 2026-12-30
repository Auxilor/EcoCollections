<div align="center">

# EcoCollections

**Collections that reward players for mining, farming, fishing and fighting.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoCollections?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecocollections)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoCollections/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoCollections/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/31059?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoCollections/31059)
[![Players](https://img.shields.io/bstats/players/31059?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoCollections/31059)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecocollections) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Effects on every tier.** Tier-ups and completions can give items, run commands or run any eco effect.
- **Flexible tiers.** List each requirement, or use a formula up to a maximum tier.
- **Automatic or manual.** Count progress as players play, or have them hand items in through the GUI.
- **Leaderboards.** Rank players by total tiers, with top percentages.
- **Custom GUIs.** Every menu, icon and slot is configurable, with items from ItemsAdder, Oraxen and Nexo.

## Buy

| | |
| --- | --- |
| **EcoCollections** | [EcoHub](https://ecohub.wiki/resources/ecocollections), [SpigotMC](https://www.spigotmc.org/resources/134812/), [BuiltByBit](https://builtbybit.com/resources/105196/), [VoxelShop](https://polymart.org/resource/9701) or [McModels](https://mcmodels.net/products/16915/ecocollections/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoCollections and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecocollections) covers everything. Good places to start:

- [How to Make a Collection](ecohub/ecocollections/how-to-make-a-collection.md)
- [How to Make a Group](ecohub/ecocollections/how-to-make-a-group.md)
- [PlaceholderAPI](ecohub/ecocollections/placeholderapi.md)
- [Commands and Permissions](ecohub/ecocollections/commands-and-permissions.md)
- [Plugin Config](ecohub/ecocollections/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoCollections
cd EcoCollections
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoCollections:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoCollections is licensed under the [GNU GPLv3](LICENSE).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
