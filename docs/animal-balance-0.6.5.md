# Animal balance across ecologies in 0.6.5

The pass reviews all 59 ecology groups in the Still Life profile. There are revised spawn entries for 12 species across 72 distinct biome IDs. Of those biomes, 31 also receive a modest minimum chance for an initial creature pack when a chunk generates. This changes neither the global creature cap nor the rate of ambient spawn attempts. Higher native chunk-generation probabilities remain in force.

A food-bearing ground animal can be common in a deliberately low-diversity region. Rabbit in cold steppe is the clearest example. Productive forests should have both visible wildlife and at least one reachable food route. Exposed peaks, glaciers, salt lakes, and barren deserts can remain harsh, drawing on a neighboring river, meadow, coast, or steppe. The [four-food guide](ecology-diet-planning.md) describes the candidate meals and ingredients beyond spawnable animals.

## What the counts mean

The table resolves the built-in and compatibility habitat tags against the verified biome inventory and prior native spawn entries. **Edible entries** counts member biomes with at least one positive managed spawn for a verified food animal. It includes game, livestock, edible fish, and crab. A value of zero can still coexist with plant food, trapping, rod fishing, or an adjacent food source. Wildlife, rare catches, variant-specific drops, and bait fish do not count as staple food. Ecologies can share member biomes, so their counts overlap.

The new per-biome weights take precedence over primary and secondary weights while retaining existing group sizes and positive native entries where applicable. A native zero-weight entry stays disabled. The initial pack chances are floors of 0.16 for the Still Life cold-steppe members, 0.13 for selected wooded and rainforest biomes, and 0.12 for selected meadow and scrub edges. Chance and weight changes do not bypass native block, light, water, or population checks. Keep the Still Life Animal Garden compatibility pack alongside the Regional Diets compatibility ZIP.

| Ecology | Biomes | Adjusted | Edible entries, before → after | Balance decision |
| --- | ---: | ---: | ---: | --- |
| `cave/underground` | 13 | 0 | 0 → 0 | Keep ambient bats, cave fish, and eligible axolotls. Caves depend on surface supplies and specialist plants. |
| `desert/cold` | 5 | 0 | 0 → 0 | Keep cold and Arctic desert interiors harsh. Rabbit and fish come from cold steppe and accessible water. |
| `desert/hot` | 10 | 0 | 7 → 7 | Keep desert rabbits and xeric specialists. Rabbit there anchors the diet and savanna corn adds a useful edge food. |
| `forest/birch_aspen` | 9 | 2 | 9 → 9 | Keep deer as a food-bearing forest animal and retain wolf and porcupine. Some wet or conifer members benefit from the new weights. |
| `forest/cherry` | 4 | 0 | 4 → 4 | Keep deer and eligible boar. The Youkai flora and deer routes give this group its own food mix. |
| `forest/cold_conifer` | 8 | 6 | 8 → 8 | Raise low fox and wolf entries while keeping rabbit, potato, and berries as cold-conifer foods. |
| `forest/conifer` | 14 | 10 | 3 → 10 | Make foxes and wolves more apparent and restore occasional pigs where there is native evidence. Other conifer habitat remains specialist-led. |
| `forest/dark` | 2 | 1 | 0 → 1 | Restore a light pig and poultry route in vanilla dark forest. Pale Garden stays harsh. |
| `forest/temperate` | 8 | 0 | 8 → 8 | Keep the productive deer, boar, chicken, and pig mix. Overlapping wet and wooded biomes get narrow corrections. |
| `forest/temperate_rainforest` | 6 | 6 | 1 → 6 | Restore chickens, foxes, and wolves across the verified variants with lighter entries in wetlands. Red pandas remain within their exact habitats. |
| `forest/tropical_dry` | 5 | 0 | 5 → 5 | Keep chicken and boar with tomato and eggplant. Conservative scrub and upland changes apply in shared members. |
| `forest/tropical_rainforest` | 10 | 6 | 3 → 9 | Restore suitable native poultry at a lower weight alongside the established soybean, avocado, eggplant, and melon routes. |
| `forest/warm_woodland` | 4 | 1 | 4 → 4 | Keep pigs and boar alongside avocado and tomato. Retain the distinct warm-forest wildlife. |
| `grassland/cold_steppe` | 4 | 4 | 4 → 4 | Rabbit at weight 18 and an initial pack chance floor of 0.16. This can be rabbit-led even with little other ground food. |
| `grassland/meadow` | 4 | 2 | 4 → 4 | Keep sheep leading montane meadows. Restore small rabbit and poultry populations at suitable edges. |
| `grassland/prairie` | 8 | 0 | 8 → 8 | Keep cattle and sheep central. Marl prairie stays differentiated and can draw from shore or marsh food routes. |
| `grassland/savanna` | 10 | 2 | 2 → 4 | Restore rabbit in native cacti savanna and light chicken in wooded savanna. Corn and tomato stay broad across the group. |
| `grassland/steppe` | 5 | 0 | 5 → 5 | Keep steppe rabbit. Adjacent dry scrub and steppe river now offer more reliable rabbit continuity. |
| `grassland/wooded` | 6 | 4 | 6 → 6 | Keep the tested cow-and-corn pairing in wooded prairie. Other woodland members gain modest habitat-specific additions. |
| `island/mushroom` | 1 | 0 | 1 → 1 | Keep mooshrooms and the native fungus routes. No general livestock addition. |
| `lake/saline` | 1 | 0 | 0 → 0 | Keep saline water sparse. Its playable food access comes from travel into nearby coast, scrub, or fresh water. |
| `ocean/arctic_deep` | 2 | 2 | 0 → 2 | Restore native Still Life cod and vanilla salmon. Keep narwhals as wildlife. |
| `ocean/arctic_shallow` | 2 | 2 | 0 → 2 | Restore the same native Arctic food fish by exact biome while preserving the seal and narwhal habitats. |
| `ocean/cold_deep` | 2 | 0 | 2 → 2 | Keep cod as the deep-water food source. |
| `ocean/cold_shallow` | 2 | 0 | 2 → 2 | Keep cod and salmon alongside marine wildlife. |
| `ocean/temperate_deep` | 2 | 0 | 2 → 2 | Keep cod and Youkai tuna as separate food-bearing routes. |
| `ocean/temperate_shallow` | 2 | 0 | 2 → 2 | Keep cod, lamprey, and yellow croaker. Keep their distinct fishing or spawn rules. |
| `ocean/tropical_deep` | 1 | 1 | 1 → 1 | Keep tuna and restore native deep-water bait fish and squid at reduced weights. |
| `ocean/tropical_shallow` | 2 | 0 | 0 → 0 | Keep tropical fish and warm-water wildlife. Seafood traps and adjacent coasts offer the food mix. |
| `ocean/warm_deep` | 2 | 2 | 2 → 2 | Restore native background schools and the vanilla deep-lukewarm cod exception alongside tuna. |
| `ocean/warm_shallow` | 2 | 0 | 0 → 0 | Keep the shallow mix of tropical fish, croaker, dolphins, and manatees where their rules allow. |
| `river/arctic` | 3 | 0 | 3 → 3 | Keep river salmon as a route into the cold biomes that depend on it. |
| `river/arid` | 2 | 1 | 0 → 1 | Support rabbit on dry steppe riverbanks. Retain distinct fishing and the sparse desert river. |
| `river/boreal` | 1 | 0 | 1 → 1 | Keep salmon and Youkai lamprey to complement adjacent rabbit and potato country. |
| `river/temperate` | 3 | 0 | 3 → 3 | Keep salmon, lamprey, and crab with river rice. No general livestock injection. |
| `river/tropical` | 1 | 0 | 0 → 0 | Keep fresh-water rice, separate fishing, and wildlife such as manatees where eligible. |
| `river/warm` | 3 | 0 | 3 → 3 | Keep crab, cucumber, and rice. Distinct rod catches provide alternatives. |
| `scrub/mediterranean` | 2 | 2 | 0 → 2 | Restore the verified rabbit route and occasional poultry or wolves where native. Tomato stays the plant anchor. |
| `scrub/xeric` | 6 | 6 | 0 → 6 | Restore rabbit in native dry-scrub members. Keep fox, mongoose, and other desert specialists. |
| `shore/arctic` | 7 | 0 | 0 → 0 | Keep polar bears as wildlife. The restored arctic fish in adjacent ocean can supply the diet. |
| `shore/arid` | 1 | 0 | 0 → 0 | Keep desert shoreline sparse. The food route is nearby water or inland rabbit. |
| `shore/temperate` | 5 | 0 | 5 → 5 | Keep the observed turtle and crab balance. Beetroot and cabbage use the corrected crop filters. |
| `shore/tropical` | 2 | 0 | 2 → 2 | Keep crabs and turtles with coconut-bearing shores. Trap routes stay separate. |
| `shore/warm` | 3 | 0 | 3 → 3 | Keep crabs, palms, turtles, and the sand-rooted crop routes. |
| `special/other` | 0 | 0 | 0 → 0 | This catch-all has no mapped members in the profile. No spawn additions. |
| `special/youkai` | 4 | 0 | 4 → 4 | Keep sakura deer and other verified Youkai routes. Forest overlaps can receive the appropriate woodland rules. |
| `tundra/open` | 9 | 5 | 8 → 8 | Keep rabbit the principal edible ground animal. Improve it where the existing habitat admitted only a low-weight entry. |
| `tundra/wooded` | 1 | 1 | 0 → 1 | Restore native rabbit and fox at useful but moderate weights. |
| `upland/alpine` | 13 | 3 | 3 → 5 | Add rabbit to selected grassy alpine sites and retain native sheep in those and boreal alpine tundra. Exposed alpine peaks stay sparse. |
| `upland/open` | 10 | 1 | 9 → 9 | Keep mutton and potatoes in suitable open uplands, with native rabbits in arid highlands. |
| `upland/snowy` | 7 | 0 | 0 → 0 | Keep exposed snow and glacier sparse. Snowy taiga overlaps can benefit from forest changes, and neighboring lowland supplies stay important. |
| `upland/wooded` | 5 | 4 | 2 → 4 | Support occasional pigs, foxes, or wolves in suitable native woodland. Keep red pandas specialized. |
| `wetland/arid` | 1 | 1 | 0 → 1 | Restore native rabbit in desert wetlands without adding a broad livestock pool. |
| `wetland/bog_fen` | 3 | 1 | 0 → 1 | Leave bog and mire interiors spare. Restore light poultry in fen on blocks that support the native spawn check. |
| `wetland/cold` | 4 | 1 | 0 → 0 | Keep frozen wetland interiors sparse. Native foxes return in arctic wetlands. |
| `wetland/mangrove` | 2 | 0 | 2 → 2 | Keep crab and cucumber, with frogs and manatees fulfilling wildlife roles. |
| `wetland/marsh_floodplain` | 5 | 2 | 5 → 5 | Keep marsh interiors centered on crab and rice. Restore low-weight cattle on native flooded prairie margins. |
| `wetland/tropical` | 3 | 0 | 0 → 0 | Keep rice and cucumber with the established warm-water and tropical wildlife mix. |
| `wetland/wooded` | 6 | 2 | 6 → 6 | Keep soybean, rice, cucumber, and crab. Restore suitable food and wildlife routes in temperate rainforest wetlands and aspen swamp. |

## Playtest

1. Install the matching 0.6.5 JAR and compatibility ZIP, keep Still Life Animal Garden enabled, and restart the world. Start with a new test world or fresh terrain on a copy. Existing animal populations are kept.
2. Walk comparable stretches of fresh cold steppe and boreal fields. Record rabbits encountered rather than judging by a single empty clearing. Use the same approach in conifer woodland for foxes and wolves, and in coastal or sparse temperate rainforest for chickens.
3. Check contrasting habitats in the same session. Try montane meadow or Mediterranean scrub for rabbits, Arctic water for cod or salmon, and a wooded prairie as a baseline for cattle. Check at least one deliberately harsh site such as a glacier, followed by its nearest productive margin.
4. Record the exact biome, distance through suitable terrain, game time, and whether the animals were found in new terrain or appeared later. Record the `animalMobCap` and `persistentAnimals` gamerules if encounters are broadly sparse. These tests are observations of encounter rate. The table establishes eligibility.
