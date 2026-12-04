# Regional Diets

A Minecraft 1.21.1 mod with optional Spice of Life: Valheim Reforged integration. The project uses shared ecology tags to connect biomes to animal spawns, wild crops, and regional meals. Target platform is NeoForge 21.1.265 with Java 21.

## Regional Diets 1.0

See [installation and compatibility](docs/release-1.0.md) for the standalone setup, Still Life datapacks, optional mods, and release checks.

## Current release

- A mod that tracks fixed regions, identifies local ingredients and dishes, and presents them in a craftable [Regional Field Guide](docs/regional-field-guide.md).
- A pack compatibility datapack that defines ecology tags, redistributes managed animals, redirects wild crop placement, and unifies duplicate crop families. Species and crop rules can include or exclude exact biome IDs. Distinct sources such as crab trapping and fishing keep their own items and rules.
- Commands to inspect the current region and explain why a meal qualifies.

The overhaul preserves terrain and biome placement. Updated animal rules govern future natural spawn attempts. Updated wild crop placement applies to newly generated chunks. Regional meal bonuses support Spice of Life: Valheim Reforged 1.1.7. LunchTime Cookbook integration is planned for later.

## Planning files

- [Codex build spec and ecology catalog](https://docs.google.com/spreadsheets/d/1qBerHKG5GI_Nb5vSMtJr6OaKuFoUOmZf3WTripjyvcc/edit). Start with the Handoff tab, then read the biome, spawn, crop, ingredient, and dish tabs. The workbook flags proposed defaults and remaining source checks.
- [Modpack analysis](docs/REGIONAL_DIET_CODEX_REFERENCE.md) records the installed mods, datapacks, spawn rules, and recipe inventory used to design the overhaul.

## Build and test

Run `./gradlew build` (or `gradlew.bat build` on Windows) with Java 21. The build writes the mod JAR to `build/libs/` and the versioned compatibility datapack ZIP to `build/distributions/`. The ZIP has its own `pack.mcmeta` and is built from `compatibility-datapack/`. Install it as a world datapack separately from the mod JAR.

On a NeoForge 21.1.265 server, `/regionaldiet` confirms that the mod is loaded. The server validates the built-in data on startup and when datapacks reload. Set `logDataReloads` in `config/regional_diets-common.toml` to control successful data-load messages.

Phase 2 adds ecology definitions and vanilla biome tags to the mod JAR. The separate compatibility datapack adds the verified biome IDs from the documented profile. See [Ecology data and commands](docs/phase-2-ecology.md) for the schema, priority rules, and test commands.

Phase 3 adds fixed Overworld cells. Use `/regionaldiet region`, `/regionaldiet region_info`, or `/regionaldiet coverage` to inspect the current cell. The defaults are 1,024 blocks per side and origin `(0, 0)`. With the world stopped, edit `cellSize`, `originX`, and `originZ` under `[regions]` in the world's `serverconfig/regional_diets-server.toml`. Changing these settings moves the cell boundaries and reassigns the saved observations by their original world coordinates.

Once per second the mod checks already loaded chunks in a 3 × 3 chunk area around each Overworld player. It saves four surface biome observations per sampled chunk in `data/regional_diets_coverage.dat` inside the world. A cell is sufficiently observed once at least 25% of its possible sample positions have been recorded. Other dimensions report that regional cells are unavailable.

Phases 4–6 add [regional ecology composition, natural animal distribution, and canonical wild crops](docs/phases-4-to-6.md).

[Spawn balance in 0.6.1](docs/spawn-balance.md) details the expanded animal rules, current crop habitats, and how the profile ZIP works alongside the Still Life Animal Garden overlay.

[Ecology diet planning](docs/ecology-diet-planning.md) maps current ingredients, four candidate foods per ecology, and priorities for a future spawn balance pass.

[Animal balance in 0.6.5](docs/animal-balance-0.6.5.md) records the spawn review and food-source decisions for every ecology group.

[Regional pantry and menu in 0.7.0](docs/phase-7-regional-pantry.md) documents the food resolver and its commands.
