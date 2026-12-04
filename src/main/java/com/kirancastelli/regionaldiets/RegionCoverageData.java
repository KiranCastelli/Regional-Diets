package com.kirancastelli.regionaldiets;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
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
    private static final Codec<List<ResourceLocation>> CHUNK_BIOMES = ResourceLocation.CODEC.listOf(1, 16);
    private static final Factory<RegionCoverageData> FACTORY = new Factory<>(RegionCoverageData::new, RegionCoverageData::load);

    private final Map<Integer, Long2ObjectOpenHashMap<List<ResourceLocation>>> observations = new HashMap<>();
    private final Map<RegionGrid.Cell, RegionComposition> compositions = new HashMap<>();
    private EcologySnapshot indexedEcology;
    private final Map<RegionGrid.Cell, Map<ResourceLocation, Long>> counts = new HashMap<>();
    private final Map<RegionGrid.Cell, LongOpenHashSet> cellChunks = new HashMap<>();
    private RegionGrid indexedGrid;

    static RegionCoverageData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(FACTORY, FILE_ID);
    }

    private Long2ObjectOpenHashMap<List<ResourceLocation>> samples(int spacing) {
        return observations.computeIfAbsent(spacing, key -> new Long2ObjectOpenHashMap<>());
    }

    boolean hasObservation(long chunk, int spacing) {
        return samples(spacing).containsKey(chunk);
    }

    void observe(long chunk, int spacing, List<ResourceLocation> biomes) {
        if (samples(spacing).putIfAbsent(chunk, List.copyOf(biomes)) == null) {
            if (indexedGrid != null && indexedGrid.spacing() == spacing) {
                index(chunk, biomes);
            }
            setDirty();
        }
    }

    Map<ResourceLocation, Long> coverage(RegionGrid grid, RegionGrid.Cell cell) {
        if (!grid.equals(indexedGrid)) {
            indexedGrid = grid;
            counts.clear();
            cellChunks.clear();
            compositions.clear();
            samples(grid.spacing()).long2ObjectEntrySet().fastForEach(entry -> index(entry.getLongKey(), entry.getValue()));
        }
        return Map.copyOf(counts.getOrDefault(cell, Map.of()));
    }

    RegionComposition composition(RegionGrid grid, RegionGrid.Cell cell, EcologySnapshot ecology) {
        if (indexedEcology != ecology) {
            indexedEcology = ecology;
            compositions.clear();
        }
        if (!grid.equals(indexedGrid) || !compositions.containsKey(cell)) {
            var biomes = coverage(grid, cell);
            var composition = RegionComposition.calculate(biomes, ecology);
            // Unobserved cells need no cache entry.
            if (composition.observed() == 0) {
                return composition;
            }
            compositions.put(cell, composition);
        }
        return compositions.get(cell);
    }

    private void index(long chunk, List<ResourceLocation> biomes) {
        var pos = new ChunkPos(chunk);
        for (int i = 0; i < biomes.size(); i++) {
            var cell = indexedGrid.cellAt(pos.getBlockX(RegionGrid.sampleX(i, indexedGrid.spacing())), pos.getBlockZ(RegionGrid.sampleZ(i, indexedGrid.spacing())));
            compositions.remove(cell);
            cellChunks.computeIfAbsent(cell, key -> new LongOpenHashSet()).add(chunk);
            counts.computeIfAbsent(cell, key -> new HashMap<>()).merge(biomes.get(i), 1L, Long::sum);
        }
    }

    SurveyMap surveyMap(RegionGrid grid, RegionGrid.Cell cell) {
        if (!grid.equals(indexedGrid)) {
            coverage(grid, cell);
        }
        var bounds = grid.bounds(cell);
        int size = Math.min(128, Math.ceilDiv(grid.size(), grid.spacing()));
        var ids = new int[size * size];
        var distances = new double[ids.length];
        java.util.Arrays.fill(distances, Double.POSITIVE_INFINITY);
        var palette = new ArrayList<ResourceLocation>();
        var indices = new HashMap<ResourceLocation, Integer>();
        var chunks = cellChunks.get(cell);
        if (chunks != null) {
            var iterator = chunks.iterator();
            var observations = samples(grid.spacing());
            while (iterator.hasNext()) {
                long chunk = iterator.nextLong();
                var pos = new ChunkPos(chunk);
                var biomes = observations.get(chunk);
                for (int i = 0; i < biomes.size(); i++) {
                    int x = pos.getBlockX(RegionGrid.sampleX(i, grid.spacing()));
                    int z = pos.getBlockZ(RegionGrid.sampleZ(i, grid.spacing()));
                    if (!grid.cellAt(x, z).equals(cell)) {
                        continue;
                    }
                    double px = (x - bounds.minX() + 0.5) * size / grid.size();
                    double pz = (z - bounds.minZ() + 0.5) * size / grid.size();
                    int pixel = (int) pz * size + (int) px;
                    double dx = px - Math.floor(px) - 0.5;
                    double dz = pz - Math.floor(pz) - 0.5;
                    double distance = dx * dx + dz * dz;
                    var biome = biomes.get(i);
                    if (distance < distances[pixel] || (distance == distances[pixel]
                        && biome.compareTo(palette.get(ids[pixel] - 1)) < 0)) {
                        distances[pixel] = distance;
                        ids[pixel] = indices.computeIfAbsent(biome, id -> {
                            palette.add(id);
                            return palette.size();
                        });
                    }
                }
            }
        }
        return new SurveyMap(size, ids, List.copyOf(palette));
    }

    record SurveyMap(int size, int[] pixels, List<ResourceLocation> palette) { }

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
            int spacing = entry.contains("spacing", Tag.TAG_INT) ? entry.getInt("spacing") : RegionGrid.DEFAULT_SPACING;
            if (RegionGrid.supportsSpacing(spacing) && biomes.isPresent()
                && biomes.get().size() == RegionGrid.samplesPerChunk(spacing)) {
                data.samples(spacing).put(entry.getLong("chunk"), List.copyOf(biomes.get()));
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
        observations.forEach((spacing, entries) -> entries.long2ObjectEntrySet().fastForEach(observation -> {
            var entry = new CompoundTag();
            entry.putLong("chunk", observation.getLongKey());
            entry.putInt("spacing", spacing);
            entry.put("biomes", CHUNK_BIOMES.encodeStart(NbtOps.INSTANCE, observation.getValue()).getOrThrow());
            chunks.add(entry);
        }));
        tag.put("observed_chunks", chunks);
        return tag;
    }
}
