package com.kirancastelli.regionaldiets;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

final class GuideViews {
    static CompoundTag snapshot(ServerPlayer player, DietCommands diet, RegionGrid grid, GuideVisits visits,
                                RegionGrid.Cell cell, RegionGrid.Cell current, GuideNetwork.Request request) {
        var owner = player.getUUID();
        var result = region(cell, visits.visit(owner, grid, cell));
        result.put("current", region(current, visits.visit(owner, grid, current)));
        var recent = visits.recent(owner, grid);
        result.put("recent", tags(recent.stream().filter(region -> !region.equals(current)).limit(6).toList(),
            region -> region(region, visits.visit(owner, grid, region))));
        int view = Math.clamp(request.view(), GuideNetwork.GATHER, GuideNetwork.DELICACIES);
        result.putInt("view", view);
        var source = player.createCommandSourceStack();
        var context = diet.context(source, cell);
        var composition = context.composition();
        result.putLong("observed", composition.observed());
        result.putLong("possible", context.possible());
        result.putBoolean("partial", context.partial());
        if (context.currentBiome() != null) {
            result.putString("biome", context.currentBiome().toString());
        }
        switch (view) {
            case GuideNetwork.INDEX -> result.put("rows", tags(page(result, recent, request.page(), 8),
                region -> region(region, visits.visit(owner, grid, region))));
            case GuideNetwork.SURVEY -> {
                var bounds = grid.bounds(cell);
                result.putLongArray("bounds", new long[] {bounds.minX(), bounds.minZ(), bounds.maxXExclusive() - 1, bounds.maxZExclusive() - 1});
                var habitats = composition.biomes().entrySet().stream()
                    .sorted(Map.Entry.<ResourceLocation, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                    .toList();
                result.put("rows", tags(page(result, habitats, request.page(), 6), habitat -> {
                    var row = new CompoundTag();
                    row.putString("id", habitat.getKey().toString());
                    row.putLong("samples", habitat.getValue());
                    return row;
                }));
                result.put("groups", tags(composition.groups().stream().limit(3).toList(), group -> {
                    var row = new CompoundTag();
                    row.putString("id", group.id().toString());
                    row.putString("tier", group.tier());
                    return row;
                }));
            }
            case GuideNetwork.MAP -> map(result, player, grid, cell, current, context, diet, request);
            default -> foods(result, diet, source, context, request, view);
        }
        return result;
    }

    private static void map(CompoundTag result, ServerPlayer player, RegionGrid grid, RegionGrid.Cell cell,
                            RegionGrid.Cell current, DietCommands.Context context, DietCommands diet,
                            GuideNetwork.Request request) {
        var survey = RegionCoverageData.get(player.serverLevel()).surveyMap(grid, cell);
        var bounds = grid.bounds(cell);
        result.putInt("size", survey.size());
        result.putIntArray("pixels", survey.pixels());
        result.put("palette", tags(survey.palette(), GuideViews::id));
        if (cell.equals(current)) {
            result.putDouble("player_x", (player.getX() - bounds.minX()) / grid.size());
            result.putDouble("player_z", (player.getZ() - bounds.minZ()) / grid.size());
        }
        var selected = ResourceLocation.tryParse(request.item());
        if (selected != null && context.composition().biomes().containsKey(selected)) {
            result.putString("selected_biome", selected.toString());
            var source = player.createCommandSourceStack();
            var biomeMenu = DietAvailability.resolve(diet.index(source), Map.of(selected, 1L));
            var sources = diet.fishGroups(source).rows(biomeMenu);
            result.put("rows", tags(page(result, sources, request.page(), 8), row -> gather(row, false)));
        }
    }

    private static void foods(CompoundTag result, DietCommands diet, net.minecraft.commands.CommandSourceStack source,
                              DietCommands.Context context, GuideNetwork.Request request, int view) {
        var menu = diet.menu(source, context);
        var nearby = diet.nearby(source, context);
        var fish = diet.fishGroups(source);
        var here = nearby == null ? List.<GuideFishGroups.Row>of() : fish.rows(nearby);
        result.putInt("here_total", here.size());
        result.put("here", tags(here.stream().limit(8).toList(), row -> gather(row, true)));
        result.put("staples", tags(diet.staples(menu).stream().limit(8).toList(), GuideViews::food));

        // Group display rows before paging; the pantry and recipe resolver retain exact ingredient IDs.
        boolean nearbyView = view == GuideNetwork.NEARBY;
        var gather = view == GuideNetwork.GATHER || request.item().startsWith("#region/")
            ? fish.rows(menu) : List.<GuideFishGroups.Row>of();
        var delicacies = List.<RegionalDelicacies.Selection>of();
        if (view == GuideNetwork.GATHER || nearbyView) {
            var rows = nearbyView ? here : gather;
            result.put("rows", tags(page(result, rows, request.page(), 16), row -> gather(row, nearbyView)));
        } else {
            if (view == GuideNetwork.DELICACIES) {
                delicacies = RegionalFoodRoles.delicacySelections(diet, source, context, menu);
            }
            var entries = view == GuideNetwork.DELICACIES ? delicacies.stream().map(RegionalDelicacies.Selection::entry).toList()
                : diet.foods(menu).stream().filter(entry -> entry.steps() > 0
                    && entry.isDish() == (view == GuideNetwork.COOK))
                    .sorted(Comparator.comparingInt(DietAvailability.Entry::steps).thenComparing(DietAvailability.PREFERENCE)).toList();
            result.put("rows", tags(page(result, entries, request.page(), 16), GuideViews::food));
        }
        if (request.item().startsWith("#")) {
            boolean currentBiome = request.item().startsWith("#here/");
            var options = currentBiome ? here : gather;
            options.stream().filter(row -> row.group() != null && row.key(currentBiome).equals(request.item()))
                .findFirst().ifPresent(row -> {
                    var sheet = gather(row, currentBiome);
                    sheet.put("members", tags(row.members(), GuideViews::id));
                    result.put("detail", sheet);
                });
            return;
        }
        var selected = ResourceLocation.tryParse(request.item());
        if (selected != null && menu.available().containsKey(selected)) {
            var description = detail(menu, menu.available().get(selected));
            for (var delicacy : delicacies) {
                if (delicacy.entry().item().equals(selected)) {
                    description = detail(menu, delicacy.entry());
                    description.putString("distinction", delicacy.reason());
                    break;
                }
            }
            result.put("detail", description);
        }
    }

    private static CompoundTag detail(DietAvailability menu, DietAvailability.Entry entry) {
        var detail = food(entry);
        detail.put("sources", tags(menu.sources().getOrDefault(entry.item(), List.of()).stream().limit(12).toList(), match -> {
            var tag = new CompoundTag();
            tag.putString("method", match.rule().method().getSerializedName());
            var note = match.rule().evidence();
            tag.putString("note", note.length() > 384 ? note.substring(0, 381) + "…" : note);
            tag.put("habitats", tags(match.biomes().stream().sorted().limit(16).toList(), GuideViews::id));
            tag.put("inputs", tags(match.rule().requires().stream().limit(32).toList(), GuideViews::id));
            return tag;
        }));
        detail.put("inputs", tags(entry.ingredients().stream().limit(64).toList(), GuideViews::id));
        if (entry.recipe() != null) {
            detail.putString("recipe", entry.recipe().id().toString());
            detail.putString("station", entry.recipe().type().toString());
        }
        return detail;
    }

    private static CompoundTag gather(GuideFishGroups.Row row, boolean nearby) {
        var tag = id(row.icon());
        if (row.group() != null) {
            tag.putString("fish_group", row.group().getPath());
            tag.putString("key", row.key(nearby));
        }
        return tag;
    }

    private static CompoundTag food(DietAvailability.Entry entry) {
        var tag = id(entry.item());
        tag.putInt("steps", entry.steps());
        return tag;
    }

    private static CompoundTag id(ResourceLocation id) {
        var tag = new CompoundTag();
        tag.putString("id", id.toString());
        return tag;
    }

    private static CompoundTag region(RegionGrid.Cell cell, GuideVisits.Visit visit) {
        var tag = new CompoundTag();
        tag.putLong("x", cell.x());
        tag.putLong("z", cell.z());
        tag.putString("name", visit.name());
        tag.putBoolean("home", visit.home());
        return tag;
    }

    private static <T> List<T> page(CompoundTag result, List<T> items, int requested, int limit) {
        int pages = Math.max(1, Math.ceilDiv(items.size(), limit));
        int page = Math.clamp(requested, 0, pages - 1);
        result.putInt("page", page);
        result.putInt("pages", pages);
        result.putInt("total", items.size());
        return items.subList(page * limit, Math.min(items.size(), (page + 1) * limit));
    }

    private static <T> ListTag tags(List<T> values, Function<T, CompoundTag> encode) {
        var tags = new ListTag();
        values.forEach(value -> tags.add(encode.apply(value)));
        return tags;
    }
}
