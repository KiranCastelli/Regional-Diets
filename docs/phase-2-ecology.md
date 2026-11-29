# Phase 2 ecology

The built-in data contains 59 group definitions and maps 53 vanilla biome IDs. The separate compatibility datapack adds 185 biome IDs from the profile, including mod-added IDs in the `minecraft` namespace. Both use the group IDs and membership defaults from the workbook’s **Ecology Groups** and **Biomes** tabs. The taxonomy and memberships are design choices. The exact IDs were checked independently against Minecraft 1.21.1 biome keys or installed biome definitions recorded in the source inventory. Installed definitions establish identity, while the loaded server registry determines availability.

The six vanilla rows marked outside scope or placeholder in the workbook and the five vanilla End biome IDs are explicitly excluded. The two workbook modpack placeholders are excluded by the compatibility datapack. Unresolved source records stay in the inventory. [Source inventory](source-inventory/manifest.json) · [Profile reference](REGIONAL_DIET_CODEX_REFERENCE.md) · [Workbook](https://docs.google.com/spreadsheets/d/1qBerHKG5GI_Nb5vSMtJr6OaKuFoUOmZf3WTripjyvcc/edit)

## JSON format

- Group definitions live in `data/<namespace>/regional_diets/ecology_groups/<path>.json`. The file namespace and path form the group ID. Required fields are `schema_version` (currently `1`) and a nonblank `description`. Supply at least one entry across `include_tags` and `include_biomes`. `priority` is a signed integer and defaults to `0`. `exclude_biomes` is optional.
- Biome tags use `data/<namespace>/tags/worldgen/biome/<path>.json`. Group `include_tags` contains namespaced tag IDs without a leading `#`. Bundled and compatibility tags use `replace: false` so the server can merge them.
- Exact biome lists use namespaced IDs such as `"minecraft:plains"`. An object such as `{"id": "still_life:arctic_beach", "required": false}` is optional. The compatibility biome references use that form so a missing modded biome can be reported and skipped.
- Scope exclusions live in `data/<namespace>/regional_diets/ecology_exclusions/<path>.json`. Each file has `schema_version`, a nonblank `reason`, and an `exclude_biomes` list in the same format.

The highest-priority enabled datapack supplies each group or scope file with the same ID. Biome tags follow NeoForge’s tag merge rules. Each resolved group combines its tag members and exact inclusions, then removes its group and scope exclusions. The resolved memberships apply these exclusions. The raw biome tags retain their normal Minecraft tag semantics.

When a biome belongs to several groups, all memberships are preserved. The preferred group has the highest numeric priority. Ties are sorted by the full group ID. The workbook provides no priorities, so the bundled groups all use the default.

Invalid ecology JSON or a missing required reference rejects the reload. A failed reload leaves the active snapshot available. Optional unknown biome IDs, duplicate entries, and inclusion/exclusion conflicts appear in the log and in diagnostics after a successful reload. An exclusion wins when it conflicts with an inclusion.

## Smoke test

Build, install the mod JAR, and enable the matching `regional-diets-compatibility-datapack-0.2.0.zip` in a test world using the documented profile. Run `/reload`, then check:

- `/regionaldiet ecology` lists the groups and reports the current biome’s memberships and preferred group.
- `/regionaldiet ecology regional_ecology:shore/arctic` shows the group priority, definition source, effective biome IDs, and group exclusions. The short form `shore/arctic` works too.
- `/regionaldiet diagnose` shows the mapped biome count, overlaps, active scope exclusions, and warnings. It requires permission level 2.

The log contains `Regional Diets ecology loaded (<count> groups, <count> warnings)` when `logDataReloads` is enabled. The number of registered biomes in the test world determines the effective counts.
