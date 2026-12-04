package com.kirancastelli.regionaldiets;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

final class RodSources {
    private RodSources() { }

    static Result read(ResourceManager resources, List<DietCatalog> catalogs) {
        var routes = new ArrayList<Route>();
        var warnings = new ArrayList<String>();
        for (var registry : catalogs.stream().flatMap(catalog -> catalog.rodRegistries().stream()).distinct().sorted().toList()) {
            if (!net.neoforged.fml.ModList.get().isLoaded(registry.getNamespace())) {
                continue;
            }
            var directory = FileToIdConverter.json(registry.getNamespace() + "/" + registry.getPath());
            directory.listMatchingResources(resources).entrySet().stream().sorted(java.util.Map.Entry.comparingByKey()).forEach(entry -> {
                var id = directory.fileToId(entry.getKey());
                try (var reader = entry.getValue().openAsReader()) {
                    parse(registry, id, JsonParser.parseReader(reader).getAsJsonObject()).ifPresent(routes::add);
                } catch (IOException | RuntimeException exception) {
                    warnings.add(id + " rod route skipped: " + exception.getMessage());
                }
            });
        }
        return new Result(List.copyOf(routes), List.copyOf(warnings));
    }

    static Optional<Route> parse(ResourceLocation registry, ResourceLocation id, JsonObject definition) {
        var catchInfo = definition.getAsJsonObject("catch_info");
        if (catchInfo == null || !catchInfo.has("item") || !definition.has("base_chance")
            || definition.get("base_chance").getAsDouble() <= 0) {
            return Optional.empty();
        }
        var encodedItem = catchInfo.get("item");
        var item = ResourceLocation.parse(encodedItem.isJsonPrimitive()
            ? encodedItem.getAsString() : encodedItem.getAsJsonObject().get("id").getAsString());
        var restrictions = new ArrayList<Selector>();
        var details = new ArrayList<String>();
        boolean water = false;
        boolean overworld = false;
        boolean needsRain = false;
        var conditions = definition.getAsJsonArray("restrictions");
        if (conditions == null) {
            return Optional.empty();
        }
        for (var raw : conditions) {
            var condition = raw.getAsJsonObject();
            var type = ResourceLocation.parse(condition.get("type").getAsString());
            if (!type.getNamespace().equals(registry.getNamespace())) {
                return Optional.empty();
            }
            switch (type.getPath()) {
                case "dimension" -> {
                    if (!condition.get("dimension_entry").getAsString().equals("overworld")) {
                        return Optional.empty();
                    }
                    overworld = true;
                }
                case "biome" -> restrictions.add(new Selector(strings(condition.getAsJsonArray("biomes")),
                    strings(condition.getAsJsonArray("blacklist"))));
                case "fluid" -> {
                    if (!strings(condition.getAsJsonArray("fluids")).contains("minecraft:water")) {
                        return Optional.empty();
                    }
                    water = true;
                }
                case "elevation_restriction" -> {
                    int min = condition.get("min_y").getAsInt();
                    int max = condition.get("max_y").getAsInt();
                    // The survey stores biomes, not underground water or precise surface Y.
                    if (min > 63 || max < 63) {
                        return Optional.empty();
                    }
                    details.add("water Y " + min + ".." + max);
                }
                case "daytime_restriction" -> {
                    var ranges = new ArrayList<String>();
                    for (var value : condition.getAsJsonArray("ranges")) {
                        var range = value.getAsJsonObject();
                        ranges.add(range.get("first").getAsInt() + ".." + range.get("second").getAsInt());
                    }
                    if (ranges.isEmpty()) {
                        return Optional.empty();
                    }
                    details.add("time " + String.join("/", ranges));
                }
                case "weather_restriction" -> {
                    String weather = condition.get("weather").getAsString();
                    if (!List.of("clear", "rain", "thunder").contains(weather)) {
                        return Optional.empty();
                    }
                    needsRain |= !weather.equals("clear");
                    details.add(weather + " weather");
                }
                case "percentage_chance" -> {
                    if (condition.get("chance").getAsDouble() <= 0) {
                        return Optional.empty();
                    }
                    details.add("chance-limited catch");
                }
                default -> {
                    // Bait, caught-limit, progression, structure and other special requirements need
                    // their own verified source before a catch can qualify as regional food.
                    return Optional.empty();
                }
            }
        }
        if (!overworld || !water || restrictions.stream().noneMatch(selector -> !selector.includes().isEmpty())) {
            return Optional.empty();
        }
        String rarity = definition.has("rarity") ? definition.get("rarity").getAsString() : "unspecified";
        String note = "Rod catch " + id + " in water, " + rarity
            + (details.isEmpty() ? "" : " (" + String.join(", ", details) + ")");
        var source = new DietCatalog.Source(item, DietCatalog.Method.ROD, List.of(id), Optional.empty(),
            Optional.empty(), List.of(), note, !rarity.equals("common"));
        return Optional.of(new Route(registry, id, source, List.copyOf(restrictions), needsRain));
    }

    private static List<String> strings(JsonArray array) {
        if (array == null) {
            return List.of();
        }
        var values = new ArrayList<String>();
        for (var entry : array) {
            values.add(entry.getAsString());
        }
        return List.copyOf(values);
    }

    record Result(List<Route> routes, List<String> warnings) {
        static final Result EMPTY = new Result(List.of(), List.of());
    }

    record Route(ResourceLocation registry, ResourceLocation id, DietCatalog.Source source,
                 List<Selector> selectors, boolean needsRain) {
        boolean loaded(net.minecraft.core.RegistryAccess access) {
            return access.registry(ResourceKey.createRegistryKey(registry))
                .filter(entries -> entries.containsKey(id)).isPresent();
        }

        boolean matches(Holder.Reference<Biome> biome) {
            return (!needsRain || biome.value().hasPrecipitation())
                && selectors.stream().allMatch(selector -> selector.matches(biome));
        }
    }

    record Selector(List<String> includes, List<String> excludes) {
        boolean matches(Holder.Reference<Biome> biome) {
            return (includes.isEmpty() || includes.stream().anyMatch(value -> matches(value, biome)))
                && excludes.stream().noneMatch(value -> matches(value, biome));
        }

        private static boolean matches(String value, Holder.Reference<Biome> biome) {
            return value.startsWith("#")
                ? biome.is(TagKey.create(Registries.BIOME, ResourceLocation.parse(value.substring(1))))
                : biome.key().location().equals(ResourceLocation.parse(value));
        }
    }
}
