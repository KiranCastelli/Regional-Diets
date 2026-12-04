package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

record CreatureGeneration(HolderSet<Biome> biomes, float minimumProbability) implements BiomeModifier {
    static final MapCodec<CreatureGeneration> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Biome.LIST_CODEC.fieldOf("biomes").forGetter(CreatureGeneration::biomes),
        Codec.floatRange(0.0F, 0.999F).fieldOf("minimum_probability").forGetter(CreatureGeneration::minimumProbability)
    ).apply(instance, CreatureGeneration::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase == Phase.AFTER_EVERYTHING && biomes.contains(biome)) {
            var spawns = builder.getMobSpawnSettings();
            spawns.creatureGenerationProbability(Math.max(spawns.getProbability(), minimumProbability));
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }
}
