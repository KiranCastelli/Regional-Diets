package com.kirancastelli.regionaldiets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

record RegionComposition(Map<ResourceLocation, Long> biomes, long observed, long unclassified, List<Weight> groups) {
    static RegionComposition calculate(Map<ResourceLocation, Long> biomes, EcologySnapshot ecology) {
        long observed = biomes.values().stream().mapToLong(Long::longValue).sum();
        var classified = new HashSet<ResourceLocation>();
        var groups = new ArrayList<Weight>();
        for (var group : ecology.groups()) {
            long samples = 0;
            for (var biome : group.biomes()) {
                long count = biomes.getOrDefault(biome, 0L);
                samples += count;
                if (count > 0) {
                    classified.add(biome);
                }
            }
            if (samples > 0) {
                String tier = samples >= Math.ceilDiv(observed, 2) ? "dominant"
                    : samples >= Math.ceilDiv(observed, 5) ? "supporting" : "minor";
                groups.add(new Weight(group.id(), samples, tier));
            }
        }
        groups.sort(Comparator.comparingLong(Weight::samples).reversed().thenComparing(Weight::id));
        long unclassified = observed - classified.stream().mapToLong(biomes::get).sum();
        return new RegionComposition(biomes, observed, unclassified, List.copyOf(groups));
    }

    record Weight(ResourceLocation id, long samples, String tier) {
    }
}
