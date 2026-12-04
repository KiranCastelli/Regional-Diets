package com.kirancastelli.regionaldiets;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

record GuideFishGroups(Map<ResourceLocation, ResourceLocation> itemGroups, Set<ResourceLocation> exactIngredients) {
    static GuideFishGroups load(Collection<DietCatalog> catalogs, DietIndex diet) {
        var tags = new TreeMap<ResourceLocation, ResourceLocation>();
        catalogs.forEach(catalog -> tags.putAll(catalog.gatherTags()));
        var itemGroups = new HashMap<ResourceLocation, ResourceLocation>();
        var overlaps = new HashSet<ResourceLocation>();
        tags.forEach((group, tag) -> BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, tag)).ifPresent(items -> {
            for (var item : items) {
                var id = item.unwrapKey().orElseThrow().location();
                if (itemGroups.putIfAbsent(id, group) != null) {
                    overlaps.add(id);
                }
            }
        }));
        // If a datapack puts an item in more than one rarity, keep its exact entry.
        overlaps.forEach(itemGroups::remove);
        return new GuideFishGroups(Map.copyOf(itemGroups), exactIngredients(diet.recipes()));
    }

    static Set<ResourceLocation> exactIngredients(List<DietIndex.Recipe> recipes) {
        var exact = new HashSet<ResourceLocation>();
        for (var recipe : recipes) {
            for (var slot : recipe.slots()) {
                if (slot.items().size() == 1) {
                    exact.add(slot.items().getFirst());
                }
            }
        }
        return Set.copyOf(exact);
    }

    List<Row> rows(DietAvailability menu) {
        var rows = new ArrayList<Row>();
        var grouped = new HashMap<ResourceLocation, List<ResourceLocation>>();
        var direct = DietCommands.entries(menu, entry -> entry.steps() == 0);
        for (var entry : direct) {
            var id = entry.item();
            if (exactIngredients.contains(id) || !itemGroups.containsKey(id)) {
                rows.add(new Row(id, null, List.of()));
                continue;
            }
            var group = itemGroups.get(id);
            var members = grouped.computeIfAbsent(group, ignored -> {
                var newMembers = new ArrayList<ResourceLocation>();
                rows.add(new Row(id, group, newMembers));
                return newMembers;
            });
            members.add(id);
        }
        return rows;
    }

    record Row(ResourceLocation icon, ResourceLocation group, List<ResourceLocation> members) {
        String key(boolean nearby) {
            return group == null ? icon.toString() : (nearby ? "#here/" : "#region/") + group;
        }
    }
}
