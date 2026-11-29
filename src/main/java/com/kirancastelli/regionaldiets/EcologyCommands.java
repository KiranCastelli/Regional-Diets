package com.kirancastelli.regionaldiets;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.Collection;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

final class EcologyCommands {
    private EcologyCommands() {
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher, Supplier<EcologySnapshot> snapshot) {
        dispatcher.register(Commands.literal("regionaldiet")
            .then(Commands.literal("ecology")
                .executes(context -> overview(context.getSource(), snapshot.get()))
                .then(Commands.argument("group", StringArgumentType.greedyString())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(
                        snapshot.get().groups().stream().map(EcologySnapshot.Group::id), builder))
                    .executes(context -> describe(context.getSource(), snapshot.get(),
                        StringArgumentType.getString(context, "group")))))
            .then(Commands.literal("diagnose")
                .requires(source -> source.hasPermission(2))
                .executes(context -> diagnose(context.getSource(), snapshot.get()))));
    }

    private static int overview(CommandSourceStack source, EcologySnapshot snapshot) {
        message(source, "Ecology groups (" + snapshot.groups().size() + "): "
            + snapshot.groups().stream().map(group -> group.id().toString()).collect(Collectors.joining(", ")));
        source.getLevel().getBiome(BlockPos.containing(source.getPosition())).unwrapKey().ifPresent(key -> {
            var biome = key.location();
            var memberships = snapshot.groups().stream().filter(group -> group.biomes().contains(biome)).toList();
            var result = memberships.isEmpty()
                ? (snapshot.scopeExclusions().contains(biome) ? "excluded" : "unmapped")
                : memberships.stream().map(group -> group.id().toString()).collect(Collectors.joining(", "))
                    + " (preferred: " + memberships.getFirst().id() + ")";
            message(source, "Current biome " + biome + ": " + result);
        });
        return 1;
    }

    private static int describe(CommandSourceStack source, EcologySnapshot snapshot, String name) {
        var id = ResourceLocation.tryParse(name.contains(":") ? name : "regional_ecology:" + name);
        for (var group : snapshot.groups()) {
            if (group.id().equals(id)) {
                message(source, id + " (priority " + group.definition().priority() + "): " + group.definition().description());
                message(source, "Definition: " + group.source());
                message(source, "Biomes (" + group.biomes().size() + "): " + ids(group.biomes()));
                message(source, "Group exclusions: " + ids(group.exclusions()));
                return 1;
            }
        }
        source.sendFailure(Component.literal("Unknown ecology group: " + name));
        return 0;
    }

    private static int diagnose(CommandSourceStack source, EcologySnapshot snapshot) {
        var memberships = snapshot.groups().stream().flatMap(group -> group.biomes().stream())
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
        long overlaps = memberships.values().stream().filter(count -> count > 1).count();
        message(source, "Ecology: " + snapshot.groups().size() + " groups, " + memberships.size() + " mapped biomes, "
            + overlaps + " with overlapping memberships, " + snapshot.warnings().size() + " warnings.");
        message(source, "Scope exclusions: " + ids(snapshot.scopeExclusions()));
        snapshot.warnings().forEach(warning -> message(source, warning));
        snapshot.rules().report(source);
        return 1;
    }

    private static String ids(Collection<ResourceLocation> ids) {
        return ids.isEmpty() ? "none" : ids.stream().map(ResourceLocation::toString).sorted()
            .collect(Collectors.joining(", "));
    }

    private static void message(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }
}
