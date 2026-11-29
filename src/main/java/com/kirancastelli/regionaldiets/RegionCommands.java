package com.kirancastelli.regionaldiets;

import com.mojang.brigadier.CommandDispatcher;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

final class RegionCommands {
    private RegionCommands() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("regionaldiet")
            .then(Commands.literal("region").executes(context -> report(context.getSource(), Detail.SUMMARY)))
            .then(Commands.literal("region_info").executes(context -> report(context.getSource(), Detail.GRID)))
            .then(Commands.literal("coverage").executes(context -> report(context.getSource(), Detail.BIOMES))));
    }

    private static int report(CommandSourceStack source, Detail detail) {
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
        var biomes = RegionCoverageData.get(level).coverage(grid, cell);
        long observed = biomes.values().stream().mapToLong(Long::longValue).sum();
        long possible = bounds.possibleSamples();
        long sufficient = Math.ceilDiv(possible, 4);
        String status = observed >= sufficient ? "sufficiently observed" : observed == 0 ? "unobserved (partial)" : "partial";

        message(source, "Cell (" + cell.x() + ", " + cell.z() + ") | " + grid.size() + " x " + grid.size()
            + " blocks | X " + bounds.minX() + ".." + (bounds.maxXExclusive() - 1)
            + " | Z " + bounds.minZ() + ".." + (bounds.maxZExclusive() - 1));
        message(source, "Coverage: " + observed + "/" + possible + " observed biome samples | " + status
            + " | Sufficient at " + sufficient + " samples");
        if (detail == Detail.GRID) {
            message(source, "Grid origin (" + grid.originX() + ", " + grid.originZ() + ")");
        } else if (detail == Detail.BIOMES) {
            biomes.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> message(source, entry.getKey() + ": " + entry.getValue()));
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
