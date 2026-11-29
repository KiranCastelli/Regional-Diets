# Regional Diet Mod Project Reference

Snapshot taken 2026-11-29 from the Modrinth profile at `modpacks mine`. This document records the profile and the newest save found during inspection. File presence, loader discovery, and actual runtime behavior are called out separately where they differ.

## Project goal

Build a Minecraft addon for Spice of Life: Valheim Reforged that gives each location a world-defined regional cuisine. The world determines which ingredients are locally available. A player opens a cookbook to see dishes and ingredients to work toward, explores the local area to discover resources, and receives regional food benefits when eating suitable meals.

The current design direction uses stable regions of roughly 500 blocks across. A region's cuisine includes habitats within its area, so a forest-and-coast region can support both inland and coastal meals. Neighboring regions may share many ingredients and differ gradually. Crossing to another region can change the available cuisine while keeping shared local foods relevant. Keep this as project intent, not implemented behavior.

## Profile and runtime

- Minecraft 1.21.1
- NeoForge 21.1.265 with FML 4.0.45
- Java runtime in the inspected launch log: Azul OpenJDK 21.0.12+8-LTS
- The last log inspected is dated 2026-11-28 and shows NeoForge discovering the major food, worldgen, and biome compatibility mods.
- 204 jar or disabled-jar files were present in the profile's mods folder.
- 15 files end in `.jar.disabled` and are disabled by filename.
- Four Fabric-only jars were explicitly skipped by the NeoForge loader. They remain on disk and are not active in this launch.
- The complete file-by-file mod inventory is appended at the end. Config folders can remain after a mod is disabled or removed. For example, AppleSkin is disabled while `config/appleskin-client.toml` remains, Atmosfera is disabled while `config/atmosfera.json` remains, and EuphoriaPatcher is disabled while its config directory remains.
- No Terralith jar was identified in the active profile inventory. The active large biome/worldgen mod found was Lithosphere, with Still Life and Starcatcher also present.

## Selected existing save

The newest save by the `level.dat` modified time is `saves\New World (6)`. Its `level.dat` was last modified 2026-11-28 04:46 local profile time.

- Minecraft version stored in save: `1.21.1`
- Dimension: `minecraft:overworld`
- The save has generated overworld, Nether, End, and DimDungeons data folders. There are also world data folders from Streams Reflowing, Voxy, ChunkSmith, Diorama, and other installed mods.
- The save's own `datapacks` directory was empty, but `level.dat` records the actual enabled and disabled datapacks for the world. Enabled relevant packs include `Treeplacer-Still_life-b1.0.zip`, `Structure Tags Still_Life-b1.0.zip`, and `Still-Life_Animal-Garden_Compat_1.21.1_NeoForge.zip`. Other enabled data include Ecliptic Seasons climate, snow, and rain packs, Starcatcher fishing, tide, and Create packs, Kaleidoscope Chinese Food fuzzy cooking recipes, and Kaleidoscope compatibility packs for always, compat, and soup. The save also records `trade_rebalance`, `bundle`, and several Selling Bin currency and food compatibility packs as disabled.
- No biome map was extracted from the save. The region's actual local biome and food-resource inventory still needs an in-game survey or biome data extraction.

## World generation and biome-tag stack

### Active or present worldgen components

- Lithosphere `1.8-1.21.1-8-BETA` is installed and discovered by NeoForge.
- Still Life `b1.0`, an unofficial 1.21.1 backport, is installed and discovered.
- Starcatcher `3.0.6` is installed and discovered. Its jar defines broad biome tags including beach, forest types, ocean types, rivers, and swamp.
- Lithostitched `1.7.13` supports biome/worldgen integration.
- TerraBlender `4.1.0.8` is installed.
- Streams Reflowing `2.12.6` changes river generation.
- William Wythers' T&T / Towns and Towers structure content is present through `t_and_t-fabric-neoforge-1.13.11.jar`.
- The profile has `more_density_functions`, `Voxy World Gen V2`, and several world/structure mods. These affect terrain, rendering, or structures and should be checked before changing worldgen settings.
- The save's level metadata confirms the enabled datapack set. The three relevant global packs are enabled in this world. Already-generated chunks still preserve their stored biome data, so worldgen changes should be validated in a new test world.

### Datapacks and shared tags

The profile contains these Moonlight global datapacks:

1. `Still-Life_Animal-Garden_Compat_1.21.1_NeoForge.zip`
2. `Structure Tags Still_Life-b1.0.zip`
3. `Treeplacer-Still_life-b1.0.zip`

The profile-level `datapacks` folder also contains `Structure Tags Still_Life-b1.0.zip`. This same structure-tag pack appears in both places. The existing save's own datapacks folder is empty. The profile has Global Packs installed, but the `global_packs/optional_data`, `required_data`, and `required_resources` folders were empty at inspection.

The Animal Garden compatibility datapack is a useful model for the proposed diet tags. It defines tags under `custom:animalgarden/*` that group Still Life biomes into habitats, including alpine, beach, cold ocean, deep frozen ocean, forested mountain, frozen ocean, hot desert, jungle, meadow, open grassland, open mountain, river, savanna, snowy forest, snowy mountain, temperate forest, and temperate ocean. Animal Garden species tags then refer to those habitat tags.

The Structure Tags datapack maps many Still Life biomes into broad `custom:desert`, `custom:plains`, `custom:savanna`, `custom:snowy`, and `custom:taiga` groups. It redirects vanilla village and Towns and Towers structure biome eligibility through those tags. This is existing precedent for compatibility data layered over a biome overhaul.

Starcatcher defines common biome groups such as `starcatcher:is_beach`, `starcatcher:is_ocean`, and `starcatcher:is_river`, with compatibility references to common tags and optional TFC tags.

## Animal habitats and food resources

The active Animal Garden modules include bongo, common raven, culpeo fox, fennec fox, harp seal, manatee, meerkat, narwhal, owl, porcupine, prairie dog, red panda, red river hog, sea otter, snow leopard, spring hare, sugar glider, vicuna, white rhinoceros, and yellow mongoose. Their biome tags are remapped by the Still Life compatibility datapack. Examples:

- Manatee uses the river and beach habitat tags.
- Sea otter uses temperate-ocean and cold-ocean habitat tags.
- Harp seal and narwhal use frozen-ocean habitats.
- Prairie dog uses open-grassland and meadow habitats.
- Red panda uses jungle.
- Snow leopard uses snowy forest, snowy mountain, and alpine habitats.
- Common raven, owl, and porcupine use temperate forest, with owl also using snowy forest.
- Meerkat, red river hog, spring hare, white rhinoceros, and yellow mongoose use savanna or hot desert habitats.
- Fennec fox uses hot desert.
- Vicuna uses open mountain and alpine.
- Bongo uses forested mountain and jungle.
- Culpeo fox uses forested mountain.

These tags document animal spawn suitability. They do not prove that an animal drops edible meat. Check each animal's item drops and breeding behavior before treating it as a food source. Vanilla livestock and wild animals also matter, especially cows, sheep, pigs, chickens, rabbits, and fish.

Youkai's Feasts adds food and ingredient sources with its own biome tags. Confirmed tag examples from its jar:

- Deer and boar use `youkaisfeasts:youkai_biomes`, which includes its sakura forest, sakura taiga, sakura birch forest, and animal path biomes.
- Tuna uses deep ocean.
- Crab and crab fishing use beach, river, swamp, and ocean-related tags.
- Mud crab uses river and swamp.
- Lamprey uses rivers and ocean.
- Tea appears in flower forest, meadow, cherry grove, grove, and mountain biomes.
- Grapes use forest, coniferous-tree, taiga, and Youkai biome tags. White grapes use birch/flower forest variants, while black grapes use coniferous and taiga variants.
- Soybean uses dark forest, jungle, swamp, and Youkai biomes. Red bean and cucumber have their own biome lists.

Animal Garden spawn config files live in `config/animalgarden_*config.properties`. They set spawn weights, group sizes, persistence, and nearby population caps. Current values are included in those files and should be consulted when tuning populations.

Other relevant resource systems include Starcatcher fish and fish habitats, Youkai crop/animal sources, Crabber's Delight crab traps, Farmer's Delight crops and kitchen stations, and Still Life flora. Some ingredients are harvested or farmed rather than spawned as mobs. Track the collection method in ingredient rules.

## Food, cooking, and cookbook systems

### Valheim Reforged

Installed and discovered version `sol_valheim_reforged-1.1.7-neoforge-1.21.1`. This replaces the normal hunger-bar gameplay with three timed food slots that grant temporary health and regeneration. Its item tags include `high_nutrients`, `low_nutrients`, `always_edible`, `spoiled_food`, `not_food`, and `sliceable_food`.

Current common config values are starting health 6 health points, total food health cap 40 points, passive regeneration once per 100 ticks, 60-tick post-damage regeneration cooldown, and 180 seconds of food duration per saturation point. Unstackable foods receive bonus duration. Food slots damage players when they expire. Sleeping does not deplete food duration, passive regeneration is enabled, and saturation compatibility is disabled. The client HUD uses the default position at scale 0.9. The addon should integrate with Valheim Reforged's food scoring and tooltip behavior.

### LunchTime Cookbook

Installed and discovered version `lunchtimecookbook-neoforge-1.21.1-1.0.0`. This is the player-facing culinary catalogue. Its common config enables the portable cookbook, shows pure ingredients in the All tab, and follows preparation chains up to three steps. It auto-detects culinary items and recipe displays.

- JEI is installed. The cookbook config has JEI integration enabled and EMI integration enabled. EMI itself was not found in the mods folder, so expect the JEI route to supply recipe displays.
- Farmer's Delight, Create, Brewin' and Chewin', Kaleidoscope Cookery, and Kaleidoscope Tavern integrations are enabled.
- No explicit item, recipe, recipe-type, or integration exclusions are configured.
- The client config remembers the last page and caches its recipe index between sessions.
- This catalogue is a dynamic source of the food and ingredient registry for playtesting. Any new regional book should link to or reuse its recipe knowledge where possible instead of maintaining a second recipe database.

### Cooking stations and other books

- Farmer's Delight `1.3.4` is active. Its cooking pot recipe book is enabled. Village compost heaps, Farmer's Delight crops in village farm plots, chest loot, vanilla crop crates, and tagged tomato-vine ropes are enabled in config.
- Hands-On Delight `1.4.1` is active. Cooking pot, cutting board, keg, skillet, stove, and recipe book are enabled. It removes crafting-grid recipes for specified Farmer's Delight foods and requires stirring for its pot workflow. Cooking time multipliers are all 1.0.
- JEI `19.44.0.401` is active.
- ModRecipeBook `2.3.0` is active. The save has `modded_recipe_book_discoveries.txt`, currently listing 218 discovered registry IDs.
- Patchouli, Field Guide, Modonomicon, and other reference-book libraries/mods are installed. LunchTime Cookbook is the food-index book identified for this mod concept.

### Active food and cooking mods

These files are present and NeoForge-discovered:

- Farmer's Delight and Hands-On Delight
- Crabber's Delight
- Cultural Delights
- Kaleidoscope Cookery, Tavern, Chinese Food, End, Nether, World Liquor, Contraption, compatibility pack, and texture expansion
- Starcatcher and Starcatcher Delight
- Youkai's Feasts
- More Delight
- Create and Slice & Dice, with possible Create-based food processing
- Still Life and Starcatcher resource systems can introduce additional plants or fish
- LunchTime Cookbook and ModRecipeBook index recipes
- Other recipe content is bundled through compatibility packs. Inspect the runtime recipe registry and Lunchtime Cookbook index for the definitive list.

Representative dishes and ingredients verified in jar recipe data include Farmer's Delight beef stew, baked cod stew, bone broth, cabbage rolls, chicken soup, dumplings, fish stew, fried rice, mushroom rice, noodle soup, onion soup, pasta with meatballs, ratatouille, squid-ink pasta, vegetable noodles, bacon and eggs, hamburgers, mutton wraps, steak and potatoes, and stuffed potato; Crabber's Delight crab cakes, clam chowder, bisque, seafood gumbo, shrimp fried rice, cooked crab/shrimp/clawster, and stuffed nautilus shell; Cultural Delights creamed corn, elote, poached eggplant, spicy curry, avocado toast, burritos, tacos, and rolls; Kaleidoscope Cookery/Chinese Food dishes such as sashimi, Sichuan boiled fish, Sichuan boiled pork, wontons, beef noodles, lamb and radish soup, borscht, rice dishes, and numerous regional soups; Starcatcher Delight fish and chips, fish salad, fish omelette, hosomaki, spore nigiri, and stews; Youkai dishes including tamagoyaki, Tuscan salmon, grilled eel over rice, onigiri, lamprey skewers, tofu dishes, tea drinks, mochi, and regional soups; More Delight mashed potatoes, potato salad, carrot soup, beef/chicken rice, and creamy pasta; Kaleidoscope End/Nether meals use dimension-specific ingredients.

## Existing data relevant to regional diet implementation

- The pack already relies on biome tags to adapt animals and structures to the Still Life biome IDs.
- Start with a small set of mod-owned dietary habitat tags, then add compatibility datapacks for this profile's biome groups and crop/animal mods. Prefer tag-driven mappings over hard-coded biome ID lists.
- Keep habitat eligibility separate from ingredient availability. A biome can support a crop, wild plant, fish habitat, or animal, each with a distinct acquisition method and season.
- Define recipe locality from key ingredients, not every ingredient. Record the qualifying ingredients and acquisition steps so the cookbook can explain why a dish belongs to the region.
- Keep the regional area stable and preserve progress by region. The current design target is approximately 500 blocks in radius with nearby cuisines sharing ingredients.
- Because Ecliptic Seasons is installed and configured, consider season as a future crop/forage availability dimension. It is an optional later layer, not a current requirement.
- Player food effects are timed in Valheim Reforged. A regional bonus should be applied at meal consumption or captured for that meal's timer so crossing regions does not unpredictably rewrite active food slots.
- Village profession ideas and fully revised animal/plant spawning are future scope. Towns and Towers, vanilla village structure tags, and Farmer's Delight village crop settings provide existing hooks to study.

## Known caveats from the inspected profile

- The player requested a detailed pack/world reference. This is an inventory snapshot, not a guarantee that every discovered jar is bug-free or every recipe is available in a particular in-game screen.
- Four Fabric-only jars were skipped by the NeoForge startup log: Eating Animation, Footprint Particle, Iris Extension, and Voxy. A NeoForge Voxy World Gen jar is separately present and discovered.
- The latest log includes repeated JEI empty-item-stack errors from Starcatcher creative tabs and unknown recipe-category warnings for some custom Rune/Kaleidoscope/Youkai recipe types. Check whether LunchTime Cookbook can read all of those displays through JEI, especially custom stations.
- The latest log also shows a Controlify mixin injection warning against Sodium's FlatButtonWidget. Treat as a compatibility note for that launch, unrelated to food until a test shows otherwise.
- Existing generated chunks use the saved worldgen data. Make new-world test profiles before changing world-generation configuration or biome tags.
- Mod configs may be stale. Runtime discovery in the latest log and the `.jar.disabled` suffix are stronger status evidence than config filenames alone.

## Primary local paths

- Profile config: `config/`
- Mods: `...\mods`
- Profile datapacks: `...\datapacks`
- Moonlight global datapacks: `...\moonlight-global-datapacks`
- Selected save: `...\saves\New World (6)`
- Mod discovery log: `...\logs\latest.log`
- Save recipe discoveries: `...\saves\New World (6)\modded_recipe_book_discoveries.txt`

## Complete mods-folder inventory

Status meanings: `DISABLED` means filename ends in `.jar.disabled`. `SKIPPED` means the latest inspected NeoForge log explicitly skipped a Fabric-only jar. `FOUND IN LOG` means a matching file was found by the inspected log. `PRESENT, STATUS UNCONFIRMED` means the file is present but the inspected log did not establish its runtime state.

### File-by-file status

- DISABLED | a_good_place-1.21-1.2.6-neoforge.jar.disabled
- FOUND IN LOG | accessories-neoforge-1.1.0-beta.53+1.21.1.jar
- FOUND IN LOG | AdvancementPlaques-1.21.1-neoforge-1.6.8.jar
- FOUND IN LOG | AmbientEnvironment-neoforge-1.21.1-18.0.0.2.jar
- FOUND IN LOG | AmbientSounds_NEOFORGE_v6.3.8_mc1.21.1.jar
- FOUND IN LOG | animalgarden-bongo-1.0.1-neoforge-1.21.1.234.jar
- FOUND IN LOG | animalgarden-commonraven-1.0.0-neoforge-1.21.1-21.1.213.jar
- FOUND IN LOG | animalgarden-culpeofox-1.0.0-neoforge-1.21.1.235.jar
- FOUND IN LOG | animalgarden-fennecfox-1.0.1-neoforge-1.21.1-21.1.215.jar
- FOUND IN LOG | animalgarden-harpseal-1.0.0-neoforge-1.21.1-21.1.219.jar
- FOUND IN LOG | animalgarden-manatee-1.0.0-neoforge-1.21.1-21.1.209.jar
- FOUND IN LOG | animalgarden-meerkat-1.0.4-neoforge-1.21.1-21.1.213.jar
- FOUND IN LOG | animalgarden-narwhal-1.0.0-neoforge-1.21.1-21.1.219.jar
- FOUND IN LOG | animalgarden-owl-1.2.2-neoforge-1.21.1-21.1.206.jar
- FOUND IN LOG | animalgarden-prairiedog-1.0.1-neoforge-1.21.1-21.1.217.jar
- FOUND IN LOG | animalgarden-redpanda-1.1.1-neoforge-1.21.1-21.1.213.jar
- FOUND IN LOG | animalgarden-redriverhog-1.0.0-neoforge-1.21.1-21.1.222.jar
- FOUND IN LOG | animalgarden-seaotter-1.1.0-neoforge-1.21.1-21.1.213.jar
- FOUND IN LOG | animalgarden-snowleopard-1.0.0-neoforge-1.21.1-21.1.219.jar
- FOUND IN LOG | animalgarden-springhare-1.0.0-neoforge-1.21.1-21.1.219.jar
- FOUND IN LOG | animalgarden-sugargilder-1.0.0-neoforge-1.21.1-21.1.214.jar
- FOUND IN LOG | animalgarden-vicuna-1.0.0-neoforge-1.21.1-21.1.220.jar
- FOUND IN LOG | animalgarden-whiterhinoceros-1.0.0-neoforge-1.21.1-21.1.213.jar
- FOUND IN LOG | animalgarden-yellowmongoose-1.0.0-neoforge-1.21.1.235.jar
- FOUND IN LOG | animalgarden_porcupine-1.0.2-neoforge-1.21.1-21.1.213.jar
- DISABLED | appleskin-neoforge-mc1.21-3.0.9.jar.disabled
- FOUND IN LOG | aquariuslibs-1.2.0-neoforge-1.21.1-21.1.217.jar
- FOUND IN LOG | archers-neoforge-3.1.3+1.21.1.jar
- FOUND IN LOG | architectury-13.0.11-neoforge.jar
- FOUND IN LOG | armor_model_api-neoforge-1.1.0+1.21.1.jar
- FOUND IN LOG | AsyncParticles-21.1.4.0-alpha.2+1.21.1.jar
- DISABLED | atmosfera-2.7.2+mc1.21.1.jar.disabled
- FOUND IN LOG | autohud-8.11+1.21.1-neoforge.jar
- FOUND IN LOG | azurelibarmor-neo-1.21.1-3.1.3.jar
- FOUND IN LOG | better_climbing-neoforge-4.jar
- FOUND IN LOG | better_modlist-21.1.1.jar
- FOUND IN LOG | bettercombat-neoforge-2.4.0+1.21.1.jar
- FOUND IN LOG | betterdays-1.21.1-3.3.6.3-NEOFORGE.jar
- DISABLED | BetterThirdPerson-neoforge-1.9.0.jar.disabled
- FOUND IN LOG | bookshelf-neoforge-1.21.1-21.1.81.jar
- FOUND IN LOG | bundle-api-neoforge-1.1.0.jar
- DISABLED | c2me-neoforge-mc1.21.1-0.3.0+alpha.0.91.jar.disabled
- FOUND IN LOG | CameraOverhaul-v2.1.1-neoforge+mc[1.21-1.21.1].jar
- FOUND IN LOG | Camerapture-1.10.12+mc1.21.1-neoforge.jar
- DISABLED | chunksmith-3.4.0+1.21.1-neoforge.jar.disabled
- DISABLED | Chunky-NeoForge-1.4.23.jar.disabled
- FOUND IN LOG | cloth-config-15.0.140-neoforge.jar
- FOUND IN LOG | collective-1.21.1-8.39.jar
- FOUND IN LOG | compactf3-1.2.0.jar
- PRESENT, STATUS UNCONFIRMED | connector-2.0.0-beta.16+1.21.1-full.jar
- FOUND IN LOG | continuity-3.0.0+1.21.neoforge.jar
- FOUND IN LOG | controlify-3.0.1+lts+1.21.1-neoforge.jar
- FOUND IN LOG | Controlling-neoforge-1.21.1-19.0.5.jar
- FOUND IN LOG | coolrain-1.21.1-NeoForge-1.0.1.jar
- FOUND IN LOG | cosycritters-0.2.1+1.21.1-neoforge.jar
- FOUND IN LOG | crabbersdelight-1.21.1-1.2.6.jar
- FOUND IN LOG | create-1.21.1-6.0.10.jar
- FOUND IN LOG | create-aeronautics-bundled-1.21.1-1.3.0.jar
- FOUND IN LOG | createbigcannons-5.11.3+mc.1.21.1.jar
- FOUND IN LOG | CreativeCore_NEOFORGE_v2.13.43_mc1.21.1.jar
- FOUND IN LOG | cristellib-neoforge-1.21.1-3.1.7.jar
- FOUND IN LOG | culturaldelights-0.17.8.jar
- FOUND IN LOG | curios-neoforge-9.5.1+1.21.1.jar
- FOUND IN LOG | darkpaintings-neoforge-1.21.1-21.1.7.jar
- FOUND IN LOG | Data_Anchor-neoforge-1.21.1-2.0.0.13.jar
- FOUND IN LOG | delightlib-26.05.18-1.21-neoforge.jar
- FOUND IN LOG | denseflower-1.0.0.jar
- FOUND IN LOG | diegesis-neoforge-1.21.1-1.0.0-beta.9.jar
- FOUND IN LOG | dimdungeons-203-neoforge-1.21.0.jar
- DISABLED | diorama-0.10.1+neoforge-1.21.1.jar.disabled
- FOUND IN LOG | distantthunders-mc1.21.1-neoforge-1.1.0.jar
- DISABLED | dopedhorses-neoforge-1.2.4-1.21.1.jar.disabled
- FOUND IN LOG | doubledoors-1.21.1-7.2.jar
- FOUND IN LOG | Drip Sounds-0.5.2+1.21.8-NeoForge.jar
- FOUND IN LOG | DustyDecorations_1.21.1Neoforge_V1.13.jar
- FOUND IN LOG | DyedFlames-v21.1.1-1.21.1-NeoForge.jar
- FOUND IN LOG | dynamic-fps-3.11.4+minecraft-1.21.0-neoforge.jar
- SKIPPED | eating-animation-1.21+1.9.72.jar
- FOUND IN LOG | Ecliptic-Seasons-MultiMod-Patch-1.21.1-neoforge-0.31.0.jar
- FOUND IN LOG | EclipticSeasons-1.21.1-neoforge-0.14.1.1.jar
- FOUND IN LOG | EclipticSeasons-Bundles-0.18.0.jar
- FOUND IN LOG | eg_particle_interactions-0.4.1-neoforge-mc1.21.1.jar
- FOUND IN LOG | entity_model_features-3.2.4-1.21-neoforge.jar
- FOUND IN LOG | entity_texture_features_1.21-neoforge-7.1.jar
- FOUND IN LOG | entityculling-neoforge-1.10.5-mc1.21.1.jar
- DISABLED | EuphoriaPatcher-1.11.2-r5.10-neoforge.jar.disabled
- FOUND IN LOG | FarmersDelight-1.21.1-1.3.4.jar
- FOUND IN LOG | Fastquit-3.0.1+1.21.1neoforge.jar
- FOUND IN LOG | ferritecore-7.0.3-neoforge.jar
- FOUND IN LOG | fieldguide-neoforge-1.21.1-1.15.1.jar
- SKIPPED | footprintparticle-0.5.4b-mc1.21(.1).jar
- FOUND IN LOG | forgified-fabric-api-0.116.15+2.3.6+1.21.1.jar
- FOUND IN LOG | fzzy_config-0.7.6+1.21+neoforge.jar
- FOUND IN LOG | geckolib-neoforge-1.21.1-4.9.2.jar
- FOUND IN LOG | globalpacks-neoforge-1.21.1-21.0.6.jar
- FOUND IN LOG | gnetum-3.3.6.jar
- FOUND IN LOG | handcrafted-neoforge-1.21.1-4.0.3.jar
- FOUND IN LOG | handson_delight-neoforge-1.21.1-1.4.1.jar
- DISABLED | horsescanswim-1.1.0.jar.disabled
- FOUND IN LOG | horsing-around-neoforge-0.8.0-1.21.1.jar
- FOUND IN LOG | Iceberg-1.21.1-neoforge-1.3.2.jar
- FOUND IN LOG | icys-better-horses-2.1.8-neo-1.21.1.jar
- FOUND IN LOG | ImmediatelyFast-NeoForge-1.6.11+1.21.1.jar
- FOUND IN LOG | immersive_horse_riding-1.21.1-NeoForge-1.1.0.jar
- FOUND IN LOG | immersiveoverlays-1.7.5+1.21.1-neoforge.jar
- FOUND IN LOG | InventoryParticles-3.2.0+1.21.1+neoforge.jar
- FOUND IN LOG | iris-neoforge-1.8.14-beta.1+mc1.21.1.jar
- SKIPPED | IrisExtension-fabric-1.0.2-mc1.21.1.jar
- FOUND IN LOG | item_descriptions-2.8.0+1.21.1-neoforge.jar
- FOUND IN LOG | jei-1.21.1-neoforge-19.44.0.401.jar
- FOUND IN LOG | jewelry-neoforge-2.3.3+1.21.1.jar
- FOUND IN LOG | Kaleidoscope Texture Expansion-2.8.0-1.21.1.jar
- FOUND IN LOG | kaleidoscope_chinesefood-1.2.0-neoforge+1.21.1.jar
- FOUND IN LOG | kaleidoscope_compat-2.9.7-neoforge+mc1.21.1-Patch.2.jar
- FOUND IN LOG | kaleidoscope_contraption-1.0.4.jar
- FOUND IN LOG | kaleidoscope_end-1.0.14-neoforge+mc1.21.1.jar
- FOUND IN LOG | kaleidoscope_nether-1.1.2-neoforge+mc1.21.1.jar
- FOUND IN LOG | kaleidoscope_world_liquor-1.1.12-neoforge+1.21.1.jar
- FOUND IN LOG | kaleidoscopecookery-1.6.0-neoforge+mc1.21.1.jar
- FOUND IN LOG | kaleidoscopetavern-1.2.0-neoforge+mc1.21.1.jar
- FOUND IN LOG | knots_and_rings-1.4.0-neoforge+1.21.1.jar
- PRESENT, STATUS UNCONFIRMED | kotlinforforge-5.12.0-all.jar
- FOUND IN LOG | libjf-3.17.7+forge.jar
- FOUND IN LOG | lithium-neoforge-0.15.4+mc1.21.1.jar
- FOUND IN LOG | lithosphere-1.8-1.21.1-8-BETA.jar
- FOUND IN LOG | lithostitched-1.7.13-neoforge-21.1.jar
- FOUND IN LOG | lunchtimecookbook-neoforge-1.21.1-1.0.0.jar
- FOUND IN LOG | mcqoy-0.4.1+neo-1.21.jar
- FOUND IN LOG | mcw-holidays-1.1.2-mc1.21.1neoforge.jar
- FOUND IN LOG | midnightlib-neoforge-1.9.3+1.21.1.jar
- FOUND IN LOG | modernfix-neoforge-5.27.20+mc1.21.1.jar
- FOUND IN LOG | modonomicon-1.21.1-neoforge-1.123.1.jar
- FOUND IN LOG | modrecipebook-neoforge-2.3.0.jar
- FOUND IN LOG | moonlight-neoforge-1.21.1-3.3.0.jar
- FOUND IN LOG | moreculling-neoforge-1.21.1-1.0.4.jar
- FOUND IN LOG | moredelight-26.05.20a-1.21-neoforge.jar
- FOUND IN LOG | moredensityfunctions-neoforge-1.21.1-2.3.0.jar
- FOUND IN LOG | MossyLib-1.5.0+1.21.1+neoforge.jar
- FOUND IN LOG | MouseTweaks-neoforge-mc1.21-2.26.1.jar
- FOUND IN LOG | mru-1.0.33+1.21.1-neoforge.jar
- FOUND IN LOG | owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar
- FOUND IN LOG | packed_packs-neoforge-2.2.3+1.21.1.jar
- FOUND IN LOG | pandalib-neoforge-1.21.1-0.6.0.jar
- FOUND IN LOG | particle_core-0.3.3+1.21+neoforge.jar
- FOUND IN LOG | Patchouli-1.21.1-93-NEOFORGE.jar
- FOUND IN LOG | PickUpNotifier-v21.1.1-1.21.1-NeoForge.jar
- FOUND IN LOG | Placebo-1.21.1-9.9.2.jar
- FOUND IN LOG | Platform-neoforge-1.21.1-1.3.3.jar
- FOUND IN LOG | player-animation-lib-forge-2.0.4+1.21.1.jar
- FOUND IN LOG | polytone-1.21-3.11.1-neoforge.jar
- FOUND IN LOG | ponderforkc-1.0.0.jar
- FOUND IN LOG | PresenceFootsteps-1.21.1-1.12.0-beta.1-1.21NeoForge.jar
- FOUND IN LOG | prickle-neoforge-1.21.1-21.1.11.jar
- FOUND IN LOG | PuzzlesLib-v21.1.56-mc1.21.1-NeoForge.jar
- FOUND IN LOG | railways-0.2.1+neoforge-mc1.21.1.jar
- FOUND IN LOG | ranged_weapon_api-neoforge-2.3.3+1.21.1.jar
- DISABLED | reeses-sodium-options-neoforge-1.8.3+mc1.21.4.jar.disabled
- FOUND IN LOG | resourcefullib-neoforge-1.21-3.0.12.jar
- FOUND IN LOG | respackopts-4.14.0+1.21.1.forge.4.jar
- FOUND IN LOG | RespawningAnimals-v21.1.2-1.21.1-NeoForge.jar
- FOUND IN LOG | ritchiesprojectilelib-2.1.2+mc.1.21.1-neoforge.jar
- FOUND IN LOG | rogues-neoforge-3.1.3+1.21.1.jar
- FOUND IN LOG | runes-neoforge-1.3.1+1.21.1.jar
- FOUND IN LOG | sable-neoforge-1.21.1-2.0.3.jar
- FOUND IN LOG | Searchables-neoforge-1.21.1-1.0.2.jar
- FOUND IN LOG | SereneShrubbery-NeoForge-1.21.1-v2.4.0.jar
- FOUND IN LOG | serverfixtweaks-1.0.0.jar
- FOUND IN LOG | ShoulderSurfing-NeoForge-1.21.1-5.3.1.jar
- FOUND IN LOG | showthelyrics-2.1.4-1.21.1-neoforge.jar
- FOUND IN LOG | slabbed-0.6.13-alpha+1.21.1-neoforge.jar
- FOUND IN LOG | sliceanddice-neoforge-4.3.2.jar
- FOUND IN LOG | smooth_steps-neoforge-1.1.0.jar
- FOUND IN LOG | smoothswapping-0.9.3.2-1.21.1-neoforge.jar
- DISABLED | smooththirdpersoncamera-26.05.28-mc1.21.1.jar.disabled
- PRESENT, STATUS UNCONFIRMED | sodium-neoforge-0.8.12+mc1.21.1.jar
- FOUND IN LOG | sol_valheim_reforged-1.1.7-neoforge-1.21.1.jar
- FOUND IN LOG | sootychimneys-neoforge-1.3.5.jar
- FOUND IN LOG | sounds-2.4.22+lts+1.21.1-neoforge.jar
- FOUND IN LOG | soundsbegone-neoforge-1.5.2+mc1.21.jar
- FOUND IN LOG | spell_engine-neoforge-1.10.9+1.21.1.jar
- FOUND IN LOG | spell_power-neoforge-1.6.0+1.21.1.jar
- DISABLED | SSRDFV-0.4-1.21.1.jar.disabled
- FOUND IN LOG | starcatcher-3.0.6-NEOFORGE-1.21.1.jar
- FOUND IN LOG | starcatcher_delight-3.0.1-NEOFORGE-1.21.1.jar
- FOUND IN LOG | still-life-b1.0[UNOFFICIAL-BACKPORT-1.21.1].jar
- FOUND IN LOG | StonecuttingUpgrade-v21.1.0-mc1.21.1-NeoForge.jar
- FOUND IN LOG | StreamsReflowing-1.21.1-neoforge-2.12.6.jar
- FOUND IN LOG | structure_pool_api-neoforge-1.2.1+1.21.1.jar
- FOUND IN LOG | structurify-neoforge-2.0.33+mc1.21.1.jar
- FOUND IN LOG | t_and_t-fabric-neoforge-1.13.11.jar
- FOUND IN LOG | TerraBlender-neoforge-1.21.1-4.1.0.8.jar
- FOUND IN LOG | terrain_slabs-neoforge-3.1.2.jar
- FOUND IN LOG | trmt-0.5.1-1.21.1-neoforge.jar
- FOUND IN LOG | vanilla_timber-2.1.5-1.21.1-neoforge.jar
- FOUND IN LOG | VanillaBackport-neoforge-1.21.1-1.1.7.10.jar
- FOUND IN LOG | vb-compat-2.1-1.21.1.jar
- FOUND IN LOG | Voxy World Gen V2-neoforge-1.21.1-2.4.2.jar
- SKIPPED | voxy-0.2.15-beta.jar
- DISABLED | wakes-1.21.1-NeoForge-1.4.0.jar.disabled
- FOUND IN LOG | Waves-1.21.x-1.6.jar
- FOUND IN LOG | weatherglass-0.6.0-1.21.1-neoforge.jar
- FOUND IN LOG | wizards-neoforge-3.1.3+1.21.1.jar
- FOUND IN LOG | yet_another_config_lib_v3-3.8.2+1.21.1-neoforge.jar
- FOUND IN LOG | youkaisfeasts-1.1.0.jar

## Food-related recipe output registry IDs

Generated from food-related recipe JSON inside the installed jars, including recipe data bundled in compatibility packs. The results include prepared ingredients, dishes, and some stations or utility outputs. This is an item-output index, not a claim that every output is edible or that every modded food has a standalone recipe. LunchTime Cookbook and the live registry remain the in-game authorities.

### `crabbersdelight-1.21.1-1.2.6.jar` (12 distinct output IDs from 58 matching recipe files)

- `crabbersdelight:bisque`, `crabbersdelight:clam_bake`, `crabbersdelight:clam_chowder`, `crabbersdelight:coconut_pudding`, `crabbersdelight:cooked_clawster`, `crabbersdelight:cooked_crab`, `crabbersdelight:cooked_shrimp`, `crabbersdelight:crab_cakes`
- `crabbersdelight:jar_of_pickles`, `crabbersdelight:seafood_gumbo`, `crabbersdelight:shrimp_fried_rice`, `crabbersdelight:stuffed_nautilus_shell`

### `culturaldelights-0.17.8.jar` (7 distinct output IDs from 22 matching recipe files)

- `culturaldelights:creamed_corn`, `culturaldelights:eggplant_parmesan_block`, `culturaldelights:elote`, `culturaldelights:pickle`, `culturaldelights:poached_eggplants`, `culturaldelights:spicy_curry`, `farmersdelight:fried_rice`

### `FarmersDelight-1.21.1-1.3.4.jar` (33 distinct output IDs from 106 matching recipe files)

- `farmersdelight:apple_cider`, `farmersdelight:baked_cod_stew`, `farmersdelight:beef_stew`, `farmersdelight:bone_broth`, `farmersdelight:cabbage_rolls`, `farmersdelight:chicken_soup`, `farmersdelight:cooked_rice`, `farmersdelight:cooking_pot`
- `farmersdelight:cutting_board`, `farmersdelight:dog_food`, `farmersdelight:dumplings`, `farmersdelight:fish_stew`, `farmersdelight:fried_rice`, `farmersdelight:glow_berry_custard`, `farmersdelight:hot_cocoa`, `farmersdelight:mushroom_rice`
- `farmersdelight:noodle_soup`, `farmersdelight:onion_soup`, `farmersdelight:pasta_with_meatballs`, `farmersdelight:pasta_with_mutton_chop`, `farmersdelight:potato_crate`, `farmersdelight:pumpkin_soup`, `farmersdelight:ratatouille`, `farmersdelight:squid_ink_pasta`
- `farmersdelight:stove`, `farmersdelight:stuffed_pumpkin_block`, `farmersdelight:tomato_sauce`, `farmersdelight:vegetable_noodles`, `farmersdelight:vegetable_soup`, `minecraft:beetroot_soup`, `minecraft:mushroom_stew`, `minecraft:potato`
- `minecraft:rabbit_stew`

### `Kaleidoscope Texture Expansion-2.8.0-1.21.1.jar` (159 distinct output IDs from 176 matching recipe files)

- `brewinandchewin:apple_jelly`, `brewinandchewin:cheesy_pasta`, `brewinandchewin:creamy_onion_soup`, `brewinandchewin:fiery_fondue_pot`, `brewinandchewin:flaxen_cheese_wedge`, `brewinandchewin:glow_berry_marmalade`, `brewinandchewin:horror_lasagna`, `brewinandchewin:pizza_slice`
- `brewinandchewin:quiche_slice`, `brewinandchewin:scarlet_cheese_wedge`, `brewinandchewin:sweet_berry_jam`, `brewinandchewin:vegetable_omelet`, `casualnessdelight:beef_noodles`, `casualnessdelight:bobo_chicken`, `casualnessdelight:capsicum_sauce`, `casualnessdelight:paper_wrapped_fish`
- `casualnessdelight:potato_slice`, `casualnessdelight:spicy_strips`, `casualnessdelight:sweet_rice`, `crabbersdelight:bisque`, `crabbersdelight:clam_chowder`, `crabbersdelight:coconut_halve`, `crabbersdelight:coconut_pudding`, `crabbersdelight:cooked_clam_meat`
- `crabbersdelight:cooked_frog_leg`, `crabbersdelight:cooked_glow_squid_tentacles`, `crabbersdelight:cooked_pufferfish_slice`, `crabbersdelight:cooked_squid_tentacles`, `crabbersdelight:cooked_tropical_fish_slice`, `crabbersdelight:crab_legs`, `crabbersdelight:seafood_gumbo`, `crabbersdelight:shrimp_fried_rice`
- `crabbersdelight:stuffed_nautilus_shell`, `farmersdelight:apple_cider`, `farmersdelight:apple_pie_slice`, `farmersdelight:bacon_and_eggs`, `farmersdelight:bacon_sandwich`, `farmersdelight:baked_cod_stew`, `farmersdelight:beef_patty`, `farmersdelight:beef_stew`
- `farmersdelight:bone_broth`, `farmersdelight:cabbage_leaf`, `farmersdelight:cake_slice`, `farmersdelight:chicken_sandwich`, `farmersdelight:chicken_soup`, `farmersdelight:chocolate_pie_slice`, `farmersdelight:cooked_bacon`, `farmersdelight:cooked_chicken_cuts`
- `farmersdelight:cooked_cod_slice`, `farmersdelight:cooked_mutton_chops`, `farmersdelight:cooked_salmon_slice`, `farmersdelight:fish_stew`, `farmersdelight:fried_rice`, `farmersdelight:glow_berry_custard`, `farmersdelight:grilled_salmon`, `farmersdelight:hamburger`
- `farmersdelight:hot_cocoa`, `farmersdelight:kelp_roll_slice`, `farmersdelight:mushroom_rice`, `farmersdelight:mutton_wrap`, `farmersdelight:noodle_soup`, `farmersdelight:pasta_with_meatballs`, `farmersdelight:pasta_with_mutton_chop`, `farmersdelight:pumpkin_slice`
- `farmersdelight:pumpkin_soup`, `farmersdelight:ratatouille`, `farmersdelight:roasted_mutton_chops`, `farmersdelight:shepherds_pie_block`, `farmersdelight:smoked_ham`, `farmersdelight:squid_ink_pasta`, `farmersdelight:steak_and_potatoes`, `farmersdelight:stuffed_potato`
- `farmersdelight:stuffed_pumpkin_block`, `farmersdelight:sweet_berry_cheesecake_slice`, `farmersdelight:tomato_sauce`, `farmersdelight:vegetable_noodles`, `farmersdelight:vegetable_soup`, `kaleidoscope_chinesefood:century_egg_congee`, `kaleidoscope_chinesefood:four_joy_meatballs`, `kaleidoscope_chinesefood:lamb_pilaf`
- `kaleidoscope_chinesefood:maocai`, `kaleidoscope_chinesefood:seaweed_egg_drop_soup`, `kaleidoscope_chinesefood:sichuan_boiled_fish`, `kaleidoscope_chinesefood:sichuan_boiled_pork_slices`, `kaleidoscope_chinesefood:sichuan_wonton`, `kaleidoscope_chinesefood:wonton_noodles`, `kaleidoscope_chinesefood:yangrou_paomo`, `kaleidoscope_cookery:beef_meatball_soup`
- `kaleidoscope_cookery:beef_noodle`, `kaleidoscope_cookery:borscht`, `kaleidoscope_cookery:braised_beef_with_potatoes`, `kaleidoscope_cookery:brown_mushroom_pot_soup`, `kaleidoscope_cookery:buddha_jumps_over_the_wall`, `kaleidoscope_cookery:chicken_and_mushroom_stew`, `kaleidoscope_cookery:crimson_fungus_pot_soup`, `kaleidoscope_cookery:donkey_soup`
- `kaleidoscope_cookery:dough_drop_soup`, `kaleidoscope_cookery:dumpling`, `kaleidoscope_cookery:fearsome_thick_soup`, `kaleidoscope_cookery:four_joy_meatball_soup`, `kaleidoscope_cookery:hui_noodle`, `kaleidoscope_cookery:lamb_and_radish_soup`, `kaleidoscope_cookery:numbing_spicy_chicken`, `kaleidoscope_cookery:pork_bone_soup`
- `kaleidoscope_cookery:pufferfish_soup`, `kaleidoscope_cookery:red_mushroom_pot_soup`, `kaleidoscope_cookery:seafood_miso_soup`, `kaleidoscope_cookery:shengjian_mantou`, `kaleidoscope_cookery:spicy_blood_stew`, `kaleidoscope_cookery:tomato_beef_brisket_soup`, `kaleidoscope_cookery:udon_noodle`, `kaleidoscope_cookery:warped_fungus_pot_soup`
- `kaleidoscope_end:chorus_flower_tea`, `kaleidoscope_end:dark_dragon_egg_stew`, `kaleidoscope_end:dragon_breath_chorus_soup`, `kaleidoscope_end:dragon_egg_custard`, `kaleidoscope_end:mint_noodle_soup`, `kaleidoscope_end:shulker_shell_stew`, `kaleidoscope_end:void_conch_noodle_soup`, `kaleidoscope_nether:blaze_soup`
- `kaleidoscope_nether:chongqing_noodles`, `kaleidoscope_nether:forgetfulness_soup`, `kaleidoscope_nether:glowing_soup`, `kaleidoscope_nether:luosifen`, `kaleidoscope_nether:magma_cream_soup`, `kaleidoscope_nether:nether_reed_stew`, `kaleidoscope_nether:poisonous_soup`, `kaleidoscope_nether:sauerkraut_fish`
- `kaleidoscope_nether:soul_soup`, `kaleidoscope_nether:spicy_hoglin_ramen`, `kaleidoscope_nether:star_stew`, `kaleidoscope_nether:wither_bone_soup`, `minecraft:melon_slice`, `rusticdelight:batter`, `rusticdelight:bell_pepper_pasta`, `rusticdelight:cherry_blossom_cheesecake_slice`
- `rusticdelight:chocolate_coffee`, `rusticdelight:coffee`, `rusticdelight:coffee_braised_beef`, `rusticdelight:cooked_calamari`, `rusticdelight:cooked_calamari_slice`, `rusticdelight:dark_coffee`, `rusticdelight:honey_coffee`, `rusticdelight:milk_coffee`
- `rusticdelight:stuffed_bell_pepper_green`, `rusticdelight:stuffed_bell_pepper_red`, `rusticdelight:stuffed_bell_pepper_yellow`, `rusticdelight:syrup`, `rusticdelight:syrup_cheesecake_slice`, `rusticdelight:syrup_coffee`, `trailandtales_delight:ancient_coffee`, `trailandtales_delight:cheese_slice`
- `trailandtales_delight:cherry_cake_slice`, `trailandtales_delight:cherry_cheese_pie_slice`, `trailandtales_delight:cherry_petal_tea`, `trailandtales_delight:curd_block`, `trailandtales_delight:pitcher_plant_tea`, `trailandtales_delight:stuffed_sniffer_egg_block`, `trailandtales_delight:torchflower_tea`

### `kaleidoscope_chinesefood-1.2.0-neoforge+1.21.1.jar` (32 distinct output IDs from 35 matching recipe files)

- `kaleidoscope_chinesefood:beef_with_scrambled_eggs`, `kaleidoscope_chinesefood:big_plate_chicken`, `kaleidoscope_chinesefood:big_plate_chicken_noodles`, `kaleidoscope_chinesefood:century_egg_congee`, `kaleidoscope_chinesefood:douzhi`, `kaleidoscope_chinesefood:dry_pot_chicken`, `kaleidoscope_chinesefood:dry_pot_potatoes`, `kaleidoscope_chinesefood:dry_pot_spare_ribs`
- `kaleidoscope_chinesefood:four_joy_meatballs`, `kaleidoscope_chinesefood:lamb_pilaf`, `kaleidoscope_chinesefood:maocai`, `kaleidoscope_chinesefood:mooncake`, `kaleidoscope_chinesefood:pork_chili_noodles`, `kaleidoscope_chinesefood:pumpkin_porridge`, `kaleidoscope_chinesefood:red_rice_roll`, `kaleidoscope_chinesefood:sauerkraut_beef_noodles`
- `kaleidoscope_chinesefood:seaweed_egg_drop_soup`, `kaleidoscope_chinesefood:sichuan_boiled_fish`, `kaleidoscope_chinesefood:sichuan_boiled_pork_slices`, `kaleidoscope_chinesefood:sichuan_wonton`, `kaleidoscope_chinesefood:stir_fried_three_fresh_vegetables`, `kaleidoscope_chinesefood:stir_fried_yellow_beef`, `kaleidoscope_chinesefood:stuffed_eggplant`, `kaleidoscope_chinesefood:tomato_egg_drop_soup`
- `kaleidoscope_chinesefood:tomato_egg_noodles`, `kaleidoscope_chinesefood:twice_cooked_pork`, `kaleidoscope_chinesefood:wonton_noodles`, `kaleidoscope_chinesefood:yangrou_paomo`, `kaleidoscope_chinesefood:yangzhou_fried_rice`, `kaleidoscope_chinesefood:yellow_croaker_soup`, `kaleidoscope_chinesefood:yellow_croaker_tofu_soup`, `kaleidoscope_cookery:sashimi`

### `kaleidoscope_compat-2.9.7-neoforge+mc1.21.1-Patch.2.jar` (47 distinct output IDs from 62 matching recipe files)

- `candlelight:chicken_alfredo`, `candlelight:chicken_teriyaki`, `candlelight:chicken_with_vegetables`, `corn_delight:caramel_popcorn`, `corn_delight:classic_corn_dog`, `corn_delight:corn_dog`, `corn_delight:corn_soup`, `corn_delight:cornbread_stuffing`
- `corn_delight:creamed_corn`, `corn_delight:creamy_corn_drink`, `corn_delight:nachos_block`, `corn_delight:popcorn`, `corn_delight:tortilla`, `farm_and_charm:roasted_chicken`, `farmersdelight:'farmersdelight:mutton_chops'`, `farmersdelight:apple_pie_slice`
- `farmersdelight:bacon_and_eggs`, `farmersdelight:beef_patty`, `farmersdelight:cabbage_leaf`, `farmersdelight:cake_slice`, `farmersdelight:chocolate_pie_slice`, `farmersdelight:cooked_bacon`, `farmersdelight:cooked_chicken_cuts`, `farmersdelight:cooked_cod_slice`
- `farmersdelight:cooked_salmon_slice`, `farmersdelight:dumplings`, `farmersdelight:fried_rice`, `farmersdelight:kelp_roll_slice`, `farmersdelight:pumpkin_slice`, `farmersdelight:pumpkin_soup`, `farmersdelight:sweet_berry_cheesecake_slice`, `minecraft:barrier`
- `minecraft:bread`, `minecraft:melon_slice`, `pineapple_delight:pineapple_cake_slice`, `pineapple_delight:pineapple_fried_rice`, `pineapple_delight:pineapple_ice_cream`, `pineapple_delight:pineapple_milk_shake`, `pineapple_delight:pineapple_pie_side`, `trailandtales_delight:ancient_coffee`
- `trailandtales_delight:cheese_slice`, `trailandtales_delight:cherry_cake_slice`, `trailandtales_delight:cherry_cheese_pie_slice`, `trailandtales_delight:cherry_petal`, `trailandtales_delight:cherry_petal_tea`, `trailandtales_delight:pitcher_plant_tea`, `trailandtales_delight:torchflower_tea`

### `kaleidoscope_end-1.0.14-neoforge+mc1.21.1.jar` (26 distinct output IDs from 30 matching recipe files)

- `kaleidoscope_end:chorus_flower_soup`, `kaleidoscope_end:chorus_pasta`, `kaleidoscope_end:chorus_seed`, `kaleidoscope_end:cooked_ender_dragon_meat`, `kaleidoscope_end:dark_dragon_egg_stew`, `kaleidoscope_end:dark_dragon_steak`, `kaleidoscope_end:dragon_breath_chorus_soup`, `kaleidoscope_end:dragon_breath_mixed_stew`
- `kaleidoscope_end:dragon_egg_custard`, `kaleidoscope_end:dragon_head_with_sauce`, `kaleidoscope_end:dragon_souffle`, `kaleidoscope_end:end_caterpillar_sashimi`, `kaleidoscope_end:end_salad`, `kaleidoscope_end:fried_dragon_egg`, `kaleidoscope_end:mint_noodle_soup`, `kaleidoscope_end:mint_sauce_shulker_meat`
- `kaleidoscope_end:mint_sauce_shulker_meat_rice_bowl`, `kaleidoscope_end:optic_nerve_sweet_and_sour_pork`, `kaleidoscope_end:roasted_endermite_meat`, `kaleidoscope_end:shulker_shell_stew`, `kaleidoscope_end:stir_fried_endermite_meat`, `kaleidoscope_end:stir_fried_endermite_meat_rice_bowl`, `kaleidoscope_end:stuffed_shulker`, `kaleidoscope_end:stuffed_void_conch`
- `kaleidoscope_end:void_conch_noodle_soup`, `kaleidoscope_end:void_mutton_steak`

### `kaleidoscope_nether-1.1.2-neoforge+mc1.21.1.jar` (80 distinct output IDs from 113 matching recipe files)

- `artifacts:eternal_steak`, `betternether:stalagnate_bowl_apple`, `betternether:stalagnate_bowl_mushroom`, `betternether:stalagnate_bowl_wart`, `kaleidoscope_cookery:oil`, `kaleidoscope_nether:black_apple_salad`, `kaleidoscope_nether:blaze_soup`, `kaleidoscope_nether:blazing_kabob`
- `kaleidoscope_nether:braised_lion_head`, `kaleidoscope_nether:braised_pork_rice`, `kaleidoscope_nether:braised_strider`, `kaleidoscope_nether:caramel_nether_caterpillar`, `kaleidoscope_nether:caramel_nether_caterpillar_rice`, `kaleidoscope_nether:chongqing_noodles`, `kaleidoscope_nether:cooked_piglin_meat`, `kaleidoscope_nether:cooked_strider_meat`
- `kaleidoscope_nether:corn_carrot_pork_rib_soup`, `kaleidoscope_nether:couples_lung_slice`, `kaleidoscope_nether:crimson_kabob`, `kaleidoscope_nether:crimson_magma_stew`, `kaleidoscope_nether:crimson_salad`, `kaleidoscope_nether:everlasting_flame_steak`, `kaleidoscope_nether:forgetfulness_soup`, `kaleidoscope_nether:fruit_platter`
- `kaleidoscope_nether:garlic_oysters`, `kaleidoscope_nether:ghast_kabob`, `kaleidoscope_nether:ghast_pasta`, `kaleidoscope_nether:ghast_pudding`, `kaleidoscope_nether:giant_beast_croissant`, `kaleidoscope_nether:gilded_barbaric_roast`, `kaleidoscope_nether:glowing_kabob`, `kaleidoscope_nether:glowing_pudding`
- `kaleidoscope_nether:glowing_salad`, `kaleidoscope_nether:glowing_soup`, `kaleidoscope_nether:golden_kabob`, `kaleidoscope_nether:golden_roast`, `kaleidoscope_nether:ham_slice`, `kaleidoscope_nether:ham_yogurt`, `kaleidoscope_nether:hoglin_tusk_braised_meat`, `kaleidoscope_nether:lava_jelly`
- `kaleidoscope_nether:lava_roasted_chicken`, `kaleidoscope_nether:luosifen`, `kaleidoscope_nether:magma_cream_pudding`, `kaleidoscope_nether:magma_cream_soup`, `kaleidoscope_nether:magma_cream_stir_fry`, `kaleidoscope_nether:magma_cream_stir_fry_rice`, `kaleidoscope_nether:magma_sweet_and_sour_pork`, `kaleidoscope_nether:mapo_tofu`
- `kaleidoscope_nether:mapo_tofu_rice`, `kaleidoscope_nether:nether_caterpillar_sashimi`, `kaleidoscope_nether:nether_fries_platter`, `kaleidoscope_nether:nether_reed_stew`, `kaleidoscope_nether:pepper_pork_belly_chicken_soup`, `kaleidoscope_nether:poisonous_ghast_roast`, `kaleidoscope_nether:poisonous_soup`, `kaleidoscope_nether:roasted_ghast_tentacle`
- `kaleidoscope_nether:roasted_ham`, `kaleidoscope_nether:roujiamo`, `kaleidoscope_nether:ruby_steak`, `kaleidoscope_nether:sauerkraut_fish`, `kaleidoscope_nether:soul_glazed_roast`, `kaleidoscope_nether:soul_lamb_chop`, `kaleidoscope_nether:soul_pepper_stir_fry`, `kaleidoscope_nether:soul_return_rice`
- `kaleidoscope_nether:soul_soup`, `kaleidoscope_nether:soul_stir_fry_meat`, `kaleidoscope_nether:soul_stir_fry_meat_rice`, `kaleidoscope_nether:soul_strider_kabob`, `kaleidoscope_nether:spicy_hoglin_ramen`, `kaleidoscope_nether:spicy_pot`, `kaleidoscope_nether:spicy_pot_rice`, `kaleidoscope_nether:star_ghast_pasta`
- `kaleidoscope_nether:star_stew`, `kaleidoscope_nether:star_stew_meat`, `kaleidoscope_nether:strider_nether_wart_stew`, `kaleidoscope_nether:strider_shell_stir_fry`, `kaleidoscope_nether:warped_hoglin_tenderloin_stew`, `kaleidoscope_nether:warped_kabob`, `kaleidoscope_nether:warped_salad`, `kaleidoscope_nether:wither_bone_soup`

### `kaleidoscopecookery-1.6.0-neoforge+mc1.21.1.jar` (88 distinct output IDs from 297 matching recipe files)

- `kaleidoscope_cookery:beef_meatball_soup`, `kaleidoscope_cookery:beef_noodle`, `kaleidoscope_cookery:blaze_lamb_chop`, `kaleidoscope_cookery:borscht`, `kaleidoscope_cookery:braised_beef`, `kaleidoscope_cookery:braised_beef_with_potatoes`, `kaleidoscope_cookery:braised_pork_ribs`, `kaleidoscope_cookery:brown_mushroom_pot_soup`
- `kaleidoscope_cookery:buddha_jumps_over_the_wall`, `kaleidoscope_cookery:candied_potato`, `kaleidoscope_cookery:chicken_and_mushroom_stew`, `kaleidoscope_cookery:chopping_board`, `kaleidoscope_cookery:chorus_fried_egg`, `kaleidoscope_cookery:clay_pot_milk_tea`, `kaleidoscope_cookery:cooked_cow_offal`, `kaleidoscope_cookery:cooked_cut_small_meats`
- `kaleidoscope_cookery:cooked_lamb_chops`, `kaleidoscope_cookery:cooked_meatball`, `kaleidoscope_cookery:cooked_pork_belly`, `kaleidoscope_cookery:cooked_rice`, `kaleidoscope_cookery:crimson_fungus_pot_soup`, `kaleidoscope_cookery:crystal_lamb_chop`, `kaleidoscope_cookery:dongpo_pork`, `kaleidoscope_cookery:donkey_burger`
- `kaleidoscope_cookery:dough_drop_soup`, `kaleidoscope_cookery:dried_tea_leaves`, `kaleidoscope_cookery:dumpling`, `kaleidoscope_cookery:egg_fried_rice`, `kaleidoscope_cookery:fearsome_thick_soup`, `kaleidoscope_cookery:fish_flavored_shredded_pork`, `kaleidoscope_cookery:fondant_pie`, `kaleidoscope_cookery:fondant_spider_eye`
- `kaleidoscope_cookery:four_joy_meatball_soup`, `kaleidoscope_cookery:fried_caterpillar`, `kaleidoscope_cookery:fried_egg`, `kaleidoscope_cookery:fried_spring_roll`, `kaleidoscope_cookery:frost_lamb_chop`, `kaleidoscope_cookery:hot_dry_noodles`, `kaleidoscope_cookery:hui_noodle`, `kaleidoscope_cookery:laba_congee`
- `kaleidoscope_cookery:lamb_and_radish_soup`, `kaleidoscope_cookery:meat_pie`, `kaleidoscope_cookery:numbing_spicy_chicken`, `kaleidoscope_cookery:oil_splashed_fish`, `kaleidoscope_cookery:pan_seared_knight_steak`, `kaleidoscope_cookery:pork_bone_soup`, `kaleidoscope_cookery:pot`, `kaleidoscope_cookery:pufferfish_soup`
- `kaleidoscope_cookery:raw_cow_offal`, `kaleidoscope_cookery:raw_cut_small_meats`, `kaleidoscope_cookery:raw_lamb_chops`, `kaleidoscope_cookery:raw_noodles`, `kaleidoscope_cookery:raw_pork_belly`, `kaleidoscope_cookery:red_mushroom_pot_soup`, `kaleidoscope_cookery:sashimi`, `kaleidoscope_cookery:scramble_egg_with_tomatoes`
- `kaleidoscope_cookery:seafood_miso_soup`, `kaleidoscope_cookery:shengjian_mantou`, `kaleidoscope_cookery:slime_ball_meal`, `kaleidoscope_cookery:spicy_blood_stew`, `kaleidoscope_cookery:spicy_chicken`, `kaleidoscope_cookery:spicy_rabbit_head`, `kaleidoscope_cookery:stargazy_pie`, `kaleidoscope_cookery:sticky_candy`
- `kaleidoscope_cookery:sticky_rice_cake`, `kaleidoscope_cookery:stir_fried_pork_with_peppers`, `kaleidoscope_cookery:stockpot`, `kaleidoscope_cookery:stockpot_lid`, `kaleidoscope_cookery:stove`, `kaleidoscope_cookery:stuffed_tiger_skin_pepper`, `kaleidoscope_cookery:sweet_and_sour_ender_pearls`, `kaleidoscope_cookery:sweet_and_sour_pork`
- `kaleidoscope_cookery:tea_egg`, `kaleidoscope_cookery:udon_noodle`, `kaleidoscope_cookery:warped_fungus_pot_soup`, `kaleidoscope_cookery:wild_mushroom_rabbit_soup`, `kaleidoscope_cookery:zongzi`, `minecraft:baked_potato`, `minecraft:bone`, `minecraft:cooked_beef`
- `minecraft:cooked_chicken`, `minecraft:cooked_cod`, `minecraft:cooked_mutton`, `minecraft:cooked_porkchop`, `minecraft:cooked_rabbit`, `minecraft:cooked_salmon`, `minecraft:dried_kelp`, `minecraft:popped_chorus_fruit`

### `moredelight-26.05.20a-1.21-neoforge.jar` (12 distinct output IDs from 17 matching recipe files)

- `moredelight:carrot_soup`, `moredelight:cooked_rice_with_beef`, `moredelight:cooked_rice_with_chicken_cuts`, `moredelight:cooked_rice_with_porkchop`, `moredelight:creamy_pasta_with_chicken_cuts`, `moredelight:creamy_pasta_with_ham`, `moredelight:diced_potatoes_with_beef`, `moredelight:diced_potatoes_with_chicken_cuts`
- `moredelight:diced_potatoes_with_egg_and_tomato`, `moredelight:diced_potatoes_with_porkchop`, `moredelight:mashed_potatoes`, `moredelight:potato_salad`

### `starcatcher_delight-3.0.1-NEOFORGE-1.21.1.jar` (15 distinct output IDs from 15 matching recipe files)

- `starcatcher_delight:blossom_toast`, `starcatcher_delight:cactifish_stew`, `starcatcher_delight:chocolate_taiyaki`, `starcatcher_delight:glow_berry_taiyaki`, `starcatcher_delight:grilled_shroomfish`, `starcatcher_delight:honey_taiyaki`, `starcatcher_delight:magma_fish_balls`, `starcatcher_delight:pumpkin_taiyaki`
- `starcatcher_delight:sludge_stew`, `starcatcher_delight:spore_nigiri`, `starcatcher_delight:steamed_redscaled_tuna`, `starcatcher_delight:suspicious_taiyaki`, `starcatcher_delight:sweet_berry_taiyaki`, `starcatcher_delight:watermelon_taiyaki`, `starcatcher_delight:weather_soup`

### `youkaisfeasts-1.1.0.jar` (45 distinct output IDs from 48 matching recipe files)

- `youkaisfeasts:avgolemono`, `youkaisfeasts:bamboo_mizuyokan`, `youkaisfeasts:blazing_red_curry`, `youkaisfeasts:bowl_of_cream`, `youkaisfeasts:butter`, `youkaisfeasts:candy_apple`, `youkaisfeasts:chest_of_heart_throbbing_surprise`, `youkaisfeasts:cumberland_loin`
- `youkaisfeasts:dried_fish`, `youkaisfeasts:fermentation_tank`, `youkaisfeasts:grilled_eel_over_rice`, `youkaisfeasts:honey_glazed_cucumber`, `youkaisfeasts:imitation_crab`, `youkaisfeasts:kabayaki`, `youkaisfeasts:lamprey_skewer`, `youkaisfeasts:lions_head`
- `youkaisfeasts:longevity_noodles`, `youkaisfeasts:mapo_tofu`, `youkaisfeasts:matcha_mochi`, `youkaisfeasts:mayonnaise_bottle`, `youkaisfeasts:mitarashi_dango`, `youkaisfeasts:mochi`, `youkaisfeasts:onigili`, `youkaisfeasts:pastitsio`
- `youkaisfeasts:peach_tapioca`, `youkaisfeasts:poor_god_soup`, `youkaisfeasts:pork_rice_ball`, `youkaisfeasts:sakura_mochi`, `youkaisfeasts:sauce_grilled_fish`, `youkaisfeasts:sekibankiyaki`, `youkaisfeasts:senbei`, `youkaisfeasts:seven_colored_yokan`
- `youkaisfeasts:steamed_egg_in_bamboo`, `youkaisfeasts:stinky_tofu`, `youkaisfeasts:stockpot`, `youkaisfeasts:sweet_ormosia_mochi_mixed_boiled`, `youkaisfeasts:tamagoyaki`, `youkaisfeasts:tofu`, `youkaisfeasts:tofu_burger`, `youkaisfeasts:tomato_sauce_cod`
- `youkaisfeasts:tsukimi_dango`, `youkaisfeasts:tuscan_salmon`, `youkaisfeasts:udumbara_cake`, `youkaisfeasts:yakumo_inari`, `youkaisfeasts:yashouma_dango`

Combined distinct per-jar output count before cross-jar deduplication: 556.
