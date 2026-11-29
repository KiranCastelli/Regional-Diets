# Regional Diets

A planned Minecraft 1.21.1 addon for Spice of Life: Valheim Reforged. The project uses shared ecology tags to connect biomes to animal spawns, wild crops, and regional meals. Target platform is NeoForge 21.1.265 with Java 21.

## First release

- A mod that tracks fixed regions, identifies local ingredients and dishes, and applies regional food bonuses through Valheim Reforged.
- A pack compatibility datapack that defines ecology tags, redistributes managed animals, redirects wild crop placement, and unifies duplicate crop families. Species and crop rules can include or exclude exact biome IDs. Distinct sources such as crab trapping and fishing keep their own items and rules.
- Commands to inspect the current region and explain why a meal qualifies.

The overhaul preserves terrain and biome placement. Updated animal rules govern future natural spawn attempts. Updated wild crop placement applies to newly generated chunks. LunchTime Cookbook integration is planned for later.

## Planning files

- [Codex build spec and ecology catalog](https://docs.google.com/spreadsheets/d/1qBerHKG5GI_Nb5vSMtJr6OaKuFoUOmZf3WTripjyvcc/edit). Start with the Handoff tab, then read the biome, spawn, crop, ingredient, and dish tabs. The workbook flags proposed defaults and remaining source checks.
- [Modpack analysis](docs/REGIONAL_DIET_CODEX_REFERENCE.md) records the installed mods, datapacks, spawn rules, and recipe inventory used to design the overhaul.

The project is in planning. There is no installable release yet.
