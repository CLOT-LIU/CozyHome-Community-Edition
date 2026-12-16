# Cozy Home: Community Edition

Furniture for Minecraft that actually works: sofas, chairs, drawers, sinks, bathtubs, chandeliers, fountains, clocks, telescopes and more — almost every piece is functional, not merely decorative.

## Background

This is the **NeoForge 1.21.1 port** of **Cozy Home**, matching the content of the `1.20.1` branch (Forge 1.20.1). The upstream project is the Fabric 1.21.1 branch, released under **CC0-1.0** — a public-domain dedication with no conditions attached. Anyone may use, modify and redistribute it, including releasing modified versions under a different license. This project is based on that release.

The upstream content is Fabric 1.21.1-specific, so this project performs a full cross-loader port and cleanup:

* **Content preserved in full**: blocks, items, models, textures, recipes, language files and sounds are matched item by item, with nothing removed
* **Code reorganised**: Fabric-only interfaces such as ScreenHandler, Inventory and BlockRenderLayerMap were replaced with a conventional, maintainable NeoForge 1.21.1 project structure
* **Adapted to 1.21 data components**: dyeing now uses the `minecraft:dyed_color` component and the `#minecraft:dyeable` item tag instead of item NBT and `DyeableLeatherItem`
* **Port defects fixed**: resolved issues in the ported code such as chimneys rendering as missing textures, large stumps dropping nothing, and sinks/bathtubs failing to draw water

The port was produced with substantial AI assistance. Main paths have been verified in single-player, and both the build and data generation pass, but coverage is limited — some edge cases may remain unhandled, and parts of the implementation favor "working" over "optimal". Bug reports are welcome.

## Mod info

| Item | Value |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.249 (verified; any 21.1.x) |
| Java | 21 |
| Mod version | 1.0.0 |
| Base version | Cozy Home (Fabric 1.21.1) |
| Artifact | `CozyHomeCE-1.21.1-1.0.0.jar` |
| mod id | `cozyhome` |
| License | GPL-3.0-only (code) / CC0-1.0 (upstream assets) |

## Version roadmap

| Loader | Minecraft | Branch | Status |
|---|---|---|---|
| Forge | 1.20.1 | `1.20.1` | Available |
| NeoForge | 1.21.1 | `1.21.1` | Available (current branch) |

Branches are named after the Minecraft version. Both editions share the same content design (blocks, models, textures,
recipes and translations), while the code is implemented independently against each loader's and Minecraft version's
API. Each edition ships its own jar.

Assets are synced from `1.20.1` to `1.21.1` with `tools/sync-assets.ps1`, so textures and models are maintained only once.

## Content scale

| Type | Count |
|---|---|
| Blocks | 275 |
| Items | 283 |
| Block entity types | 13 |
| Recipes | 313 |
| Loot tables | 274 |

## Overview

**Seating and storage**

* Chairs, sofas, couches and cushions — sittable, dyeable with dyes or a brush
* Drawers, nightstands and storage counters with custom container screens

**Kitchen, bath and fluids**

* Sinks, sink counters, bathtubs, dye vats and fountains — draw water from an adjacent source, fill from buckets, drain with empty buckets
* Fluid level rises with each stage and is tinted by its contents (water / lava)

**Lighting and decoration**

* Wooden lamps of every type, spruce chandelier and mangrove lantern (toggleable, ceiling-mounted)
* Wall clocks, grandfather clocks, telescopes, chimneys, mirrors and large stumps

**Systems**

* Villager trading, fuel and flammability values, creative tabs
* Proper tool classification for mining (axe / pickaxe / stone tier requirement)

## Installation

1. Install Minecraft 1.21.1 and NeoForge 21.1.x
2. Drop `CozyHomeCE-1.21.1-1.0.0.jar` into `.minecraft/mods/`
3. Launch the game (works on both client and dedicated server)

No required dependencies.

## Building from source

Requires JDK 21. The first build needs network access to download dependencies:

```bash
./gradlew build
```

The artifact is written to `build/libs/CozyHomeCE-1.21.1-1.0.0.jar`. IDE setup, data generation and common errors are covered in [BUILD.md](BUILD.md).

To regenerate recipes and loot tables:

```bash
./gradlew runData
```

## Notes

* The dye vat is currently a five-stage fluid container (holds water / lava, can draw water, fluid level rises with each stage). The upstream assets contain no dye logic, so a dyeing mechanic would need to be designed separately.
* The chandelier is available in spruce only, matching the single set of assets shipped upstream.
* Sink and bathtub fluid detection does not rely on the `minecraft:water` fluid tag, so it keeps working in modpacks where another mod has broken that tag.

## License

* **This project's code**: [GPLv3](LICENSE) — free to use, modify and distribute; derivative works must be released under the same license.
* **Upstream assets** (textures, models, sounds, language files, gameplay design): CC0-1.0 — public domain, free for anyone to use.
* **Base version**: Cozy Home (Fabric 1.21.1), published under CC0-1.0.

Minecraft and its vanilla assets are copyright Mojang Studios and are not covered by this project's license.

## Credits

* Original mod: Cozy Home by LuckyOwl and DipChip
* Upstream repository: <https://github.com/PrelawAverage/cozyhome-fabric>
* Project template: Minecraft Forge MDK, [BeiShanair / TutorialMod-1.20.1-Forge](https://github.com/BeiShanair/TutorialMod-1.20.1-Forge)
* Models made with Blockbench

Full list in [CREDITS.md](CREDITS.md).

---

**中文版**: [README.md](README.md)
