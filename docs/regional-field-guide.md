# Regional Field Guide

Craft the guide with a book and wheat. Right-click with it in the Overworld, use `/regionaldiet guide`, or find it in Creative under Tools & Utilities.

The guide opens on the current cell. Moving into another Overworld cell adds it to the region index automatically. Use the recent tabs or the index to reopen a previous cell. The detail panel lets you rename the selected region and pin one as home. Visits, names, and home are saved for each player. Surface observations still belong to the world and are shared by everyone. If the administrator changes the grid size or origin, the guide uses the visits for that grid.

**Gather here** covers the biome you are standing in. Select **Here** when more sources are available than the shortcut row can show. **Gather** covers all confirmed direct sources in the selected cell. **Prepare** includes cooking or growing a single ingredient, and **Cook** includes recipes that combine food ingredients. The stage in an icon tooltip counts gathering as stage one and adds a stage for each step on the longest local preparation chain. **Regional staples** uses the same ranking as `/regionaldiet status`.

Select an item to see its known habitats and acquisition methods or the cooking station and a valid set of local ingredient choices. Select a listed ingredient to follow its source. Use the arrows or scroll to browse several pages, Tab to focus controls, and Enter to select one. The survey page shows how many samples are known, the observed biomes, and the leading ecologies. The guide refreshes against the server while open and uses the same verified food catalogue and live recipes as the pantry commands.

## In-game checks

1. Open a new Overworld or a copy of an existing world. Use `/regionaldiet guide`, then craft and right-click the item. Both should open the current region.
2. In temperate rainforest, compare **Gather here** with **Gather**. If the survey includes a river, river sources may appear in **Gather**. Select cooked chicken and then its chicken ingredient to follow the local recipe back to its source.
3. Walk or teleport over a cell boundary and reopen the book. Check the current tab and region index. Name and pin the first cell, save, reopen, and check its saved name and pin.
4. Survey more of the same cell and check the counts and menu again. Recipes should only appear when all required food ingredients are available from the region.
5. On a profile that enables Starcatcher’s bundled Tide compatibility, run `/regionaldiet food_audit`. Tide catches expressed as plain item IDs should no longer trigger JSON casting warnings. A qualifying catch such as anchovy still needs a surveyed biome accepted by its loaded fishing rule.

## Survey map and regional delicacies

Open **Map** from a region tab. North is up and the frame is the fixed cell boundary. The map shows saved surface observations, including in archived regions. Blank areas have no sample. The marker appears when you are in the selected cell. Hover for the biome name and click a surveyed tile to see direct sources in its biome. Large cells use representative samples to fit the map; the underlying survey retains all observations.

**Delicacies** shows up to three prepared foods the surveyed cell can already supply. The shortlist favors complex recipes (at least three distinct local ingredients, or a multi-ingredient recipe with an extra preparation stage) and foods with scarce or specialist local routes. Scarcity is relative to the observations so far. The shortlist can change as you survey more habitat. Clicking its entries explains why they qualify.

## Regional meals with Valheim Reforged

Regional Diets 1.0 supports Spice of Life: Valheim Reforged **1.1.7**. The four HUD labels show the three native meals and the separate Exotic effect. Gold indicates an active bonus, and a pale outline marks the currently selected slot. Food tooltips show local availability and distinguish staples and delicacies for the current Overworld cell. With AutoHUD, the meal HUD follows the hotbar’s visibility and fade settings. Changing the selected slot or serving a meal reveals it.

Press **V** (rebind **Cycle meal slot** under **Regional Diets**) to cycle through available slots. Use the food normally to fill the selected slot. **Auto** picks the first available qualifying role in Delicacy, Staple, Variety order. An ordinary meal can fill an available normal slot and keep its usual Valheim stats. An occupied slot holding a different item stays occupied until Valheim clears it. Manual selection resets to Auto after a serving.

| Slot | Bonus | Qualification |
| --- | --- | --- |
| Delicacy | Local meals last 50% longer while active | One of the current surveyed cell's shortlisted delicacies |
| Staple | +12 Valheim regeneration points for each active local meal | One of the current cell's staples |
| Variety | 50% shorter wait for Valheim regeneration to resume after damage, rounded up to a whole tick | Local food from a family different from both of the last two foods that earned Variety |
| Exotic | 10% movement speed for six minutes | Select Exotic and use a qualifying main-hand food |

Delicacy and Staple apply to all active meals that were local when served, including meals already in a slot and foods served without a role bonus. They apply and expire with their source slot. Variety also helps when the other meals are imported. It shortens the delay when damage lands while a qualifying Variety meal is active. In the documented profile, the 60-tick delay becomes 30 ticks (3 seconds to 1.5 seconds). The healing rate follows Valheim and the other active meal bonuses. The icons beside Variety show the last two dishes that earned Variety, most recent first. Existing saves fill those icons as new dishes earn Variety. A single-ingredient preparation follows its ingredient chain for Variety, so two recipes that turn the same egg into a fried egg share a family. When upgrading an existing save, qualifying meals already marked in a role keep their roles and switch to the new bonuses. A meal already in an ordinary slot becomes eligible for the shared boosts upon its next serving from a local source.

Exotic consumes one serving and grants the movement effect alone, even with all three normal slots occupied. Hold an eligible main-hand food to include Exotic in the cycle. The current cell must be sufficiently surveyed (at least one quarter of its sample positions), with no known local route for that exact item. Food acquired through trades, chests, or other players can qualify. Later discoveries can change a future serving's qualification.

To test, eat a plain local food before a delicacy and a staple, then compare the local meal's timer and regeneration with imported food. Take damage with Variety active and check the shorter wait before the first healing tick. Serve two different Variety foods and check their icons. With AutoHUD installed, hide and reveal the hotbar and look for the matching behavior on the meal HUD. Press **V** while holding food and check the highlighted slot before serving. For Exotic, hold a traded or looted food in a sufficiently surveyed cell where the pantry cannot supply it, select **Exotic**, and right-click.

## Starcaught fish

The compatibility ZIP groups interchangeable catches in **Gather** and **Gather here** by Starcatcher’s loaded Common, Uncommon, Rare, Epic, and Legendary item tags. Select a group to see the fish you can catch and select a species to see its habitat and native conditions. Each row reflects the current biome or surveyed region. A fish required by an exact recipe slot has its own entry when its catch is locally available. Rarity and species remain exact in the recipe resolver, so an interchangeable catch can make the appropriate fillet and still cannot fill a species-specific slot.

The garden and fishing surveys use Overworld observations. Nether-only catches such as Magma Fish and Willish can still be obtained through Starcatcher’s native systems. Weather Soup still requires both specific bass. Their exclusion-only lake definitions are not confirmed by the surface survey, so the guide does not promise that catch. See [installation and 1.0 checks](release-1.0.md).
