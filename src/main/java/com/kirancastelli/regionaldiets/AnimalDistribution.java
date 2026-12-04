package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

record AnimalDistribution(HolderSet<Biome> scope, HolderSet<Biome> habitat, MobCategory category,
                          SpawnerData fallback, Optional<HabitatWeight> secondary, boolean addMissing,
                          List<HabitatWeight> localWeights) implements BiomeModifier {
    static final MapCodec<AnimalDistribution> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Biome.LIST_CODEC.fieldOf("scope").forGetter(AnimalDistribution::scope),
        Biome.LIST_CODEC.fieldOf("habitat").forGetter(AnimalDistribution::habitat),
        MobCategory.CODEC.fieldOf("category").forGetter(AnimalDistribution::category),
        SpawnerData.CODEC.fieldOf("fallback").forGetter(AnimalDistribution::fallback),
        HabitatWeight.CODEC.optionalFieldOf("secondary").forGetter(AnimalDistribution::secondary),
        Codec.BOOL.optionalFieldOf("add_missing", true).forGetter(AnimalDistribution::addMissing),
        HabitatWeight.CODEC.listOf().optionalFieldOf("local_weights", List.of()).forGetter(AnimalDistribution::localWeights)
    ).apply(instance, AnimalDistribution::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING || !scope.contains(biome)) {
            return;
        }
        var settings = builder.getMobSpawnSettings();
        SpawnerData retained = null;
        MobCategory retainedCategory = category;
        for (MobCategory candidate : settings.getSpawnerTypes()) {
            var entries = settings.getSpawner(candidate);
            for (var entry : entries) {
                if (entry.type == fallback.type && (retained == null
                    || retained.getWeight().asInt() == 0 && entry.getWeight().asInt() > 0)) {
                    retained = entry;
                    retainedCategory = candidate;
                }
            }
            entries.removeIf(entry -> entry.type == fallback.type);
        }
        if (retained == null && !addMissing) {
            return;
        }

        SpawnerData entry = retained == null ? fallback : retained;
        var local = localWeights.stream().filter(rule -> rule.biomes().contains(biome)).findFirst();
        if (local.isPresent() && entry.getWeight().asInt() > 0) {
            settings.addSpawn(retainedCategory, new SpawnerData(entry.type, local.get().weight(), entry.minCount, entry.maxCount));
        } else if (habitat.contains(biome)) {
            settings.addSpawn(retainedCategory, entry);
        } else if (secondary.isPresent() && secondary.get().biomes().contains(biome)) {
            int weight = Math.min(secondary.get().weight(), entry.getWeight().asInt());
            settings.addSpawn(retainedCategory, new SpawnerData(entry.type, weight, entry.minCount, entry.maxCount));
        }
    }

    record HabitatWeight(HolderSet<Biome> biomes, int weight) {
        private static final Codec<HabitatWeight> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(HabitatWeight::biomes),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("weight").forGetter(HabitatWeight::weight)
        ).apply(instance, HabitatWeight::new));
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
