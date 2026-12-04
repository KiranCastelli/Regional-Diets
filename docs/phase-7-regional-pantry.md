# Regional pantry and menu

Regional Diets 0.7.0 adds the regional food backend and chat commands. It uses the 0.6.5 spawn rules, the crop placement fixes, and the recipes the live server accepts. Cooking, gathering, and the use of imported foods follow the installed mods. No new items or player progression are required.

## Player commands

| Command | Result |
| --- | --- |
| `/regionaldiet status` | Shows the cell and survey coverage, what you can gather or prepare from the current biome, and the leading foods in the surveyed cell. |
| `/regionaldiet pantry [page]` | Lists confirmed ingredients you can acquire directly in the cell and the method for each. |
| `/regionaldiet menu [page]` | Lists every confirmed food, from raw food through simple preparation and multi-ingredient dishes. |
| `/regionaldiet explain <item>` | Shows the sources for an exact item or the recipe variants and their local choices. Absent ingredients are marked unconfirmed in a partial cell. |
| `/regionaldiet food_audit [page]` | Shows recipe and source counts plus skipped entries. This command requires permission level 2. |

These pantry commands operate in the Overworld. The current biome is read from the loaded chunk and gives visitors options before a new survey sample is saved. The rest of the menu comes from the shared region's saved surface observations. The immediate biome may reveal things like cave vines while a player is there. Ordinary surface surveying does not survey underground terrain. Commands do not force chunks to load. Reopening the world uses the saved survey, and a successful recipe or datapack reload creates a new recipe index. Changes to world-generation registries or biome modifiers can require a world restart.

For example, after surveying rabbit habitat, `minecraft:cooked_rabbit` can appear. Rabbit stew waits for carrot, potato, and an eligible mushroom as well. A recipe that needs one of those ingredients doesn't appear as a to-do item while it's missing. Entering a humid temperate beach with the compatibility ZIP can show beetroot, cabbage, and crab before you gather them. If a valid rice and salmon route is also discovered in the cell, salmon rolls can join the menu.

## How food is resolved

- Direct harvest and animal sources use exact item IDs, loot table IDs where applicable, and the **effective** biome spawn list or placed-feature list. An animal needs a positive spawn entry. A wild crop needs its live feature in the biome, so Farmer's Delight temperature and exclusion filters apply before a crop can qualify. Sources describe habitat eligibility. Ground, water, timing, rarity, and population controls still affect what a player will encounter.
- Native byproducts include eggs and milk. Recipes using cultivated ingredients can follow a local seed source, such as wild corn kernels to mature corn or wild eggplant seeds to cultivated regular eggplant. Sources for white eggplant and regular eggplant remain distinct. An imported seed or an item sitting in a player's inventory does not mark a region as its source.
- Crab traps have separate nodes with their verified loot tables and local bait or chum requirements. Starcatcher reads the selected catch definitions and checks the loaded fish registry, biome inclusions and exclusions, dimension, water, and supported conditions. A rare or time-limited catch ranks below broadly available food. Different fish and crab items never substitute for each other unless the loaded recipe slot actually accepts both.
- Recipe proofs use actual ingredient and tag matches. Every food slot needs a local alternative. Empty cookware and serving supplies from the explicit list do not define the local diet. Local processors such as cooking, cutting, and dough preparation can satisfy later recipe slots. Flex-pot recipes that require different items across slots use a distinct assignment. A cycle cannot make any ingredient local without a rooted source.
- An ingredient's score counts observed samples in the union of its eligible biomes. A dish ranks by the least available of its selected ingredients. Common routes rank ahead of specialist routes. Ecology composition appears beside this menu, and overlapping ecology tags do not count the same biome samples twice. A small observed habitat can still contribute real food.

## Profile files and support boundaries

Catalogs live under `data/<namespace>/regional_diets/diet_catalogs/` in the separate compatibility pack. Each source supplies an exact item, method, eligible entity or feature IDs or biome tag, and a human-readable evidence note. Optional prerequisites, loot-table validation, and specialist ranking cover narrower acquisition methods. Trap data uses a verified wet habitat tag as a conservative survey boundary and still requires the trap's native water and bait conditions.

Recipe policies allow the verified vanilla crafting and cooking serializers, Farmer's Delight cooking and cutting, selected Kaleidoscope Cookery stations, and verified Youkais’ Feasts cooking paths. The index reads the live `RecipeManager` instead of a fixed dish list. It accepts food items and catalogued served dishes, plus exact processing intermediates. Mod recipe types that hide inputs behind custom mechanics need their own verified projection. The included Youkai cuisine projection uses the live inputs and the verified sushi or gunkan base. Water and milk stockpots are supported. Live food recipes with unsupported stockpot bases, empty tags, or stack-sensitive inputs are skipped with an audit message.

The rod adapter currently qualifies specific Overworld water routes with a confirmed biome selector and a surface-compatible elevation window. Bait-gated trophy catches, progression and structure requirements, underground-only fishing, and unverified catches stay outside this menu. Trap loot is kept separate from rod catches and natural drops. Unverified custom harvests, trader imports, fermentation with fluid outputs, and other specialized serializers stay outside the playable local menu until their exact requirements can be modeled. Cooking those foods remains available through the normal mods.

The workbook's proposed dish slots were useful for locating recipes. The rule here is stricter for the agreed pantry design. A local fish stew needs the fish, onion, **and** tomato sauce route. Only empty serving supplies are exempt. See the [planning guide](ecology-diet-planning.md), [animal balance review](animal-balance-0.6.5.md), and [source workbook](https://docs.google.com/spreadsheets/d/1qBerHKG5GI_Nb5vSMtJr6OaKuFoUOmZf3WTripjyvcc/edit).

## Test in the installed profile

1. Install the matching 0.7.0 JAR and compatibility ZIP and retain the Still Life Animal Garden overlay. Start a test world and run `/regionaldiet food_audit`. Check the live recipe count and inspect unexpected missing installed items or targets.
2. Enter cold steppe or boreal fields. Run `/regionaldiet status` and `/regionaldiet explain minecraft:cooked_rabbit`. Cooked rabbit should qualify when rabbit is in the effective biome spawn list. `/regionaldiet explain minecraft:rabbit_stew` should show the missing ingredients. Explore a suitable meadow and fungus habitat inside the same cell to confirm the menu can expand.
3. Enter a temperate beach and check the direct crops and crab. Explore freshwater margins in the same or another cell and check `/regionaldiet explain farmersdelight:salmon_roll`. The output should depend on its actual salmon slice and cooked rice routes.
4. Save, reopen, and check the same region. Use `/reload` and verify the recipe explanation still agrees with the active recipes. Existing cooking and wild placement are governed by the current modpack.

This release provides the backend and command interface. A physical guide, made/eaten tracking, food bonuses, and the tentative exotic slot remain separate design work.
