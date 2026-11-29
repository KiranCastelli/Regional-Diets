package com.kirancastelli.regionaldiets;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagEntry;

record EcologyGroup(int schemaVersion, String description, int priority, List<ResourceLocation> includeTags,
                    List<TagEntry> includeBiomes, List<TagEntry> excludeBiomes) {
    private static final Codec<Integer> INTEGER = Codec.DOUBLE.comapFlatMap(
        value -> value == (int) value.doubleValue()
            ? DataResult.success(value.intValue())
            : DataResult.error(() -> "Expected a 32-bit integer"),
        Integer::doubleValue
    );
    private static final Codec<Integer> SCHEMA_VERSION = INTEGER.validate(
        value -> value == 1 ? DataResult.success(value) : DataResult.error(() -> "Unsupported ecology schema " + value)
    );
    private static final Codec<String> DESCRIPTION = Codec.STRING.validate(
        value -> value.isBlank() ? DataResult.error(() -> "Expected non-blank text") : DataResult.success(value)
    );
    private static final Codec<ResourceLocation> EXACT_ID = Codec.STRING.comapFlatMap(
        value -> value.indexOf(':') > 0 && !value.endsWith(":")
            ? ResourceLocation.read(value)
            : DataResult.error(() -> "Expected a namespaced resource ID"),
        ResourceLocation::toString
    );
    private static final Codec<TagEntry> BIOME_OBJECT = RecordCodecBuilder.create(instance -> instance.group(
        EXACT_ID.fieldOf("id").forGetter(TagEntry::getId),
        Codec.BOOL.optionalFieldOf("required", true).forGetter(TagEntry::isRequired)
    ).apply(instance, (id, required) -> required ? TagEntry.element(id) : TagEntry.optionalElement(id)));
    private static final Codec<List<TagEntry>> EXACT_BIOMES = Codec.either(EXACT_ID, BIOME_OBJECT).<TagEntry>xmap(
        entry -> entry.map(TagEntry::element, Function.identity()),
        entry -> entry.isRequired() ? Either.left(entry.getId()) : Either.right(entry)
    ).listOf();

    static final Codec<EcologyGroup> CODEC = RecordCodecBuilder.<EcologyGroup>create(instance -> instance.group(
        SCHEMA_VERSION.fieldOf("schema_version").forGetter(EcologyGroup::schemaVersion),
        DESCRIPTION.fieldOf("description").forGetter(EcologyGroup::description),
        INTEGER.optionalFieldOf("priority", 0).forGetter(EcologyGroup::priority),
        EXACT_ID.listOf().optionalFieldOf("include_tags", List.of()).forGetter(EcologyGroup::includeTags),
        EXACT_BIOMES.optionalFieldOf("include_biomes", List.of()).forGetter(EcologyGroup::includeBiomes),
        EXACT_BIOMES.optionalFieldOf("exclude_biomes", List.of()).forGetter(EcologyGroup::excludeBiomes)
    ).apply(instance, EcologyGroup::new)).validate(group -> group.includeTags().isEmpty() && group.includeBiomes().isEmpty()
        ? DataResult.error(() -> "An ecology group needs include_tags or include_biomes")
        : DataResult.success(group));

    record Exclusions(int schemaVersion, String reason, List<TagEntry> excludeBiomes) {
        static final Codec<Exclusions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SCHEMA_VERSION.fieldOf("schema_version").forGetter(Exclusions::schemaVersion),
            DESCRIPTION.fieldOf("reason").forGetter(Exclusions::reason),
            EXACT_BIOMES.fieldOf("exclude_biomes").forGetter(Exclusions::excludeBiomes)
        ).apply(instance, Exclusions::new));
    }
}
