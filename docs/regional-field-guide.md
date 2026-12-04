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

Regional Diets 0.9.0 supports Spice of Life: Valheim Reforged **1.1.7**. The four labels near the HUD show the three native meals and the separate Exotic effect. Highlighted slots have earned a bonus. Food tooltips show local availability and distinguish staples and delicacies for the current Overworld cell. Existing meals retain the bonus earned when served even when you travel. The Field Guide and tooltip classifications also work with the standalone mod.

| Slot | Bonus | Qualification |
| --- | --- | --- |
| Delicacy | 20% more Valheim health and regeneration | One of the current surveyed cell's shortlisted delicacies |
| Staple | 15% longer Valheim food duration | One of the current cell's staples |
| Variety | 10% more Valheim regeneration | Local food from a family different from both of the last two foods that earned Variety |
| Exotic | 10% movement speed for six minutes | Use `/regionaldiet exotic` with an eligible food held in the main hand |

When Valheim accepts a normal meal, the addon prefers Delicacy, then Staple, then Variety when the corresponding slot is available. If no bonus slot can take it, the meal keeps normal Valheim placement and stats. A serving earns at most one bonus. A single-ingredient preparation follows its ingredient chain for Variety, so two recipes that turn the same egg into a fried egg share a family.

The Exotic command consumes one serving, can run with all three normal slots occupied, and grants the movement effect alone. It requires a verified source in the saved survey of another cell you visited. The current cell must be sufficiently surveyed (at least one quarter of its sample positions), with no known local route for that exact item. Ownership of a food does not establish where it came from. A quarter survey is the eligibility threshold, so later discoveries can change a future serving's qualification. Travel does not invalidate an effect already earned.

To test, hover a known staple and a delicacy in your inventory. Eat each with an open role slot and check the highlighted label. Rotate three different local food families through Variety, then try repeating one of the last two. For Exotic, hold a known food from a previously visited cell and run the command in a sufficiently surveyed cell where the pantry cannot supply it.
