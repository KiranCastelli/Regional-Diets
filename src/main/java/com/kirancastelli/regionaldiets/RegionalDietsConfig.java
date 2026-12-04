package com.kirancastelli.regionaldiets;

import net.neoforged.neoforge.common.ModConfigSpec;

final class RegionalDietsConfig {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec REGION_SPEC;
    private static final ModConfigSpec.BooleanValue LOG_DATA_RELOADS;
    private static final ModConfigSpec.IntValue CELL_SIZE;
    private static final ModConfigSpec.IntValue ORIGIN_X;
    private static final ModConfigSpec.IntValue ORIGIN_Z;
    private static final ModConfigSpec.ConfigValue<Integer> SAMPLING_SPACING;

    static {
        var builder = new ModConfigSpec.Builder();
        LOG_DATA_RELOADS = builder
            .comment("Log successful Regional Diets data reloads.")
            .define("logDataReloads", true);
        SPEC = builder.build();

        var serverBuilder = new ModConfigSpec.Builder();
        serverBuilder.push("regions");
        CELL_SIZE = serverBuilder.comment("Width and depth of an Overworld cell in blocks.")
            .defineInRange("cellSize", 1024, 16, Integer.MAX_VALUE);
        ORIGIN_X = serverBuilder.defineInRange("originX", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
        ORIGIN_Z = serverBuilder.defineInRange("originZ", 0, Integer.MIN_VALUE, Integer.MAX_VALUE);
        SAMPLING_SPACING = serverBuilder.comment("Surface sample spacing in blocks.")
            .define("samplingSpacing", RegionGrid.DEFAULT_SPACING,
                value -> value instanceof Integer spacing && (spacing == 4 || spacing == 8 || spacing == 16));
        serverBuilder.pop();
        REGION_SPEC = serverBuilder.build();
    }

    private RegionalDietsConfig() {
    }

    static boolean logDataReloads() {
        return SPEC.isLoaded() ? LOG_DATA_RELOADS.get() : LOG_DATA_RELOADS.getDefault();
    }

    static RegionGrid regionGrid() {
        return REGION_SPEC.isLoaded()
            ? new RegionGrid(CELL_SIZE.get(), ORIGIN_X.get(), ORIGIN_Z.get(), SAMPLING_SPACING.get())
            : new RegionGrid(CELL_SIZE.getDefault(), ORIGIN_X.getDefault(), ORIGIN_Z.getDefault(), SAMPLING_SPACING.getDefault());
    }
}
