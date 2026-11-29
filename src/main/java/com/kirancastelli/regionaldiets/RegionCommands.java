package com.kirancastelli.regionaldiets;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

final class RegionCommands {
    private RegionCommands() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher, Supplier<EcologySnapshot> ecology) {
        dispatcher.register(Commands.literal("regionaldiet")
            .then(Commands.literal("region").executes(context -> report(context.getSource(), Detail.SUMMARY, ecology.get())))
            .then(Commands.literal("region_info").executes(context -> report(context.getSource(), Detail.GRID, ecology.get())))
            .then(Commands.literal("coverage").executes(context -> report(context.getSource(), Detail.BIOMES, ecology.get()))));
    }

    private static int report(CommandSourceStack source, Detail detail, EcologySnapshot ecology) {
        var pos = BlockPos.containing(source.getPosition());
        var level = source.getLevel();
        message(source, "Dimension " + level.dimension().location() + " | Block position (" + pos.getX() + ", "
            + pos.getY() + ", " + pos.getZ() + ")");
        if (!Level.OVERWORLD.equals(level.dimension())) {
            message(source, "Regional cells and biome coverage are available in the Overworld only.");
            return 1;
        }

        var grid = RegionalDietsConfig.regionGrid();
        var cell = grid.cellAt(pos.getX(), pos.getZ());
        var bounds = grid.bounds(cell);
        var composition = RegionCoverageData.get(level).composition(grid, cell, ecology);
        long observed = composition.observed();
        long possible = bounds.possibleSamples();
        long sufficient = Math.ceilDiv(possible, 4);
        String status = observed >= sufficient ? "sufficiently observed" : observed == 0 ? "unobserved (partial)" : "partial";

        message(source, "Cell (" + cell.x() + ", " + cell.z() + ") | " + grid.size() + " x " + grid.size()
            + " blocks | X " + bounds.minX() + ".." + (bounds.maxXExclusive() - 1)
            + " | Z " + bounds.minZ() + ".." + (bounds.maxZExclusive() - 1));
        message(source, "Coverage: " + observed + "/" + possible + " observed biome samples | " + status
            + " | Sufficient at " + sufficient + " samples");
        if (detail == Detail.GRID) {
            message(source, "Grid origin (" + grid.originX() + ", " + grid.originZ() + ") | Sample spacing " + grid.spacing());
        }
        message(source, "Observed biomes: " + (composition.biomes().isEmpty() ? "none"
            : composition.biomes().entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + " (" + entry.getValue() + ")").collect(Collectors.joining(", "))));
        if (composition.groups().isEmpty()) {
            message(source, "Ecology composition: no classified samples");
        }
        for (var group : composition.groups()) {
            message(source, String.format(Locale.ROOT, "%s | %s | %.1f%% (%d/%d observed samples)",
                group.id(), group.tier(), 100.0 * group.samples() / observed, group.samples(), observed));
        }
        if (detail == Detail.BIOMES && composition.unclassified() > 0) {
            message(source, "Observed samples without an ecology group: " + composition.unclassified());
        }
        return 1;
    }

    private static void message(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }

    private enum Detail {
        SUMMARY, GRID, BIOMES
    }
}
