package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

record DietCatalog(List<Source> sources, List<ResourceLocation> recipeSerializers,
                   List<ResourceLocation> distinctIngredients, List<ResourceLocation> stockpots,
                   List<ResourceLocation> servingItems, List<ResourceLocation> dishes,
                   List<ResourceLocation> intermediateItems, List<ResourceLocation> rodRegistries,
                   Map<ResourceLocation, RecipeProjection> recipeProjections,
                   Map<ResourceLocation, ResourceLocation> gatherTags) {
    private static final Codec<List<ResourceLocation>> IDS = ResourceLocation.CODEC.listOf();
    static final Codec<DietCatalog> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Source.CODEC.listOf().optionalFieldOf("sources", List.of()).forGetter(DietCatalog::sources),
        IDS.optionalFieldOf("recipe_serializers", List.of()).forGetter(DietCatalog::recipeSerializers),
        IDS.optionalFieldOf("distinct_ingredients", List.of()).forGetter(DietCatalog::distinctIngredients),
        IDS.optionalFieldOf("stockpots", List.of()).forGetter(DietCatalog::stockpots),
        IDS.optionalFieldOf("serving_items", List.of()).forGetter(DietCatalog::servingItems),
        IDS.optionalFieldOf("dishes", List.of()).forGetter(DietCatalog::dishes),
        IDS.optionalFieldOf("intermediates", List.of()).forGetter(DietCatalog::intermediateItems),
        IDS.optionalFieldOf("rod_registries", List.of()).forGetter(DietCatalog::rodRegistries),
        Codec.unboundedMap(ResourceLocation.CODEC, RecipeProjection.CODEC).optionalFieldOf("recipe_projections", Map.of())
            .forGetter(DietCatalog::recipeProjections),
        Codec.unboundedMap(ResourceLocation.CODEC, ResourceLocation.CODEC).optionalFieldOf("gather_tags", Map.of())
            .forGetter(DietCatalog::gatherTags)
    ).apply(instance, DietCatalog::new));

    record RecipeProjection(String inputs, Map<ResourceLocation, List<String>> bases) {
        static final Codec<RecipeProjection> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("inputs").forGetter(RecipeProjection::inputs),
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.STRING.listOf()).optionalFieldOf("bases", Map.of())
                .forGetter(RecipeProjection::bases)
        ).apply(instance, RecipeProjection::new));
    }

    record Source(ResourceLocation item, Method method, List<ResourceLocation> targets,
                  Optional<ResourceLocation> biomeTag, Optional<ResourceLocation> lootTable,
                  List<ResourceLocation> requires, String evidence, boolean specialist) {
        private static final Codec<List<ResourceLocation>> SOURCE_IDS = ResourceLocation.CODEC.listOf();
        static final Codec<Source> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("item").forGetter(Source::item),
            StringRepresentable.fromEnum(Method::values).fieldOf("method").forGetter(Source::method),
            SOURCE_IDS.optionalFieldOf("targets", List.of()).forGetter(Source::targets),
            ResourceLocation.CODEC.optionalFieldOf("biome_tag").forGetter(Source::biomeTag),
            ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(Source::lootTable),
            SOURCE_IDS.optionalFieldOf("requires", List.of()).forGetter(Source::requires),
            Codec.STRING.fieldOf("evidence").forGetter(Source::evidence),
            Codec.BOOL.optionalFieldOf("specialist", false).forGetter(Source::specialist)
        ).apply(instance, Source::new));
    }

    enum Method implements StringRepresentable {
        MOB("mob"), ANIMAL_PRODUCT("animal_product"), WILD_PATCH("wild_patch"),
        CULTIVATION("cultivation"), ROD("rod"), TRAP("trap");

        private final String serializedName;

        Method(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }

        boolean usesSpawns() {
            return this == MOB || this == ANIMAL_PRODUCT;
        }

        boolean usesFeatures() {
            return this == WILD_PATCH || this == CULTIVATION;
        }
    }
}
