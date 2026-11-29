package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

record PackRuleDiagnostics(List<Animal> animals, List<Crop> crops) {
    static final PackRuleDiagnostics EMPTY = new PackRuleDiagnostics(List.of(), List.of());

    record Animal(ResourceLocation entity, Optional<ResourceLocation> habitat, Optional<String> unsupported) {
        static final Codec<Animal> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("entity").forGetter(Animal::entity),
            ResourceLocation.CODEC.optionalFieldOf("habitat").forGetter(Animal::habitat),
            Codec.STRING.optionalFieldOf("unsupported").forGetter(Animal::unsupported)
        ).apply(i, Animal::new));
    }

    record Crop(ResourceLocation canonical, ResourceLocation wildBlock, List<ResourceLocation> legacy, List<ResourceLocation> recipes,
                List<String> unsupported) {
        static final Codec<Crop> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.fieldOf("canonical").forGetter(Crop::canonical),
            ResourceLocation.CODEC.fieldOf("wild_block").forGetter(Crop::wildBlock),
            ResourceLocation.CODEC.listOf().fieldOf("legacy").forGetter(Crop::legacy),
            ResourceLocation.CODEC.listOf().fieldOf("recipes").forGetter(Crop::recipes),
            Codec.STRING.listOf().optionalFieldOf("unsupported", List.of()).forGetter(Crop::unsupported)
        ).apply(i, Crop::new));
    }

    void report(CommandSourceStack source) {
        var biomes = source.getServer().registryAccess().registryOrThrow(Registries.BIOME);
        var managed = new HashSet<EntityType<?>>();
        message(source, "Animal rules: " + animals.size() + " recorded.");
        for (var rule : animals) {
            if (rule.unsupported().isPresent()) {
                message(source, rule.entity() + ": unsupported — " + rule.unsupported().get());
                continue;
            }
            var entity = BuiltInRegistries.ENTITY_TYPE.getOptional(rule.entity());
            if (entity.isEmpty()) {
                message(source, "Animal rule has an unavailable entity: " + rule.entity());
            } else if (!managed.add(entity.get())) {
                message(source, "Overlapping animal rules manage " + rule.entity());
            }
            rule.habitat().ifPresent(tag -> {
                if (biomes.getTag(TagKey.create(Registries.BIOME, tag)).filter(holders -> holders.size() > 0).isEmpty()) {
                    message(source, rule.entity() + " has an empty or missing habitat #" + tag);
                }
            });
        }
        var overlap = new HashMap<EntityType<?>, Integer>();
        biomes.forEach(biome -> {
            var seen = new HashSet<EntityType<?>>();
            var duplicate = new HashSet<EntityType<?>>();
            var settings = biome.getMobSettings();
            for (var category : settings.getSpawnerTypes()) {
                for (var spawn : settings.getMobs(category).unwrap()) {
                    if (managed.contains(spawn.type) && !seen.add(spawn.type)) {
                        duplicate.add(spawn.type);
                    }
                }
            }
            duplicate.forEach(entity -> overlap.merge(entity, 1, Integer::sum));
        });
        overlap.entrySet().stream().sorted(java.util.Comparator.comparing(entry ->
            BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()))).forEach(entry -> message(source,
            "Duplicate spawn entries for " + BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey())
                + " in " + entry.getValue() + " biomes."));

        message(source, "Canonical crop families: " + crops.size());
        for (var family : crops) {
            long active = family.recipes().stream().filter(id -> source.getServer().getRecipeManager().byKey(id).isPresent()).count();
            message(source, family.canonical() + " | legacy items " + family.legacy() + " | "
                + active + "/" + family.recipes().size() + " conversion recipes loaded");
            if (!BuiltInRegistries.ITEM.containsKey(family.canonical())) {
                message(source, "Canonical item unavailable: " + family.canonical());
            }
            if (!BuiltInRegistries.BLOCK.containsKey(family.wildBlock())) {
                message(source, "Wild crop block unavailable: " + family.wildBlock());
            }
            family.recipes().stream().filter(id -> source.getServer().getRecipeManager().byKey(id).isEmpty())
                .forEach(id -> message(source, "Conversion recipe unavailable: " + id));
            family.unsupported().forEach(issue -> message(source, "Unresolved: " + issue));
        }
    }

    private static void message(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }
}
