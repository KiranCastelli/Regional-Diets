package com.kirancastelli.regionaldiets;

import java.util.ArrayList;
import net.minecraft.core.QuartPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class RegionSampling {
    private RegionSampling() {
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) {
            return;
        }
        var level = player.serverLevel();
        if (!Level.OVERWORLD.equals(level.dimension())) {
            return;
        }

        var coverage = RegionCoverageData.get(level);
        int spacing = RegionalDietsConfig.regionGrid().spacing();
        var center = player.chunkPosition();
        var chunks = level.getChunkSource();
        for (int chunkX = center.x - 1; chunkX <= center.x + 1; chunkX++) {
            for (int chunkZ = center.z - 1; chunkZ <= center.z + 1; chunkZ++) {
                long chunkId = ChunkPos.asLong(chunkX, chunkZ);
                if (!coverage.hasObservation(chunkId, spacing)) {
                    var chunk = chunks.getChunkNow(chunkX, chunkZ);
                    if (chunk != null && chunk.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE)) {
                        sample(coverage, chunkId, chunk, spacing);
                    }
                }
            }
        }
    }

    private static void sample(RegionCoverageData coverage, long chunkId, LevelChunk chunk, int spacing) {
        var pos = chunk.getPos();
        int samples = RegionGrid.samplesPerChunk(spacing);
        var biomes = new ArrayList<ResourceLocation>(samples);
        for (int i = 0; i < samples; i++) {
            int localX = RegionGrid.sampleX(i, spacing);
            int localZ = RegionGrid.sampleZ(i, spacing);
            int surface = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, localX, localZ);
            var key = chunk.getNoiseBiome(QuartPos.fromBlock(pos.getBlockX(localX)), QuartPos.fromBlock(surface),
                QuartPos.fromBlock(pos.getBlockZ(localZ))).unwrapKey();
            if (key.isEmpty()) {
                return;
            }
            biomes.add(key.get().location());
        }
        coverage.observe(chunkId, spacing, biomes);
    }
}
