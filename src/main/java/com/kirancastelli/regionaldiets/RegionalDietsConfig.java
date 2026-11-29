package com.kirancastelli.regionaldiets;

import net.neoforged.neoforge.common.ModConfigSpec;

final class RegionalDietsConfig {
    static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue LOG_DATA_RELOADS;

    static {
        var builder = new ModConfigSpec.Builder();
        LOG_DATA_RELOADS = builder
            .comment("Log successful Regional Diets data reloads.")
            .define("logDataReloads", true);
        SPEC = builder.build();
    }

    private RegionalDietsConfig() {
    }

    static boolean logDataReloads() {
        return SPEC.isLoaded() ? LOG_DATA_RELOADS.get() : LOG_DATA_RELOADS.getDefault();
    }
}
