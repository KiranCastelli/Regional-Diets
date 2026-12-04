# Spawn balance in 0.6.1

Install the Regional Diets JAR and enable the matching compatibility ZIP in the test world. Keep the Still Life Animal Garden compatibility pack enabled. Regional Diets replaces the original Animal Garden spawn modifier at its own resource ID and points it at a Regional Diets habitat tag. The Still Life overlay continues to own its original selector tags. The two packs have no shared override paths. Load the Regional Diets ZIP after the base mod data and restart the world so NeoForge applies the biome modifiers.

The [row audit](spawn-balance-audit.json) records the disposition of all 76 animal routes and 68 crop and plant routes in the workbook. The active files remain in the standalone profile datapack. Native placement checks, dimensions, and acquisition methods continue to apply.

## Animal examples

- Cows prefer prairie and open wooded grassland, with lower-weight temperate woodland and meadow alternatives. Sheep favor pasture, meadows, and open uplands. Pigs and chickens keep woodland options plus lower-weight open areas.
- Himalayan red pandas can use cool wooded uplands and bamboo-jungle or old-growth rainforest fallback habitats. The other red panda uses moist wooded highlands, bamboo jungle, and monsoon forest. Neither selector includes plains. There is no mandatory nearby-bamboo check.
- Manatees use six exact warm-water biome IDs from the workbook. The natural placement check needs water in the candidate block and the block below it. The natural population limit counts up to two loaded manatees within 96 blocks, including legacy animals. Chunk-generation checks require water. Population counting uses the live server's loaded entity index. Existing manatees stay in the world.
- Vanilla goats use alpine or snowy uplands, frogs use swamps and warmer wetlands, and cod favor cool or temperate open ocean. Tropical fish retain the lush-cave exception. Horses and camels retain eligible existing entries, including their native breed or structure routes. The balance pass collapses duplicate biome-list entries for them without adding another injection.
- Villages, trap horses, trader llamas, bred animals, crab traps, and Starcatcher rod catches continue to use their native routes. Bats and glow squid keep their broad cave-compatible biome envelope and native dark-cavity or submerged checks.

## Where to look for crops

Wild features apply as chunks generate. The seven managed Farmer’s Delight crops use the same habitat tag at biome injection and at the patch position as of 0.6.4. The retained temperature and exclusion filters apply before a patch is added to a biome. The attempt figures below apply **before** the feature checks terrain and survival. Cultivated crops, their seed recipes, and pre-existing wild patches keep functioning.

| Crop or plant | Where to look |
| --- | --- |
| Rice | Marshes, floodplains, wooded and tropical wetlands, and fresh temperate to tropical river margins with suitable shallow water. Patch attempt 1 in 16. |
| Tomato | Savanna, dry tropical woods, Mediterranean scrub, and warm woodland that passes the dry-biome filter. 1 in 48. |
| Carrot and onion | Mild meadows and prairie, plus light temperate forest for carrots or wooded grassland for onions. Both keep the original temperature filter and have a 1-in-55 attempt. |
| Potato | Cool steppe, boreal fields, cool conifer country, and suitably cool open hills or meadows. The temperature window is 0.1–0.65 so the installed boreal fields and cold-taiga clearings qualify. Wild patches still require suitable ground. 1 in 48. |
| Beetroot and cabbage | Sandy temperate to warm coasts above water. 1 in 24 each. |
| Corn | Open temperate prairie, wooded grassland clearings, and suitable savanna. 1 in 20. |
| Cucumber | Grassy swamp and mangrove banks, tropical wetlands, and warm riverbanks. Open cold conifer country is excluded. 1 in 20. |
| Eggplant | Grass-block openings in warm rainforests and seasonally dry tropical woodland, including sparse jungle and monsoon margins. 1 in 24. Wild plants can yield white eggplant or seeds. Cultivated regular eggplant uses its own harvest. |
| Avocado and coconut | Avocado grows in humid tropical forests and suitable warm woodland. Coconut palms use sandy warm and tropical coastlines above water. Both retain their original tree survival and placement filters. |
| Red bean, soybean, Udumbara and Youkai tea | Red bean favors birch/aspen openings, meadows, and cherry woods. Soybean favors warm forests and wooded wetlands. Udumbara uses grassy swamp and bayou edges. Tea uses wooded foothills, meadows, and cherry woods. |
| Youkai grapes | Red favors temperate and warm woodland, black conifer openings, and white birch and meadow edges. The native shared selector, variety checks, and exclusions still govern which color generates. Tavern grapes keep their separate vine and trellis routes. |
| Pumpkins, melons, berries, sugar cane, cactus | Native patches remain. Suitable prairie/woodland, tropical forest, cool woods, freshwater riverbanks, and dry desert scrub respectively receive a fallback when a native feature is absent. Native pumpkin attempts also increase from 1 in 300 to 1 in 120. |
| Kaleidoscope seeds | Straw-hat grass drops keep their existing baseline. An additional chance applies in suitable habitats: wet river areas for rice, warm dry grassland for tomato and chili, meadows and birch edges for lettuce, warm wooded slopes for tea, and warm tropical openings for Chinese Food eggplant. |
| Mushroom colonies | Farmer’s Delight colonies keep their established mushroom habitat and mycelium check. Native mushrooms and tree features keep their own placement. |

Unresolved source hooks include the effective Tavern wild grapevine decorator, separate Caterpillar and End Caterpillar acquisition, and the Youkai mud crab variant selector. Those routes retain the installed behavior. The row audit records the complete disposition of special and dimension-specific routes. [Workbook](https://docs.google.com/spreadsheets/d/1qBerHKG5GI_Nb5vSMtJr6OaKuFoUOmZf3WTripjyvcc/edit)
