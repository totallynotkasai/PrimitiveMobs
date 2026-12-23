# Primitive Mobs (NeoForge 1.21.1)

Unofficial standalone **NeoForge 1.21.1 (Java 21)** fork and port of [**Daveyx0/PrimitiveMobs**](https://github.com/Daveyx0/PrimitiveMobs) (originally Minecraft Forge 1.12.2).

> **Attribution & License:** The original **Primitive Mobs** mod and **MultiMob** library were created by **Daveyx0** and released under [**Creative Commons Attribution-NonCommercial 3.0 Unported (CC BY-NC 3.0)**](https://creativecommons.org/licenses/by-nc/3.0/). See [`LICENSE`](LICENSE) and [`CREDITS.md`](CREDITS.md) for full attribution details. This fork is unofficial, strictly non-commercial, and not endorsed by Daveyx0.

## What Changed in This Port
- **Standalone:** Absorbs and replaces required `MultiMob` utilities directly using NeoForge 1.21.1 & vanilla APIs (no external library dependency).
- **Zero External Animation Dependencies:** All legacy 1.12.2 models are translated directly to vanilla 1.21.1 `EntityModel` / `LayerDefinition`.
- **Adapted for Modern Minecraft 1.21.1:**
  - Deep cave spawn tuning (`Y=-64..48`) for Trollager, Lost Miner, Goblin, Bewitched Tome, and Void Eye.
  - Data-driven `BiomeModifier` spawning using vanilla/common Biome Tags (`#minecraft:is_forest`, `#minecraft:is_mountain`, `#c:is_peak`, custom `#primitivemobs:*` tags).
  - Typed **Data Components** replace legacy item NBT (`Camouflage Armor`, `Wonder Sap`, eggs).
  - Native **`MerchantMenu`** trading UI for Traveling Merchant and Sheepman.
  - Built-in NeoForge **`ConfigurationScreen`** (Mods → Primitive Mobs → Config) replacing the old dual-mod config.
  - Full `sounds.json` accessibility subtitles, Shift-for-details tooltips, dedicated Creative tab, advancement tree, and automated GameTests.

## Branches
- `neoforge-1.21.1` — Active development branch (NeoForge 1.21.1 / ModDevGradle 2.0.x / Java 21).
- `legacy-1.12.2` — Preserved read-only upstream `Daveyx0/PrimitiveMobs` 1.12.2 reference history.

## Building & Testing
```bash
./gradlew runData        # Regenerate data/asset JSONs
./gradlew build          # Compile and package JAR
./gradlew runGameTestServer  # Execute automated GameTests
./gradlew runClient      # Launch Minecraft 1.21.1 client
```
Requires Java 21 (auto-provisioned via Gradle Foojay toolchain resolver).
