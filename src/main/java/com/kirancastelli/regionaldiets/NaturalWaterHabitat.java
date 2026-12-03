package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

// Stored in the biome-modifier registry so the rule is scoped to the enabled world datapack.
record NaturalWaterHabitat(Map<EntityType<?>, Population> entries) implements BiomeModifier {
    private static final ResourceLocation POLICY = ResourceLocation.fromNamespaceAndPath(
        RegionalDiets.MOD_ID, "animals/water_habitat");
    static final MapCodec<NaturalWaterHabitat> CODEC = Codec.unboundedMap(
        BuiltInRegistries.ENTITY_TYPE.byNameCodec(), Population.CODEC)
        .fieldOf("entries").xmap(NaturalWaterHabitat::new, NaturalWaterHabitat::entries);

    static void check(MobSpawnEvent.SpawnPlacementCheck event) {
        var reason = event.getSpawnType();
        if ((reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION)
            || !event.getPlacementCheckResult()) {
            return;
        }
        var level = event.getLevel();
        var modifiers = level.registryAccess().registry(NeoForgeRegistries.Keys.BIOME_MODIFIERS);
        if (modifiers.isEmpty() || !(modifiers.get().get(POLICY) instanceof NaturalWaterHabitat policy)) {
            return;
        }
        var population = policy.entries().get(event.getEntityType());
        if (population == null) {
            return;
        }
        var position = event.getPos();
        if (!level.getFluidState(position).is(FluidTags.WATER)
            || !level.getFluidState(position.below()).is(FluidTags.WATER)) {
            event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
            return;
        }
        // The entity index belongs to the server thread. Chunk generation only checks water.
        if (level instanceof ServerLevel serverLevel) {
            var center = Vec3.atCenterOf(position);
            int radius = population.radius();
            var bounds = AABB.ofSize(center, 2 * radius, 2 * radius, 2 * radius);
            int nearby = serverLevel.getEntities(event.getEntityType(), bounds,
                entity -> entity.isAlive() && entity.distanceToSqr(center) <= (double) radius * radius).size();
            if (nearby >= population.maximum()) {
                event.setResult(MobSpawnEvent.SpawnPlacementCheck.Result.FAIL);
            }
        }
    }

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        // Placement checks consume this policy. It never injects a spawn entry.
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return CODEC;
    }

    record Population(int radius, int maximum) {
        private static final Codec<Population> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 128).fieldOf("radius").forGetter(Population::radius),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("maximum").forGetter(Population::maximum)
        ).apply(instance, Population::new));
    }
}
