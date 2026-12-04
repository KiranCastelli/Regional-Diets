# Regional Diets 1.0

## Install or upgrade

1. Use Minecraft **1.21.1**, NeoForge **21.1.265**, and **Java 21**. Install `regional-diets-1.0.0.jar` in the modpack’s `mods` folder. On multiplayer, use the same release on the client and server.
2. For the documented Still Life profile, replace the previous Regional Diets compatibility ZIP with `regional-diets-compatibility-datapack-1.0.0.zip` in the world’s `datapacks` folder or the profile’s existing global datapack location. Keep a single active copy. Restart the world so NeoForge reapplies its biome modifiers. `/datapack list enabled` should show the ZIP alongside the mod’s built-in data.
3. Keep the existing `Still-Life_Animal-Garden_Compat_1.21.1_NeoForge.zip` enabled when using the Animal Garden overlay. The profile’s Structure Tags and Treeplacer Still Life packs belong to its terrain setup. Keep them if the profile already uses them. Regional Diets supplies its own ecology tags, spawn rules, crop rules, and ingredient catalog through the matching compatibility ZIP.
4. Open an existing Overworld or test world and run `/regionaldiet guide`. Existing region surveys, guide tabs, and meal history use the same save data. Managed spawn changes apply to future spawns. Wild crop placement applies in new chunks. Existing terrain does not need regeneration.

## Dependencies by feature

| Feature | Requirements |
| --- | --- |
| Fixed regions, survey, and Field Guide | Regional Diets JAR and the platform above. These features start with the mod’s built-in data. |
| Documented Still Life ecology, managed spawns, crop changes, regional food sources, and the guide’s fish grouping | Matching Regional Diets compatibility ZIP. It is authored for the Still Life profile. Installed mods supply the corresponding biomes, animals, items, and recipes. |
| Regional meal effects, meal slots, and Exotic | Spice of Life: Valheim Reforged **1.1.7**. The guide and food-source display are available without it. |
| Auto-hiding the regional meal HUD | AutoHUD is optional on the client. Integration was verified with **8.11**. |
| Starcaught fish grouping and specialty meals | Starcatcher **3.0.6** supplies the catches and rarity tags. Starcatcher Delight **3.0.1** supplies the specialty cooking recipes and uses Farmer’s Delight. Tide catches follow Starcatcher’s bundled compatibility data when Tide is installed and that pack is active. |
| Other profile-specific rules | Still Life, the relevant Animal Garden modules, Respawning Animals, Farmer’s Delight, Cultural Delights, Crabber’s Delight, Youkai’s Feasts, Kaleidoscope Cookery, and Kaleidoscope Chinese Food supply the content used by applicable rules. These are profile integrations. See the [documented profile inventory](REGIONAL_DIET_CODEX_REFERENCE.md). |

Regional Diets 1.0 does not require JEI or LunchTime Cookbook. The standalone JAR provides the survey and interface. The supplied profile ZIP supplies the ingredient catalog used by its regional menus.

## Checks in the installed profile

- Open the guide and visit a region with Starcatcher activity. Open one rarity entry, inspect a species, and return to the group. Verify a locally available specialty fish such as Redscaled Tuna has an individual entry. Its dish still requires the exact fish and all other local ingredients.
- With a qualifying Variety meal active, take damage. The native 60-tick cooldown in the documented profile should become 30 ticks. After it expires, the usual Valheim healing cadence applies. Check that the last two qualifying meals appear alongside Variety.
- With AutoHUD, hide and reveal the hotbar and check the regional meal panel. Use **V** to cycle a slot and check that the panel is revealed.
- Save and reopen the same cell. Check the survey, region name, and any home pin. For spawn or crop checks, use new terrain in a copy of the world and retain the profile’s packs.
