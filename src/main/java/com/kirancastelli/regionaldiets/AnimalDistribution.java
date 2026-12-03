package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings.SpawnerData;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

record AnimalDistribution(HolderSet<Biome> scope, HolderSet<Biome> habitat, MobCategory category,
                          SpawnerData fallback, Optional<Secondary> secondary, boolean addMissing) implements BiomeModifier {
    static final MapCodec<AnimalDistribution> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Biome.LIST_CODEC.fieldOf("scope").forGetter(AnimalDistribution::scope),
        Biome.LIST_CODEC.fieldOf("habitat").forGetter(AnimalDistribution::habitat),
        MobCategory.CODEC.fieldOf("category").forGetter(AnimalDistribution::category),
        SpawnerData.CODEC.fieldOf("fallback").forGetter(AnimalDistribution::fallback),
        Secondary.CODEC.optionalFieldOf("secondary").forGetter(AnimalDistribution::secondary),
        Codec.BOOL.optionalFieldOf("add_missing", true).forGetter(AnimalDistribution::addMissing)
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
        if (habitat.contains(biome)) {
            settings.addSpawn(retainedCategory, entry);
        } else if (secondary.isPresent() && secondary.get().biomes().contains(biome)) {
            int weight = Math.min(secondary.get().weight(), entry.getWeight().asInt());
            settings.addSpawn(retainedCategory, new SpawnerData(entry.type, weight, entry.minCount, entry.maxCount));
        }
    }

    record Secondary(HolderSet<Biome> biomes, int weight) {
        private static final Codec<Secondary> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Biome.LIST_CODEC.fieldOf("biomes").forGetter(Secondary::biomes),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("weight").forGetter(Secondary::weight)
        ).apply(instance, Secondary::new));
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
