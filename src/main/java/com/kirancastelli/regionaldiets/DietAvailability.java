package com.kirancastelli.regionaldiets;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

record DietAvailability(Map<ResourceLocation, Entry> available, Map<ResourceLocation, List<Match>> sources) {
    static final Comparator<Entry> PREFERENCE = Comparator.comparingLong(Entry::stapleSamples).reversed()
        .thenComparing(Comparator.comparingLong(Entry::samples).reversed()).thenComparingInt(Entry::steps)
        .thenComparing(Entry::item);

    static DietAvailability resolve(DietIndex index, Map<ResourceLocation, Long> observations) {
        var matches = new HashMap<ResourceLocation, List<Match>>();
        for (var source : index.sources()) {
            var biomes = new HashSet<>(source.biomes());
            biomes.retainAll(observations.keySet());
            if (!biomes.isEmpty()) {
                matches.computeIfAbsent(source.rule().item(), key -> new ArrayList<>())
                    .add(new Match(source.rule(), Set.copyOf(biomes)));
            }
        }

        var available = new HashMap<ResourceLocation, Entry>();
        var candidates = new HashMap<ResourceLocation, List<Match>>();
        matches.forEach((item, routes) -> {
            var direct = routes.stream().filter(match -> match.rule().requires().isEmpty()).toList();
            var bare = direct.stream().filter(match -> match.rule().method() != DietCatalog.Method.CULTIVATION).toList();
            if (!bare.isEmpty()) {
                available.put(item, sourceEntry(item, bare, observations, List.of()));
            }
            // Cultivation and conditional sources compete with ordinary processing once inputs are known.
            candidates.put(item, routes.stream().filter(match -> !bare.contains(match)).toList());
        });
        boolean updated;
        do {
            updated = false;
            for (var item : candidates.entrySet()) {
                for (var route : item.getValue()) {
                    if (available.keySet().containsAll(route.rule().requires())) {
                        var inputs = route.rule().requires().stream().map(available::get).toList();
                        updated |= offer(available, sourceEntry(item.getKey(), List.of(route), observations, inputs));
                    }
                }
            }
            for (var recipe : index.recipes()) {
                var chosen = choices(recipe, available);
                if (chosen.size() == recipe.slots().size()) {
                    var entry = recipeEntry(recipe, chosen.stream().map(available::get).toList());
                    updated |= offer(available, entry);
                }
            }
        } while (updated);

        var active = new HashMap<ResourceLocation, List<Match>>();
        matches.forEach((item, routes) -> active.put(item, routes.stream()
            .filter(route -> available.keySet().containsAll(route.rule().requires())).toList()));
        return new DietAvailability(Map.copyOf(available), Map.copyOf(active));
    }

    private static Entry sourceEntry(ResourceLocation item, List<Match> matches, Map<ResourceLocation, Long> observations,
                                     List<Entry> inputs) {
        var all = new HashSet<ResourceLocation>();
        var staple = new HashSet<ResourceLocation>();
        for (var match : matches) {
            all.addAll(match.biomes());
            if (!match.rule().specialist()) {
                staple.addAll(match.biomes());
            }
        }
        long support = all.stream().mapToLong(observations::get).sum();
        long regular = staple.stream().mapToLong(observations::get).sum();
        if (!inputs.isEmpty()) {
            support = Math.min(support, inputs.stream().mapToLong(Entry::samples).min().orElseThrow());
            regular = Math.min(regular, inputs.stream().mapToLong(Entry::stapleSamples).min().orElseThrow());
        }
        boolean simple = !inputs.isEmpty() || matches.getFirst().rule().method() == DietCatalog.Method.CULTIVATION;
        int steps = simple ? 1 + inputs.stream().mapToInt(Entry::steps).max().orElse(0) : 0;
        return new Entry(item, steps, support, regular, null, matches, inputs.stream().map(Entry::item).toList());
    }

    private static Entry recipeEntry(DietIndex.Recipe recipe, List<Entry> inputs) {
        int steps = 1 + inputs.stream().mapToInt(Entry::steps).max().orElse(0);
        return new Entry(recipe.output(), steps, inputs.stream().mapToLong(Entry::samples).min().orElseThrow(),
            inputs.stream().mapToLong(Entry::stapleSamples).min().orElseThrow(), recipe, List.of(),
            inputs.stream().map(Entry::item).toList());
    }

    static List<ResourceLocation> choices(DietIndex.Recipe recipe, Map<ResourceLocation, Entry> available) {
        return assign(recipe, slot -> slot.items().stream().filter(available::containsKey)
            .sorted(Comparator.comparing(available::get, PREFERENCE)).toList());
    }

    static List<ResourceLocation> assign(DietIndex.Recipe recipe, Function<DietIndex.Slot, List<ResourceLocation>> eligible) {
        var options = recipe.slots().stream().map(eligible).toList();
        if (options.stream().anyMatch(List::isEmpty)) {
            return List.of();
        }
        if (!recipe.distinct()) {
            return options.stream().map(List::getFirst).toList();
        }
        var assigned = new HashMap<ResourceLocation, Integer>();
        for (int slot = 0; slot < options.size(); slot++) {
            if (!assignDistinct(slot, options, assigned, new HashSet<>())) {
                return List.of();
            }
        }
        var result = new ResourceLocation[options.size()];
        assigned.forEach((item, slot) -> result[slot] = item);
        return List.of(result);
    }

    private static boolean assignDistinct(int slot, List<List<ResourceLocation>> options,
                                          Map<ResourceLocation, Integer> assigned, Set<ResourceLocation> seen) {
        for (var item : options.get(slot)) {
            if (seen.add(item)) {
                var occupied = assigned.get(item);
                if (occupied == null || assignDistinct(occupied, options, assigned, seen)) {
                    assigned.put(item, slot);
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean offer(Map<ResourceLocation, Entry> items, Entry candidate) {
        var previous = items.get(candidate.item());
        if (previous != null && (previous.steps() == 0 || PREFERENCE.compare(candidate, previous) >= 0)) {
            return false;
        }
        items.put(candidate.item(), candidate);
        return true;
    }

    record Match(DietCatalog.Source rule, Set<ResourceLocation> biomes) { }

    record Entry(ResourceLocation item, int steps, long samples, long stapleSamples, DietIndex.Recipe recipe,
                 List<Match> routes, List<ResourceLocation> ingredients) {
        boolean isDish() {
            return recipe != null && recipe.slots().size() > 1;
        }
    }
}
