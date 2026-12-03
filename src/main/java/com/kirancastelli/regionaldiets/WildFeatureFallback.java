package com.kirancastelli.regionaldiets;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep.Decoration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

record WildFeatureFallback(HolderSet<Biome> habitat, HolderSet<PlacedFeature> nativeFeatures,
                           Holder<PlacedFeature> fallback, Decoration step) implements BiomeModifier {
    static final MapCodec<WildFeatureFallback> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Biome.LIST_CODEC.fieldOf("habitat").forGetter(WildFeatureFallback::habitat),
        PlacedFeature.LIST_CODEC.fieldOf("native_features").forGetter(WildFeatureFallback::nativeFeatures),
        PlacedFeature.CODEC.fieldOf("fallback").forGetter(WildFeatureFallback::fallback),
        Decoration.CODEC.fieldOf("step").forGetter(WildFeatureFallback::step)
    ).apply(instance, WildFeatureFallback::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.AFTER_EVERYTHING || !habitat.contains(biome)) {
            return;
        }
        var generation = builder.getGenerationSettings();
        var features = generation.getFeatures(step);
        if (!features.contains(fallback) && features.stream().noneMatch(nativeFeatures::contains)) {
            generation.addFeature(step, fallback);
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
