package com.kirancastelli.regionaldiets;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

final class DietCommands {
    private static final int PAGE_SIZE = 8;
    private static final Map<CommandDispatcher<CommandSourceStack>, DietCommands> DISPATCHERS = new java.util.WeakHashMap<>();
    private final EcologyDataReloadListener ecology;
    private DietIndex index;
    private GuideFishGroups fishGroups;
    private Context lastContext;
    private DietAvailability lastMenu;

    private DietCommands(EcologyDataReloadListener ecology) {
        this.ecology = ecology;
    }

    static void register(CommandDispatcher<CommandSourceStack> dispatcher, EcologyDataReloadListener ecology) {
        var commands = new DietCommands(ecology);
        synchronized (DISPATCHERS) {
            DISPATCHERS.put(dispatcher, commands);
        }
        dispatcher.register(Commands.literal("regionaldiet")
            .then(Commands.literal("guide").executes(context -> GuideNetwork.open(context.getSource().getPlayerOrException())))
            .then(Commands.literal("status").executes(context -> commands.status(context.getSource())))
            .then(Commands.literal("pantry").executes(context -> commands.list(context.getSource(), 1, true))
                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                    .executes(context -> commands.list(context.getSource(), IntegerArgumentType.getInteger(context, "page"), true))))
            .then(Commands.literal("menu").executes(context -> commands.list(context.getSource(), 1, false))
                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                    .executes(context -> commands.list(context.getSource(), IntegerArgumentType.getInteger(context, "page"), false))))
            .then(Commands.literal("explain")
                .then(Commands.argument("item", ResourceLocationArgument.id())
                    .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(
                        BuiltInRegistries.ITEM.keySet(), builder))
                    .executes(context -> commands.explain(context.getSource(), ResourceLocationArgument.getId(context, "item")))))
            .then(Commands.literal("food_audit").requires(source -> source.hasPermission(2))
                .executes(context -> commands.audit(context.getSource(), 1))
                .then(Commands.argument("page", IntegerArgumentType.integer(1))
                    .executes(context -> commands.audit(context.getSource(), IntegerArgumentType.getInteger(context, "page"))))));
    }

    static DietCommands forServer(net.minecraft.server.MinecraftServer server) {
        synchronized (DISPATCHERS) {
            return DISPATCHERS.get(server.getCommands().getDispatcher());
        }
    }

    DietIndex index(CommandSourceStack source) {
        if (index == null) {
            // The dispatcher is replaced on a successful reload. Lazy binding observes the applied tags,
            // effective biome modifiers and the new live RecipeManager, including datapack overrides.
            index = DietIndex.build(source.getServer(), ecology.dietCatalogs(), ecology.rodSources());
        }
        return index;
    }

    GuideFishGroups fishGroups(CommandSourceStack source) {
        if (fishGroups == null) {
            fishGroups = GuideFishGroups.load(ecology.dietCatalogs(), index(source));
        }
        return fishGroups;
    }

    Context context(CommandSourceStack source) {
        return context(source, null);
    }

    Context context(CommandSourceStack source, RegionGrid.Cell selected) {
        var level = source.getLevel();
        if (!Level.OVERWORLD.equals(level.dimension())) {
            message(source, "The regional pantry is available in the Overworld.");
            return null;
        }
        var pos = BlockPos.containing(source.getPosition());
        var grid = RegionalDietsConfig.regionGrid();
        var current = grid.cellAt(pos.getX(), pos.getZ());
        var cell = selected == null ? current : selected;
        var composition = RegionCoverageData.get(level).composition(grid, cell, ecology.snapshot());
        if (!cell.equals(current)) {
            return new Context(cell, composition, null, grid.bounds(cell).possibleSamples());
        }
        // Use the ordinary block-biome interpolation, but serve it from loaded chunks only.
        var holder = level.getBiomeManager().withDifferentSource((quartX, quartY, quartZ) -> {
            var chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(QuartPos.toBlock(quartX)),
                SectionPos.blockToSectionCoord(QuartPos.toBlock(quartZ)));
            return chunk == null ? null : chunk.getNoiseBiome(quartX, quartY, quartZ);
        }).getBiome(pos);
        var biome = holder == null ? null : holder.unwrapKey().map(key -> key.location()).orElse(null);
        return new Context(cell, composition, biome, grid.bounds(cell).possibleSamples());
    }

    DietAvailability menu(CommandSourceStack source, Context context) {
        if (context.equals(lastContext)) {
            return lastMenu;
        }
        var habitats = new HashMap<>(context.composition().biomes());
        if (context.currentBiome() != null) {
            habitats.putIfAbsent(context.currentBiome(), 1L);
        }
        lastMenu = DietAvailability.resolve(index(source), habitats);
        lastContext = context;
        return lastMenu;
    }

    private int status(CommandSourceStack source) {
        var context = context(source);
        if (context == null) {
            return 0;
        }
        var menu = menu(source, context);
        message(source, "Cell (" + context.cell().x() + ", " + context.cell().z() + ") | "
            + context.composition().observed() + "/" + context.possible() + " surface samples | "
            + (context.partial() ? "partial survey" : "sufficient survey"));
        var groups = context.composition().groups().stream().limit(3)
            .map(group -> group.id() + " (" + group.tier() + ")").collect(Collectors.joining(", "));
        if (!groups.isEmpty()) {
            message(source, "Observed ecology | " + groups);
        }
        if (context.currentBiome() != null) {
            var nearby = nearby(source, context);
            var here = entries(nearby, entry -> entry.steps() == 0);
            showNames(source, "Gather here (" + context.currentBiome() + ")", here, 6);
            showNames(source, "Prepare from this biome", preparedFoods(nearby), 6);
        }
        showNames(source, "Regional staples", staples(menu), 8);
        message(source, "Use /regionaldiet pantry for sources, /regionaldiet menu for all available foods, or /regionaldiet explain <item>.");
        return 1;
    }

    private int list(CommandSourceStack source, int page, boolean pantry) {
        var context = context(source);
        if (context == null) {
            return 0;
        }
        var menu = menu(source, context);
        var entries = pantry ? entries(menu, entry -> entry.steps() == 0) : foods(menu);
        int start = pageStart(source, entries.size(), page, pantry ? "Ingredients to gather" : "Regional food menu");
        if (start < 0) {
            return 0;
        }
        for (var entry : entries.subList(start, Math.min(start + PAGE_SIZE, entries.size()))) {
            String description;
            if (entry.steps() == 0) {
                description = "gather";
            } else {
                description = entry.isDish() ? "local dish" : "simple preparation";
            }
            var detail = entry.steps() == 0 ? menu.sources().get(entry.item()).stream().map(match ->
                match.rule().method().getSerializedName()).distinct().collect(Collectors.joining(", "))
                : entry.ingredients().stream().distinct().map(ResourceLocation::toString).collect(Collectors.joining(", "));
            var line = name(entry.item()).append(" | " + description + " | " + entry.item());
            if (!detail.isEmpty()) {
                line.append(" | " + detail);
            }
            message(source, line);
        }
        return 1;
    }

    private int explain(CommandSourceStack source, ResourceLocation item) {
        var context = context(source);
        if (context == null) {
            return 0;
        }
        var menu = menu(source, context);
        var entry = menu.available().get(item);
        var routes = index(source).sources().stream().filter(route -> route.rule().item().equals(item)).toList();
        var recipes = index(source).recipes().stream().filter(recipe -> recipe.output().equals(item)).toList();
        if (entry == null && routes.isEmpty() && recipes.isEmpty()) {
            message(source, "No verified regional route for " + item + ".");
            return 0;
        }
        message(source, name(item).append(" | " + item + (entry != null ? " | locally available"
            : context.partial() ? " | local availability unconfirmed (partial survey)" : " | no known local route in this cell")));
        for (var route : menu.sources().getOrDefault(item, List.of())) {
            message(source, route.rule().method().getSerializedName() + " | " + route.rule().evidence()
                + " | " + route.biomes().stream().sorted().map(ResourceLocation::toString).collect(Collectors.joining(", ")));
            if (!route.rule().requires().isEmpty()) {
                message(source, "Uses local " + route.rule().requires());
            }
        }
        if (entry == null && !routes.isEmpty()) {
            message(source, "A catalogued source may need an observed habitat or a prerequisite you can source locally.");
        }
        var ordered = new ArrayList<>(recipes);
        ordered.sort(java.util.Comparator.comparing((DietIndex.Recipe recipe) ->
            DietAvailability.choices(recipe, menu.available()).isEmpty()).thenComparing(DietIndex.Recipe::id));
        for (var recipe : ordered.stream().limit(5).toList()) {
            message(source, "Recipe " + recipe.id() + " (" + recipe.type() + ")");
            var chosen = DietAvailability.choices(recipe, menu.available());
            if (!chosen.isEmpty()) {
                var slots = chosen.stream().collect(Collectors.groupingBy(id -> id, java.util.LinkedHashMap::new, Collectors.counting()));
                slots.forEach((id, count) -> message(source, "  " + id + " local" + (count > 1 ? " (" + count + " slots)" : "")));
            } else {
                if (recipe.distinct()) {
                    message(source, "  This recipe needs a different item in each food slot.");
                }
                for (var slot : recipe.slots().stream().distinct().toList()) {
                    String choices = slot.items().stream().limit(6).map(ResourceLocation::toString).collect(Collectors.joining(" or "));
                    boolean hasLocal = slot.items().stream().anyMatch(menu.available()::containsKey);
                    message(source, "  " + (hasLocal ? "local option in " : context.partial() ? "unconfirmed " : "missing ")
                        + choices + (slot.items().size() > 6 ? " (+" + (slot.items().size() - 6) + " choices)" : ""));
                }
            }
        }
        if (ordered.size() > 5) {
            message(source, (ordered.size() - 5) + " additional supported recipe variants.");
        }
        return 1;
    }

    private int audit(CommandSourceStack source, int page) {
        var index = index(source);
        message(source, index.sources().size() + " active source routes | " + index.recipes().size()
            + " indexed food and processing recipes | " + index.issues().size() + " warnings");
        int start = pageStart(source, index.issues().size(), page, "Catalog warnings");
        if (start < 0) {
            return 0;
        }
        index.issues().subList(start, Math.min(start + PAGE_SIZE, index.issues().size())).forEach(issue -> message(source, issue));
        return 1;
    }

    List<DietAvailability.Entry> preparedFoods(DietAvailability menu) {
        return entries(menu, entry -> entry.steps() > 0 && index.foods().contains(entry.item())
            && !index.intermediates().contains(entry.item()));
    }

    List<DietAvailability.Entry> staples(DietAvailability menu) {
        var prepared = preparedFoods(menu);
        return prepared.isEmpty() ? foods(menu) : prepared;
    }

    DietAvailability nearby(CommandSourceStack source, Context context) {
        return context.currentBiome() == null ? null
            : DietAvailability.resolve(index(source), Map.of(context.currentBiome(), 1L));
    }

    List<DietAvailability.Entry> foods(DietAvailability menu) {
        return entries(menu, entry -> index.foods().contains(entry.item()));
    }

    static List<DietAvailability.Entry> entries(DietAvailability menu, Predicate<DietAvailability.Entry> allowed) {
        return menu.available().values().stream().filter(allowed).sorted(DietAvailability.PREFERENCE).toList();
    }

    private static int pageStart(CommandSourceStack source, int size, int page, String title) {
        int pages = Math.max(1, Math.ceilDiv(size, PAGE_SIZE));
        if (page > pages) {
            message(source, title + " has " + pages + " page(s).");
            return -1;
        }
        message(source, title + " | page " + page + "/" + pages + " | " + size + " entries");
        return (page - 1) * PAGE_SIZE;
    }

    private static void showNames(CommandSourceStack source, String heading, Collection<DietAvailability.Entry> entries, int max) {
        var line = Component.literal(heading + " | ");
        if (entries.isEmpty()) {
            line.append("no confirmed options yet");
        }
        boolean first = true;
        for (var entry : entries.stream().limit(max).toList()) {
            if (!first) {
                line.append(", ");
            }
            first = false;
            line.append(name(entry.item()));
        }
        message(source, line);
    }

    private static net.minecraft.network.chat.MutableComponent name(ResourceLocation item) {
        return Component.translatable(BuiltInRegistries.ITEM.get(item).getDescriptionId());
    }

    private static void message(CommandSourceStack source, String text) {
        message(source, Component.literal(text));
    }

    private static void message(CommandSourceStack source, Component text) {
        source.sendSuccess(() -> text, false);
    }

    record Context(RegionGrid.Cell cell, RegionComposition composition, ResourceLocation currentBiome, long possible) {
        boolean partial() {
            return composition.observed() < Math.ceilDiv(possible, 4L);
        }
    }
}
