package com.kirancastelli.regionaldiets;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

final class RegionalDietsDataReloadListener extends SimplePreparableReloadListener<Integer> {
    private static final ResourceLocation DEFAULTS =
        ResourceLocation.fromNamespaceAndPath(RegionalDiets.MOD_ID, "regional_diets/defaults.json");
    private static final Codec<Integer> SCHEMA_VERSION = Codec.intRange(1, 1).fieldOf("schema_version").codec();

    @Override
    protected Integer prepare(ResourceManager resources, ProfilerFiller profiler) {
        try (var reader = resources.openAsReader(DEFAULTS)) {
            return SCHEMA_VERSION.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Could not load Regional Diets data " + DEFAULTS, exception);
        }
    }

    @Override
    protected void apply(Integer schemaVersion, ResourceManager resources, ProfilerFiller profiler) {
        if (RegionalDietsConfig.logDataReloads()) {
            RegionalDiets.LOGGER.info("Regional Diets data loaded (schema {})", schemaVersion);
        }
    }
}
