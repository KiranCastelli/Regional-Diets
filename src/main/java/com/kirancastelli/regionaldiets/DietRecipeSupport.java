package com.kirancastelli.regionaldiets;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;

final class DietRecipeSupport {
    private final Set<ResourceLocation> serializers = new HashSet<>();
    private final Set<ResourceLocation> distinct = new HashSet<>();
    private final Set<ResourceLocation> stockpots = new HashSet<>();
    private final Set<ResourceLocation> supplies = new HashSet<>();
    private final Map<ResourceLocation, DietCatalog.RecipeProjection> projections = new HashMap<>();

    DietRecipeSupport(Iterable<DietCatalog> catalogs) {
        for (var catalog : catalogs) {
            serializers.addAll(catalog.recipeSerializers());
            distinct.addAll(catalog.distinctIngredients());
            stockpots.addAll(catalog.stockpots());
            supplies.addAll(catalog.servingItems());
            projections.putAll(catalog.recipeProjections());
        }
    }

    boolean supports(ResourceLocation serializer) {
        return serializers.contains(serializer);
    }

    DietIndex.Recipe bind(ResourceLocation id, Recipe<?> recipe, ResourceLocation output, ResourceLocation serializer,
                          HolderLookup.Provider access) {
        var ingredients = new ArrayList<>(recipe.getIngredients());
        var adapter = projections.get(serializer);
        if (stockpots.contains(serializer) || adapter != null) {
            var json = Recipe.CODEC.encodeStart(access.createSerializationContext(JsonOps.INSTANCE), recipe)
                .result().orElseThrow(() -> new IllegalArgumentException("cannot inspect the loaded recipe"));
            var data = json.getAsJsonObject();
            if (stockpots.contains(serializer)) {
                addStockpotBase(ingredients, data);
            }
            if (adapter != null) {
                addProjection(ingredients, data, adapter, access);
            }
        }

        var inputs = new ArrayList<DietIndex.Slot>();
        for (var ingredient : ingredients) {
            if (ingredient.isEmpty()) {
                continue;
            }
            if (!ingredient.isSimple()) {
                throw new IllegalArgumentException("ingredient requires stack-specific checks");
            }
            var candidates = new ArrayList<ResourceLocation>();
            for (var choice : ingredient.getItems()) {
                if (!choice.isEmpty() && ingredient.test(choice.getItem().getDefaultInstance())) {
                    candidates.add(BuiltInRegistries.ITEM.getKey(choice.getItem()));
                }
            }
            if (candidates.isEmpty()) {
                throw new IllegalArgumentException("ingredient has no matching loaded items");
            }
            // Mixed slots remain food requirements, including those that also accept a supply.
            if (!supplies.containsAll(candidates)) {
                inputs.add(new DietIndex.Slot(candidates.stream().distinct().sorted().toList()));
            }
        }
        if (inputs.isEmpty()) {
            throw new IllegalArgumentException("no safely resolvable local food slots");
        }
        return new DietIndex.Recipe(id, output, serializer, List.copyOf(inputs), distinct.contains(serializer));
    }

    private static void addStockpotBase(List<Ingredient> ingredients, JsonObject recipe) {
        String base = recipe.has("soup_base") ? recipe.get("soup_base").getAsString() : "minecraft:water";
        switch (base) {
            case "minecraft:water" -> { }
            case "minecraft:milk" -> ingredients.add(Ingredient.of(net.minecraft.world.item.Items.MILK_BUCKET));
            default -> throw new IllegalArgumentException("stockpot base " + base + " has no verified local mapping");
        }
    }

    private static void addProjection(List<Ingredient> ingredients, JsonObject recipe, DietCatalog.RecipeProjection projection,
                                      HolderLookup.Provider access) {
        // The serialized fields are read from the active recipe, so an override cannot retain stale ingredients.
        var rawInputs = recipe.get(projection.inputs());
        if (rawInputs == null) {
            throw new IllegalArgumentException("loaded recipe omits the verified " + projection.inputs() + " field");
        }
        var decoded = Ingredient.LIST_CODEC_NONEMPTY.parse(access.createSerializationContext(JsonOps.INSTANCE), rawInputs).getOrThrow();
        ingredients.clear();
        ingredients.addAll(decoded);
        if (!projection.bases().isEmpty()) {
            var base = recipe.get("base");
            var requirements = base == null ? null : projection.bases().get(ResourceLocation.parse(base.getAsString()));
            if (requirements == null) {
                throw new IllegalArgumentException("cuisine base has no verified local mapping");
            }
            for (String requirement : requirements) {
                if (requirement.startsWith("#")) {
                    ingredients.add(Ingredient.of(TagKey.create(Registries.ITEM, ResourceLocation.parse(requirement.substring(1)))));
                } else {
                    var item = BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(requirement))
                        .orElseThrow(() -> new IllegalArgumentException("unavailable cuisine base ingredient " + requirement));
                    ingredients.add(Ingredient.of(item));
                }
            }
        }
    }
}
