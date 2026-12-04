package com.kirancastelli.regionaldiets;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.biome.Biome;

final class EcologyDataReloadListener extends SimplePreparableReloadListener<EcologyDataReloadListener.Definitions> {
    private static final FileToIdConverter GROUP_FILES = FileToIdConverter.json("regional_diets/ecology_groups");
    private static final FileToIdConverter EXCLUSION_FILES = FileToIdConverter.json("regional_diets/ecology_exclusions");
    private static final FileToIdConverter BIOME_TAG_FILES = FileToIdConverter.json("tags/worldgen/biome");

    private static final FileToIdConverter ANIMAL_FILES = FileToIdConverter.json("regional_diets/animal_rules");
    private static final FileToIdConverter CROP_FILES = FileToIdConverter.json("regional_diets/crop_rules");

    private static final FileToIdConverter DIET_FILES = FileToIdConverter.json("regional_diets/diet_catalogs");

    private final Registry<Biome> biomes;
    private EcologySnapshot snapshot = EcologySnapshot.EMPTY;
    private List<DietCatalog> dietCatalogs = List.of();
    private RodSources.Result rodSources = RodSources.Result.EMPTY;

    EcologyDataReloadListener(Registry<Biome> biomes) {
        this.biomes = biomes;
    }

    EcologySnapshot snapshot() {
        return snapshot;
    }

    List<DietCatalog> dietCatalogs() {
        return dietCatalogs;
    }

    RodSources.Result rodSources() {
        return rodSources;
    }

    @Override
    protected Definitions prepare(ResourceManager resources, ProfilerFiller profiler) {
        var catalogs = readAll(resources, DIET_FILES, DietCatalog.CODEC).values().stream().map(Sourced::value).toList();
        return new Definitions(readAll(resources, GROUP_FILES, EcologyGroup.CODEC),
            readAll(resources, EXCLUSION_FILES, EcologyGroup.Exclusions.CODEC),
            new PackRuleDiagnostics(
                readAll(resources, ANIMAL_FILES, PackRuleDiagnostics.Animal.CODEC).values().stream().map(Sourced::value).toList(),
                readAll(resources, CROP_FILES, PackRuleDiagnostics.Crop.CODEC).values().stream().map(Sourced::value).toList()
            ), catalogs, RodSources.read(resources, catalogs));
    }

    @Override
    protected void apply(Definitions definitions, ResourceManager resources, ProfilerFiller profiler) {
        // The vanilla TagManager has applied its staged results before this listener runs.
        var tags = getContext().getAllTags(Registries.BIOME);
        List<String> warnings = new ArrayList<>();
        Set<ResourceLocation> scopeExclusions = new HashSet<>();
        definitions.exclusions().values().forEach(file -> {
            for (var biome : exactBiomes(file.value().excludeBiomes(), file.source(), "exclude_biomes", warnings)) {
                if (!scopeExclusions.add(biome)) {
                    warnings.add(file.source() + " repeats scope exclusion " + biome);
                }
            }
        });

        Set<ResourceLocation> inspectedTags = new HashSet<>();
        List<EcologySnapshot.Group> groups = new ArrayList<>();
        definitions.groups().forEach((id, file) -> {
            var group = file.value();
            Set<ResourceLocation> members = exactBiomes(group.includeBiomes(), file.source(), "include_biomes", warnings);
            Set<ResourceLocation> exclusions = exactBiomes(group.excludeBiomes(), file.source(), "exclude_biomes", warnings);
            Set<ResourceLocation> seenTags = new HashSet<>();
            for (ResourceLocation tag : group.includeTags()) {
                if (!seenTags.add(tag)) {
                    warnings.add(file.source() + " has duplicate include_tags entry #" + tag);
                    continue;
                }
                inspectTag(tag, resources, tags, inspectedTags, warnings);
                var contents = tags.get(tag);
                if (contents == null) {
                    missing(file.source() + " references unknown or unresolved biome tag #" + tag, true, warnings);
                    continue;
                }
                contents.forEach(holder -> holder.unwrapKey().ifPresent(key -> members.add(key.location())));
            }
            members.removeIf(biome -> {
                if (exclusions.contains(biome) || scopeExclusions.contains(biome)) {
                    warnings.add(file.source() + " includes and excludes " + biome + "; exclusion wins");
                    return true;
                }
                return false;
            });
            groups.add(new EcologySnapshot.Group(id, group, file.source(), Set.copyOf(members), Set.copyOf(exclusions)));
        });
        groups.sort(Comparator.<EcologySnapshot.Group>comparingInt(group -> group.definition().priority()).reversed()
            .thenComparing(group -> group.id().toString()));

        // This snapshot belongs to the new command dispatcher. Failed reloads discard it with that dispatcher.
        snapshot = new EcologySnapshot(List.copyOf(groups), Set.copyOf(scopeExclusions), List.copyOf(warnings), definitions.rules());
        dietCatalogs = definitions.dietCatalogs();
        rodSources = definitions.rodSources();
        warnings.forEach(message -> RegionalDiets.LOGGER.warn("Regional Diets ecology: {}", message));
        if (RegionalDietsConfig.logDataReloads()) {
            RegionalDiets.LOGGER.info("Regional Diets ecology loaded ({} groups, {} warnings)", groups.size(), warnings.size());
        }
    }

    private Set<ResourceLocation> exactBiomes(List<TagEntry> entries, String source, String field, List<String> warnings) {
        Set<ResourceLocation> seen = new HashSet<>();
        Set<ResourceLocation> result = new HashSet<>();
        for (TagEntry entry : entries) {
            var id = entry.getId();
            if (!seen.add(id)) {
                warnings.add(source + " has duplicate " + field + " entry " + id);
            }
            if (biomes.containsKey(id)) {
                result.add(id);
            } else {
                missing(source + " references unknown biome " + id + " in " + field, entry.isRequired(), warnings);
            }
        }
        return result;
    }

    private void inspectTag(ResourceLocation tag, ResourceManager resources,
                            Map<ResourceLocation, Collection<Holder<Biome>>> stagedTags,
                            Set<ResourceLocation> inspected, List<String> warnings) {
        if (!inspected.add(tag)) {
            return;
        }
        var path = BIOME_TAG_FILES.idToFile(tag);
        // Read direct entries for diagnostics. Vanilla's staged tag values remain authoritative for membership.
        Map<TagTarget, SourcedEntry> declarations = new LinkedHashMap<>();
        Map<TagTarget, String> duplicates = new LinkedHashMap<>();
        for (Resource resource : resources.getResourceStack(path)) {
            var source = source(path, resource);
            var definition = decode(TagFile.CODEC, resource, source);
            if (definition.replace()) {
                declarations.clear();
                duplicates.clear();
            }
            for (TagEntry entry : definition.entries()) {
                var key = new TagTarget(entry.getId(), entry.isTag());
                var previous = declarations.get(key);
                if (previous != null) {
                    duplicates.put(key, source + " has duplicate biome tag entry " + entry + " (also in " + previous.source() + ")");
                }
                if (previous == null || entry.isRequired()) {
                    declarations.put(key, new SourcedEntry(entry, source));
                }
            }
            for (TagEntry entry : definition.remove()) {
                var key = new TagTarget(entry.getId(), entry.isTag());
                declarations.remove(key);
                duplicates.remove(key);
            }
        }
        warnings.addAll(duplicates.values());
        for (SourcedEntry value : declarations.values()) {
            var entry = value.entry();
            var id = entry.getId();
            if (entry.isTag()) {
                inspectTag(id, resources, stagedTags, inspected, warnings);
                if (!stagedTags.containsKey(id)) {
                    missing(value.source() + " references unknown or unresolved biome tag #" + id, entry.isRequired(), warnings);
                }
            } else if (!biomes.containsKey(id)) {
                missing(value.source() + " references unknown biome " + id, entry.isRequired(), warnings);
            }
        }
    }

    private static void missing(String message, boolean required, List<String> warnings) {
        if (required) {
            RegionalDiets.LOGGER.warn("Regional Diets ecology: {} (required)", message);
            throw new IllegalStateException(message + " (required)");
        }
        warnings.add(message + " (optional, skipped)");
    }

    private static <T> Map<ResourceLocation, Sourced<T>> readAll(ResourceManager resources, FileToIdConverter files, Codec<T> codec) {
        Map<ResourceLocation, Sourced<T>> result = new TreeMap<>();
        files.listMatchingResources(resources).forEach((path, resource) -> {
            var source = source(path, resource);
            result.put(files.fileToId(path), new Sourced<>(decode(codec, resource, source), source));
        });
        return result;
    }

    private static String source(ResourceLocation path, Resource resource) {
        return path + " [" + resource.sourcePackId() + "]";
    }

    private static <T> T decode(Codec<T> codec, Resource resource, String source) {
        try (var reader = resource.openAsReader()) {
            return codec.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Could not load Regional Diets JSON " + source + ": " + exception.getMessage(), exception);
        }
    }

    record Definitions(Map<ResourceLocation, Sourced<EcologyGroup>> groups,
                       Map<ResourceLocation, Sourced<EcologyGroup.Exclusions>> exclusions,
                       PackRuleDiagnostics rules, List<DietCatalog> dietCatalogs, RodSources.Result rodSources) {
    }

    private record Sourced<T>(T value, String source) {
    }

    private record TagTarget(ResourceLocation id, boolean tag) {
    }

    private record SourcedEntry(TagEntry entry, String source) {
    }
}
