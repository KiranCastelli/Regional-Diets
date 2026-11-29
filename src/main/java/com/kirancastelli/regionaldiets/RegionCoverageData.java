package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

final class RegionCoverageData extends SavedData {
    private static final String FILE_ID = RegionalDiets.MOD_ID + "_coverage";
    private static final Codec<List<ResourceLocation>> CHUNK_BIOMES = ResourceLocation.CODEC.listOf(
        RegionGrid.SAMPLES_PER_CHUNK, RegionGrid.SAMPLES_PER_CHUNK
    );
    private static final Factory<RegionCoverageData> FACTORY = new Factory<>(RegionCoverageData::new, RegionCoverageData::load);

    private final Long2ObjectOpenHashMap<List<ResourceLocation>> observations = new Long2ObjectOpenHashMap<>();
    private final Map<RegionGrid.Cell, Map<ResourceLocation, Long>> counts = new HashMap<>();
    private RegionGrid indexedGrid;

    static RegionCoverageData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(FACTORY, FILE_ID);
    }

    boolean hasObservation(long chunk) {
        return observations.containsKey(chunk);
    }

    void observe(long chunk, List<ResourceLocation> biomes) {
        if (observations.putIfAbsent(chunk, List.copyOf(biomes)) == null) {
            if (indexedGrid != null) {
                index(chunk, biomes);
            }
            setDirty();
        }
    }

    Map<ResourceLocation, Long> coverage(RegionGrid grid, RegionGrid.Cell cell) {
        if (!grid.equals(indexedGrid)) {
            indexedGrid = grid;
            counts.clear();
            observations.long2ObjectEntrySet().fastForEach(entry -> index(entry.getLongKey(), entry.getValue()));
        }
        return Map.copyOf(counts.getOrDefault(cell, Map.of()));
    }

    private void index(long chunk, List<ResourceLocation> biomes) {
        var pos = new ChunkPos(chunk);
        for (int i = 0; i < RegionGrid.SAMPLES_PER_CHUNK; i++) {
            var cell = indexedGrid.cellAt(pos.getBlockX(RegionGrid.sampleX(i)), pos.getBlockZ(RegionGrid.sampleZ(i)));
            counts.computeIfAbsent(cell, key -> new HashMap<>()).merge(biomes.get(i), 1L, Long::sum);
        }
    }

    static RegionCoverageData load(CompoundTag tag, HolderLookup.Provider registries) {
        var data = new RegionCoverageData();
        int invalid = 0;
        for (var element : tag.getList("observed_chunks", Tag.TAG_COMPOUND)) {
            var entry = (CompoundTag) element;
            if (!entry.contains("chunk", Tag.TAG_LONG) || !entry.contains("biomes", Tag.TAG_LIST)) {
                invalid++;
                continue;
            }
            var biomes = CHUNK_BIOMES.parse(NbtOps.INSTANCE, entry.get("biomes")).result();
            if (biomes.isPresent()) {
                data.observations.put(entry.getLong("chunk"), List.copyOf(biomes.get()));
            } else {
                invalid++;
            }
        }
        if (invalid > 0) {
            RegionalDiets.LOGGER.warn("Regional Diets skipped {} invalid saved chunk observations", invalid);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        var chunks = new ListTag();
        observations.long2ObjectEntrySet().fastForEach(observation -> {
            var entry = new CompoundTag();
            entry.putLong("chunk", observation.getLongKey());
            entry.put("biomes", CHUNK_BIOMES.encodeStart(NbtOps.INSTANCE, observation.getValue()).getOrThrow());
            chunks.add(entry);
        });
        tag.put("observed_chunks", chunks);
        return tag;
    }
}
