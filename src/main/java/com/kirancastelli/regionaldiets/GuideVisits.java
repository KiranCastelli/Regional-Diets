package com.kirancastelli.regionaldiets;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

final class GuideVisits extends SavedData {
    private static final Factory<GuideVisits> FACTORY = new Factory<>(GuideVisits::new, GuideVisits::load);
    private final Map<Owner, LinkedHashMap<RegionGrid.Cell, Visit>> journals = new HashMap<>();

    static GuideVisits get(ServerPlayer player) {
        return player.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, "regional_diets_journals");
    }

    static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
            && player.level().dimension().equals(Level.OVERWORLD)) {
            var grid = RegionalDietsConfig.regionGrid();
            get(player).touch(player.getUUID(), grid, current(player, grid));
        }
    }

    static RegionGrid.Cell current(ServerPlayer player, RegionGrid grid) {
        return grid.cellAt(player.blockPosition().getX(), player.blockPosition().getZ());
    }

    void touch(UUID player, RegionGrid grid, RegionGrid.Cell cell) {
        var journal = journal(player, grid);
        var last = journal.lastEntry();
        if (last == null || !last.getKey().equals(cell)) {
            journal.putLast(cell, journal.getOrDefault(cell, Visit.DEFAULT));
            setDirty();
        }
    }

    boolean contains(UUID player, RegionGrid grid, RegionGrid.Cell cell) {
        return journal(player, grid).containsKey(cell);
    }

    void edit(UUID player, RegionGrid grid, RegionGrid.Cell cell, String name, boolean home) {
        var journal = journal(player, grid);
        if (!journal.containsKey(cell)) {
            return;
        }
        if (home) {
            journal.replaceAll((key, visit) -> visit.home() ? new Visit(visit.name(), false) : visit);
        }
        journal.put(cell, new Visit(name, home));
        setDirty();
    }

    Visit visit(UUID player, RegionGrid grid, RegionGrid.Cell cell) {
        return journal(player, grid).getOrDefault(cell, Visit.DEFAULT);
    }

    List<RegionGrid.Cell> recent(UUID player, RegionGrid grid) {
        var journal = journal(player, grid);
        var cells = new ArrayList<RegionGrid.Cell>();
        journal.forEach((cell, visit) -> {
            if (visit.home()) {
                cells.add(cell);
            }
        });
        for (var entry : journal.reversed().entrySet()) {
            if (!entry.getValue().home()) {
                cells.add(entry.getKey());
            }
        }
        return cells;
    }

    private LinkedHashMap<RegionGrid.Cell, Visit> journal(UUID player, RegionGrid grid) {
        return journals.computeIfAbsent(new Owner(player, grid.size(), grid.originX(), grid.originZ()), ignored -> new LinkedHashMap<>());
    }

    static GuideVisits load(CompoundTag root, HolderLookup.Provider registries) {
        var data = new GuideVisits();
        for (var raw : root.getList("journals", Tag.TAG_COMPOUND)) {
            var saved = (CompoundTag) raw;
            if (!saved.hasUUID("player") || saved.getInt("size") <= 0) {
                continue;
            }
            var owner = new Owner(saved.getUUID("player"), saved.getInt("size"), saved.getInt("x"), saved.getInt("z"));
            var journal = new LinkedHashMap<RegionGrid.Cell, Visit>();
            for (var rawVisit : saved.getList("cells", Tag.TAG_COMPOUND)) {
                var cell = (CompoundTag) rawVisit;
                journal.put(new RegionGrid.Cell(cell.getLong("x"), cell.getLong("z")),
                    new Visit(cell.getString("name"), cell.getBoolean("home")));
            }
            data.journals.put(owner, journal);
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        var saved = new ListTag();
        journals.forEach((owner, journal) -> {
            var entry = new CompoundTag();
            entry.putUUID("player", owner.player());
            entry.putInt("size", owner.size());
            entry.putInt("x", owner.originX());
            entry.putInt("z", owner.originZ());
            var cells = new ListTag();
            journal.forEach((cell, visit) -> {
                var tag = new CompoundTag();
                tag.putLong("x", cell.x());
                tag.putLong("z", cell.z());
                tag.putString("name", visit.name());
                tag.putBoolean("home", visit.home());
                cells.add(tag);
            });
            entry.put("cells", cells);
            saved.add(entry);
        });
        root.put("journals", saved);
        return root;
    }

    private record Owner(UUID player, int size, int originX, int originZ) { }

    record Visit(String name, boolean home) {
        private static final Visit DEFAULT = new Visit("", false);
    }
}
