# Regional composition, natural spawning, and wild crops

Install Regional Diets 0.6.0 and the matching compatibility ZIP. Enable the ZIP at higher priority than the profile's other compatibility packs, including the Animal Garden tag overlay. Restart the world after enabling the pack or changing its biome modifiers. An enabled pack set is shown by `/datapack list enabled`.

## Regional composition

The Overworld commands report the fixed cell, observed biome counts, coverage, and ecology weights. A group's weight is the share of recorded samples whose biome belongs to that group. Samples contribute to each applicable group, so weights may sum above 100%. Observed samples with no ecology mapping still count in the denominator. A group is dominant at 50% or higher, supporting at 20% or higher, and minor below 20%. The cell remains partial below 25% coverage.

Set `samplingSpacing` to 4, 8, or 16 under `[regions]` in `serverconfig/regional_diets-server.toml`. The default is 8. Each spacing keeps its own observations, so changing density does not mix samples collected on different grids. Phase 3 saves load as 8-block observations. Composition is cached by cell and recalculated when that cell gains observations or the loaded ecology data changes. The mod samples completed, already loaded chunks around players.

## Natural animal distribution

The profile ZIP applies seven vanilla rules within the mapped ecology scope. Existing allowed spawn entries keep their category, weight and group size. Duplicate biome-list entries collapse to one, preferring a positive-weight entry when available. New allowed biomes use the verified fallback tuples in the modifier data.

The 21 Animal Garden entries replace their verified selector tags and keep their injector and placement and configuration code. The five Youkai modifiers and Crabber's Delight crab modifier keep their original resource IDs and change their biome selector. Respawning Animals still handles its candidate-list filtering. Existing entities, special spawn routes, crab trapping, and fishing use their existing systems.

## Wild crops and conversions

The profile ZIP redirects the verified wild rice, tomato, cucumber, and eggplant modifiers to ecology tags. The placed features, rarity, substrate checks, and original denied-biome filters remain in place. Only the verified Youkai wild cucumber feature is retired, using a conditional removal when the canonical crop and conversion dependencies are present. Kaleidoscope rice, tomato, and eggplant wild placement routes were unverified and are left unchanged.

Ten one-way crafting recipes convert verified legacy produce, seeds, and relevant harvest drops. Cultivated legacy crops remain available. Wild Cultural Delights eggplant still yields white eggplant or planting seeds, while mature cultivated eggplant yields the regular canonical item. White eggplant retains its own item ID.

Use `/regionaldiet diagnose` to see animal selector problems, overlapping spawn entries, and missing crop conversions. These diagnostics report the loaded profile and list unresolved routes alongside active rules. [Source inventory](source-inventory/manifest.json) · [Modpack reference](REGIONAL_DIET_CODEX_REFERENCE.md) · [Workbook](https://docs.google.com/spreadsheets/d/1qBerHKG5GI_Nb5vSMtJr6OaKuFoUOmZf3WTripjyvcc/edit)
