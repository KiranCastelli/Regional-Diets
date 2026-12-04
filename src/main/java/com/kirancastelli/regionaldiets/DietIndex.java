package com.kirancastelli.regionaldiets;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.storage.loot.LootTable;

record DietIndex(List<Source> sources, List<Recipe> recipes, Set<ResourceLocation> foods, Set<ResourceLocation> intermediates, List<String> issues) {
    static DietIndex build(MinecraftServer server, Collection<DietCatalog> catalogs, RodSources.Result rods) {
        var scope = server.registryAccess();
        var biomes = scope.registryOrThrow(Registries.BIOME);
        var placed = scope.registryOrThrow(Registries.PLACED_FEATURE);
        var sources = new ArrayList<Source>();
        var recipes = new ArrayList<Recipe>();
        var foods = new HashSet<ResourceLocation>();
        var issues = new ArrayList<>(rods.warnings());
        var recipeSupport = new DietRecipeSupport(catalogs);
        var specialDishes = new HashSet<ResourceLocation>();
        var intermediates = new HashSet<ResourceLocation>();
        var registeredItems = BuiltInRegistries.ITEM;
        var seenSources = new HashSet<DietCatalog.Source>();
        var biomeList = biomes.holders().toList();
        var loot = server.reloadableRegistries();
        var lootOps = loot.get().createSerializationContext(JsonOps.INSTANCE);
        var lootItems = new HashMap<ResourceLocation, Set<ResourceLocation>>();
        for (var catalog : catalogs) {
            specialDishes.addAll(catalog.dishes());
            intermediates.addAll(catalog.intermediateItems());
            for (var rule : catalog.sources()) {
                if (!seenSources.add(rule)) {
                    issues.add(rule.item() + " has a duplicate source");
                    continue;
                }
                if (!registeredItems.containsKey(rule.item()) || rule.requires().stream().anyMatch(id -> !registeredItems.containsKey(id))) {
                    issues.add(rule.item() + " has an unavailable source item or prerequisite");
                    continue;
                }
                if (rule.lootTable().isPresent()) {
                    var tableId = rule.lootTable().get();
                    var items = lootItems.computeIfAbsent(tableId, id -> {
                        var table = loot.getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
                        var drops = new HashSet<ResourceLocation>();
                        if (table != LootTable.EMPTY) {
                            LootTable.DIRECT_CODEC.encodeStart(lootOps, table).result()
                                .ifPresent(value -> collectDrops(value, drops));
                        }
                        return Set.copyOf(drops);
                    });
                    if (!items.contains(rule.item())) {
                        issues.add(rule.item() + " is not a verified direct drop in the loaded table " + tableId);
                        continue;
                    }
                }
                var entityTypes = rule.method().usesSpawns()
                    ? rule.targets().stream().flatMap(id -> BuiltInRegistries.ENTITY_TYPE.getOptional(id).stream()).toList()
                    : List.<EntityType<?>>of();
                var features = rule.method().usesFeatures()
                    ? rule.targets().stream().flatMap(id -> placed.getHolder(ResourceKey.create(Registries.PLACED_FEATURE, id)).stream()).toList()
                    : List.<Holder.Reference<PlacedFeature>>of();
                if (rule.method().usesSpawns() && entityTypes.isEmpty() || rule.method().usesFeatures() && features.isEmpty()
                    || !rule.method().usesSpawns() && !rule.method().usesFeatures() && rule.biomeTag().isEmpty()) {
                    issues.add(rule.item() + " has no available source selector for " + rule.method().getSerializedName());
                    continue;
                }
                Set<ResourceLocation> habitat = new LinkedHashSet<>();
                var habitatTag = rule.biomeTag().map(id -> TagKey.create(Registries.BIOME, id));
                for (var biome : biomeList) {
                    if (habitatTag.isPresent() && !biome.is(habitatTag.get())) {
                        continue;
                    }
                    var value = biome.value();
                    if (rule.method().usesSpawns() && value.getMobSettings().getSpawnerTypes().stream()
                        .flatMap(category -> value.getMobSettings().getMobs(category).unwrap().stream())
                        .noneMatch(spawn -> entityTypes.contains(spawn.type) && spawn.getWeight().asInt() > 0)) {
                        continue;
                    }
                    if (rule.method().usesFeatures() && features.stream()
                        .noneMatch(feature -> value.getGenerationSettings().hasFeature(feature.value()))) {
                        continue;
                    }
                    habitat.add(biome.key().location());
                }
                if (habitat.isEmpty()) {
                    issues.add(rule.item() + " has no effective habitat for " + rule.evidence());
                } else {
                    sources.add(new Source(rule, Set.copyOf(habitat)));
                }
            }
        }

        for (var item : registeredItems) {
            var id = registeredItems.getKey(item);
            if (item.getDefaultInstance().has(DataComponents.FOOD) || specialDishes.contains(id)) {
                foods.add(id);
            }
        }

        var holderList = new ArrayList<>(server.getRecipeManager().getRecipes());
        holderList.sort(Comparator.comparing(RecipeHolder::id));
        for (var holder : holderList) {
            var recipe = holder.value();
            var type = BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.getSerializer());
            if (!recipeSupport.supports(type)) {
                continue;
            }
            try {
                var stack = recipe.getResultItem(scope);
                if (!stack.isEmpty()) {
                    var output = registeredItems.getKey(stack.getItem());
                    if (foods.contains(output) || intermediates.contains(output)) {
                        recipes.add(recipeSupport.bind(holder.id(), recipe, output, type, scope));
                    }
                }
            } catch (RuntimeException exception) {
                issues.add(holder.id() + " skipped: " + exception.getMessage());
            }
        }
        var foodInputs = new HashSet<>(foods);
        recipes.forEach(recipe -> recipe.slots().forEach(slot -> foodInputs.addAll(slot.items())));
        sources.forEach(entry -> foodInputs.addAll(entry.rule().requires()));
        for (var rod : rods.routes()) {
            if (!foodInputs.contains(rod.source().item()) || !registeredItems.containsKey(rod.source().item()) || !rod.loaded(scope)) {
                continue;
            }
            var habitat = biomeList.stream().filter(rod::matches).map(biome -> biome.key().location())
                .collect(Collectors.toUnmodifiableSet());
            if (!habitat.isEmpty()) {
                sources.add(new Source(rod.source(), habitat));
            }
        }
        // Keep only reachable processes, while retaining additional missing slots for explanations.
        var reachable = potentialItems(sources, recipes);
        recipes.removeIf(recipe -> recipe.slots().stream().noneMatch(slot -> slot.items().stream().anyMatch(reachable::contains)));
        RegionalDiets.LOGGER.info("Regional Diets pantry indexed ({} sources, {} food and processing recipes, {} skipped entries)",
            sources.size(), recipes.size(), issues.size());
        return new DietIndex(List.copyOf(sources), List.copyOf(recipes), Set.copyOf(foods), Set.copyOf(intermediates), List.copyOf(issues));
    }

    static void collectDrops(JsonElement element, Set<ResourceLocation> drops) {
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(value -> collectDrops(value, drops));
        } else if (element.isJsonObject()) {
            var object = element.getAsJsonObject();
            var type = object.get("type");
            var name = object.get("name");
            if (type != null && type.isJsonPrimitive() && name != null && name.isJsonPrimitive()
                && type.getAsString().equals("minecraft:item")) {
                var id = ResourceLocation.tryParse(name.getAsString());
                if (id != null) {
                    drops.add(id);
                }
            }
            object.asMap().values().forEach(value -> collectDrops(value, drops));
        }
    }

    private static Set<ResourceLocation> potentialItems(List<Source> sources, List<Recipe> recipes) {
        var reachable = new HashSet<ResourceLocation>();
        boolean changed;
        do {
            changed = false;
            for (var source : sources) {
                if (reachable.containsAll(source.rule().requires())) {
                    changed |= reachable.add(source.rule().item());
                }
            }
            for (var recipe : recipes) {
                if (DietAvailability.assign(recipe, slot -> slot.items().stream().filter(reachable::contains).toList()).size() == recipe.slots().size()) {
                    changed |= reachable.add(recipe.output());
                }
            }
        } while (changed);
        return reachable;
    }

    record Source(DietCatalog.Source rule, Set<ResourceLocation> biomes) { }

    record Recipe(ResourceLocation id, ResourceLocation output, ResourceLocation type, List<Slot> slots, boolean distinct) { }

    record Slot(List<ResourceLocation> items) { }
}
