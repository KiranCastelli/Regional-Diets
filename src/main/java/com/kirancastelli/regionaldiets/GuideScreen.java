package com.kirancastelli.regionaldiets;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

final class GuideScreen extends Screen {
    private static final int MAP_X = 136;
    private static final int MAP_Y = 58;
    private static final int MAP_SIZE = 148;
    private static final int WIDTH = 452;
    private static final int HEIGHT = 238;
    private static final int INK = 0xff30271f;
    private static final int MUTED = 0xff65543f;
    private static final int GREEN = 0xff344a34;
    private static final int BRASS = 0xff8c5b2b;
    private static final int CREAM = 0xffffe8b8;
    private static final ResourceLocation PAPER = ResourceLocation.fromNamespaceAndPath(
        RegionalDiets.MOD_ID, "textures/gui/field_guide.png");

    private final List<Control> controls = new ArrayList<>();
    private final ArrayDeque<String> detailHistory = new ArrayDeque<>();
    private CompoundTag data;
    private int focus = -1;
    private int detailScroll;
    private int detailMax;
    private int elapsed;
    private int waiting;
    private float scale;
    private int left;
    private int top;
    private int pointerX;
    private int pointerY;
    private Component hoverTip;
    private EditBox edit;

    private GuideScreen(CompoundTag snapshot) {
        super(label("title"));
        data = snapshot;
    }

    static void receive(GuideNetwork.Response response) {
        var client = Minecraft.getInstance();
        if (response.open()) {
            client.setScreen(new GuideScreen(response.snapshot()));
        } else if (client.screen instanceof GuideScreen guide) {
            var next = response.snapshot();
            if (!cell(guide.data).equals(cell(next)) || !guide.detailId().equals(rowKey(next.getCompound("detail")))) {
                guide.detailScroll = 0;
            }
            guide.data = next;
            guide.waiting = 0;
        }
    }

    @Override
    protected void init() {
        scale = Math.min(1, Math.min((width - 8f) / WIDTH, (height - 8f) / HEIGHT));
        left = (width - Math.round(WIDTH * scale)) / 2;
        top = (height - Math.round(HEIGHT * scale)) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (waiting > 0) {
            waiting--;
        }
        if (++elapsed >= 100 && edit == null && waiting == 0) {
            send(cell(data), view(), page(), selection(), false, "", false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderTransparentBackground(graphics);
        pointerX = localX(mouseX);
        pointerY = localY(mouseY);
        controls.clear();
        hoverTip = null;
        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.blit(PAPER, 0, 0, 0f, 0f, WIDTH, HEIGHT, WIDTH, HEIGHT);
        renderRail(graphics);
        renderHeader(graphics);
        if (view() == GuideNetwork.INDEX) {
            renderIndex(graphics);
        } else if (view() == GuideNetwork.SURVEY) {
            renderSurvey(graphics);
        } else if (view() == GuideNetwork.MAP) {
            renderMap(graphics);
        } else {
            renderFoods(graphics);
        }
        renderPager(graphics);
        if (view() == GuideNetwork.MAP) {
            renderMapDetails(graphics);
        } else {
            renderDetails(graphics, delta);
        }
        graphics.pose().popPose();
        if (hoverTip != null) {
            graphics.renderTooltip(font, font.split(hoverTip, Math.min(185, width - 18)), mouseX, mouseY);
        }
    }

    private void renderRail(GuiGraphics g) {
        write(g, label("title"), 15, 19, 76, CREAM);
        var current = data.getCompound("current");
        tab(g, 14, 40, 78, label("current"), cell(data).equals(cell(current)) && view() != GuideNetwork.INDEX,
            true, () -> navigate(cell(current), GuideNetwork.GATHER));
        int y = 67;
        for (var raw : data.getList("recent", Tag.TAG_COMPOUND)) {
            var region = (CompoundTag) raw;
            tab(g, 14, y, 78, regionName(region), cell(region).equals(cell(data)) && view() != GuideNetwork.INDEX,
                true, () -> navigate(cell(region), GuideNetwork.GATHER));
            y += 21;
        }
        tab(g, 14, 205, 78, label("regions"), view() == GuideNetwork.INDEX, true,
            () -> navigate(cell(data), GuideNetwork.INDEX));
    }

    private void renderHeader(GuiGraphics g) {
        var heading = view() == GuideNetwork.INDEX ? label("regions") : regionName(data);
        write(g, heading, 107, 15, 103, INK);
        if (view() == GuideNetwork.INDEX) {
            write(g, label("visited"), 107, 32, 200, MUTED);
            return;
        }
        tab(g, 214, 10, 36, label("map"), view() == GuideNetwork.MAP, false,
            () -> navigate(cell(data), view() == GuideNetwork.MAP ? GuideNetwork.GATHER : GuideNetwork.MAP));
        tab(g, 254, 10, 55, label("survey"), view() == GuideNetwork.SURVEY, false,
            () -> navigate(cell(data), view() == GuideNetwork.SURVEY ? GuideNetwork.GATHER : GuideNetwork.SURVEY));
        long count = data.getLong("observed");
        long possible = data.getLong("possible");
        write(g, label(data.getBoolean("partial") ? "partial" : "surveyed", count, possible), 107, 32, 202, MUTED);
        g.fill(107, 45, 309, 49, 0xffbf9f73);
        if (count > 0 && possible > 0) {
            g.fill(107, 45, 107 + Math.clamp(Math.round(count * 202f / possible), 1, 202), 49, GREEN);
        }
    }

    private void renderFoods(GuiGraphics g) {
        String currentBiome = data.getString("biome");
        var id = currentBiome.isEmpty() ? null : ResourceLocation.tryParse(currentBiome);
        write(g, id == null ? label("gather_here") : label("gather_in", biome(id)), 107, 57, 159, GREEN);
        if (data.getInt("here_total") > 8 || view() == GuideNetwork.NEARBY) {
            tab(g, 267, 52, 42, label("nearby"), view() == GuideNetwork.NEARBY, false,
                () -> navigate(cell(data), view() == GuideNetwork.NEARBY ? GuideNetwork.GATHER : GuideNetwork.NEARBY));
        }
        if (id == null) {
            write(g, label("past_region"), 107, 78, 201, MUTED);
        } else {
            icons(g, data.getList("here", Tag.TAG_COMPOUND), 73, true);
        }
        var staples = label("staples");
        if (pointerX >= 107 && pointerX < 107 + font.width(staples) && pointerY >= 99 && pointerY < 110) {
            hoverTip = label("staples_info");
        }
        write(g, staples, 107, 101, 204, GREEN);
        icons(g, data.getList("staples", Tag.TAG_COMPOUND), 115, true);
        tab(g, 107, 140, 44, label("gather"), view() == GuideNetwork.GATHER,
            false, () -> navigate(cell(data), GuideNetwork.GATHER));
        tab(g, 154, 140, 57, label("prepare"), view() == GuideNetwork.PREPARE,
            false, () -> navigate(cell(data), GuideNetwork.PREPARE));
        tab(g, 214, 140, 34, label("cook"), view() == GuideNetwork.COOK,
            false, () -> navigate(cell(data), GuideNetwork.COOK));
        tab(g, 251, 140, 59, label("delicacies"), view() == GuideNetwork.DELICACIES,
            false, () -> navigate(cell(data), GuideNetwork.DELICACIES));
        if (view() == GuideNetwork.DELICACIES) {
            write(g, label("regional_delicacies"), 107, 163, 201, GREEN);
            icons(g, data.getList("rows", Tag.TAG_COMPOUND), 180, false);
        } else {
            icons(g, data.getList("rows", Tag.TAG_COMPOUND), 160, false);
        }
    }

    private void icons(GuiGraphics g, ListTag rows, int y, boolean compact) {
        if (rows.isEmpty()) {
            write(g, label("empty"), 107, y + 6, 201, MUTED);
        }
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.getCompound(i);
            String id = row.getString("id");
            var item = item(id);
            if (item.isEmpty()) {
                continue;
            }
            int x = 107 + 25 * (i % 8);
            boolean staged = !compact && (view() == GuideNetwork.PREPARE || view() == GuideNetwork.COOK
                || view() == GuideNetwork.DELICACIES);
            int yy = y + (staged ? 26 : 23) * (i / 8);
            int height = staged ? 25 : 21;
            String key = rowKey(row);
            var tip = rowTitle(row, item).copy();
            if (row.contains("fish_group")) {
                tip.append(" · ").append(fishRarity(row));
            } else {
                tip.append(" (" + ResourceLocation.parse(id).getNamespace() + ")");
            }
            if (staged) {
                tip.append(" · ").append(label("stage", row.getInt("steps") + 1));
            }
            boolean active = control(x, yy, 22, height, tip, () -> inspect(key));
            frame(g, x, yy, 22, height, active || key.equals(detailId()) ? BRASS : 0xffac9068,
                key.equals(detailId()) ? 0xfffce5a4 : 0xffe6ce9e);
            g.renderItem(item, x + 3, yy + (staged ? 1 : 2));
            if (row.contains("fish_group")) {
                int rarityColor = switch (row.getString("fish_group")) {
                    case "uncommon" -> 0xff558344;
                    case "rare" -> 0xff3d6c9b;
                    case "epic" -> 0xff8a5592;
                    case "legendary" -> 0xffaa6818;
                    default -> MUTED;
                };
                g.fill(x + 16, yy + 15, x + 21, yy + 20, CREAM);
                g.fill(x + 17, yy + 16, x + 20, yy + 19, rarityColor);
            }
            if (staged) {
                String stage = Integer.toString(row.getInt("steps") + 1);
                int numberWidth = font.width(stage);
                g.pose().pushPose();
                g.pose().translate(x + 11 - numberWidth * 0.375f, yy + 17, 0);
                g.pose().scale(0.75f, 0.75f, 1);
                g.drawString(font, stage, 0, 0, GREEN, false);
                g.pose().popPose();
            }
        }
    }

    private void renderMap(GuiGraphics g) {
        frame(g, MAP_X - 1, MAP_Y - 1, MAP_SIZE + 2, MAP_SIZE + 2, BRASS, 0xffc7b695);
        int size = data.getInt("size");
        var pixels = data.getIntArray("pixels");
        if (size <= 0 || pixels.length != size * size) {
            return;
        }
        var palette = data.getList("palette", Tag.TAG_COMPOUND);
        var colors = new int[palette.size() + 1];
        int selected = 0;
        for (int i = 1; i < colors.length; i++) {
            String id = palette.getCompound(i - 1).getString("id");
            colors[i] = 0xff000000 | java.awt.Color.HSBtoRGB(Math.floorMod(id.hashCode(), 360) / 360f, 0.46f, 0.72f);
            if (id.equals(selection())) {
                selected = i;
            }
        }
        for (int z = 0; z < size; z++) {
            int start = 0;
            while (start < size) {
                int index = pixels[z * size + start];
                int end = start + 1;
                while (end < size && pixels[z * size + end] == index) {
                    end++;
                }
                if (index > 0 && index < colors.length) {
                    g.fill(MAP_X + start * MAP_SIZE / size, MAP_Y + z * MAP_SIZE / size,
                        MAP_X + end * MAP_SIZE / size, MAP_Y + (z + 1) * MAP_SIZE / size,
                        index == selected ? colors[index] | 0x00303030 : colors[index]);
                }
                start = end;
            }
        }
        write(g, Component.literal("N"), 119, 60, 12, GREEN);
        if (data.contains("player_x")) {
            int x = MAP_X + Math.clamp((int) (data.getDouble("player_x") * MAP_SIZE), 1, MAP_SIZE - 2);
            int z = MAP_Y + Math.clamp((int) (data.getDouble("player_z") * MAP_SIZE), 1, MAP_SIZE - 2);
            g.fill(x - 2, z - 2, x + 3, z + 3, INK);
            g.fill(x - 1, z - 1, x + 2, z + 2, CREAM);
        }
        if (insideMap(pointerX, pointerY)) {
            var id = mapBiomeAt(pointerX, pointerY);
            var caption = id.isEmpty() ? label("unsurveyed") : biome(ResourceLocation.parse(id));
            hoverTip = caption;
        }
    }

    private boolean insideMap(int x, int z) {
        return x >= MAP_X && x < MAP_X + MAP_SIZE && z >= MAP_Y && z < MAP_Y + MAP_SIZE;
    }

    private String mapBiomeAt(int mouseX, int mouseY) {
        int size = data.getInt("size");
        var pixels = data.getIntArray("pixels");
        if (size <= 0 || pixels.length != size * size) {
            return "";
        }
        int x = ((mouseX - MAP_X + 1) * size - 1) / MAP_SIZE;
        int z = ((mouseY - MAP_Y + 1) * size - 1) / MAP_SIZE;
        int index = pixels[z * size + x];
        var palette = data.getList("palette", Tag.TAG_COMPOUND);
        return index > 0 && index <= palette.size() ? palette.getCompound(index - 1).getString("id") : "";
    }

    private void renderMapDetails(GuiGraphics g) {
        write(g, label("map_title"), 326, 16, 110, GREEN);
        var selected = selection().isEmpty() ? null : ResourceLocation.tryParse(selection());
        if (selected == null) {
            note(g, label("map_hint"), 326, 36, 108, 8);
            note(g, label("map_marker"), 326, 110, 108, 6);
            return;
        }
        note(g, biome(selected), 326, 35, 108, 3);
        write(g, label("gather"), 326, 72, 110, GREEN);
        int y = 87;
        for (var raw : data.getList("rows", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag) raw;
            var stack = item(row.getString("id"));
            if (!stack.isEmpty()) {
                var title = row.contains("fish_group") ? label("fish_group.short", fishRarity(row)) : stack.getHoverName();
                tab(g, 326, y, 109, title, false, false, () -> {
                    detailHistory.clear();
                    send(cell(data), GuideNetwork.GATHER, 0, rowKey(row), false, "", false);
                });
                y += 16;
            }
        }
        if (y == 87) {
            note(g, label("empty"), 326, y, 108, 4);
        }
    }

    private void renderIndex(GuiGraphics g) {
        int y = 48;
        for (var raw : data.getList("rows", Tag.TAG_COMPOUND)) {
            var region = (CompoundTag) raw;
            var name = regionName(region).copy();
            if (!region.getString("name").isEmpty()) {
                name.append("  ·  ").append(coordinates(region));
            }
            tab(g, 107, y, 202, name, cell(region).equals(cell(data)), false,
                () -> navigate(cell(region), GuideNetwork.GATHER));
            y += 19;
        }
    }

    private void renderSurvey(GuiGraphics g) {
        write(g, label("observed_biomes"), 107, 56, 203, GREEN);
        int y = 72;
        for (var raw : data.getList("rows", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag) raw;
            var name = biome(ResourceLocation.parse(row.getString("id")));
            write(g, name, 108, y, 157, INK);
            write(g, Component.literal(Long.toString(row.getLong("samples"))), 270, y, 36, MUTED);
            y += 13;
        }
        if (y == 72) {
            write(g, label("no_samples"), 108, y, 200, MUTED);
        }
        write(g, label("ecology"), 107, 157, 203, GREEN);
        y = 171;
        for (var raw : data.getList("groups", Tag.TAG_COMPOUND)) {
            var row = (CompoundTag) raw;
            write(g, label("group", human(row.getString("id")), label(row.getString("tier"))), 108, y, 201, INK);
            y += 12;
        }
    }

    private void renderPager(GuiGraphics g) {
        int pages = data.getInt("pages");
        if (pages <= 1) {
            return;
        }
        write(g, label("page", page() + 1, pages), 184, 218, 75, MUTED);
        if (page() > 0) {
            tab(g, 107, 213, 29, Component.literal("‹"), false, false, () -> changePage(-1));
        }
        if (page() + 1 < pages) {
            tab(g, 280, 213, 29, Component.literal("›"), false, false, () -> changePage(1));
        }
    }

    private void renderDetails(GuiGraphics g, float delta) {
        if (edit != null) {
            write(g, label("rename"), 326, 16, 110, GREEN);
            edit.render(g, pointerX, pointerY, delta);
            tab(g, 326, 60, 53, label("save"), false, false, this::saveName);
            tab(g, 382, 60, 53, label("cancel"), false, false, () -> edit = null);
            return;
        }
        var detail = data.getCompound("detail");
        String id = detail.getString("id");
        if (id.isEmpty()) {
            write(g, label("field_notes"), 326, 16, 110, GREEN);
            note(g, label("inspect_hint"), 326, 35, 108, 6);
            note(g, label("survey_hint"), 326, 109, 108, 7);
            tab(g, 326, 184, 109, label("rename"), false, false, this::beginEdit);
            tab(g, 326, 205, 109, label(data.getBoolean("home") ? "unpin" : "pin"), data.getBoolean("home"), false,
                () -> send(cell(data), view(), page(), "", true, data.getString("name"), !data.getBoolean("home")));
            return;
        }
        var stack = item(id);
        g.renderItem(stack, 326, 12);
        write(g, rowTitle(detail, stack), 347, 13, 88, INK);
        write(g, detail.contains("fish_group") ? fishRarity(detail) : Component.literal(ResourceLocation.parse(id).getNamespace()),
            347, 25, 88, MUTED);
        var lines = new ArrayList<DetailLine>();
        if (detail.contains("fish_group")) {
            lines.add(new DetailLine(label("fish_group.choose"), GREEN, ""));
            addInputs(lines, detail.getList("members", Tag.TAG_COMPOUND));
        }
        for (var raw : detail.getList("sources", Tag.TAG_COMPOUND)) {
            var source = (CompoundTag) raw;
            lines.add(new DetailLine(label("method." + source.getString("method")), GREEN, ""));
            lines.add(new DetailLine(Component.literal(source.getString("note")), INK, ""));
            for (var habitat : source.getList("habitats", Tag.TAG_COMPOUND)) {
                lines.add(new DetailLine(biome(ResourceLocation.parse(((CompoundTag) habitat).getString("id"))), MUTED, ""));
            }
            addInputs(lines, source.getList("inputs", Tag.TAG_COMPOUND));
        }
        String distinction = detail.getString("distinction");
        if (!distinction.isEmpty()) {
            lines.addFirst(new DetailLine(label("delicacy." + distinction), GREEN, ""));
        }
        String recipe = detail.getString("recipe");
        if (!recipe.isEmpty()) {
            var type = ResourceLocation.parse(detail.getString("station"));
            String key = "guide.regional_diets.station." + type.toLanguageKey();
            lines.add(new DetailLine(Component.translatableWithFallback(key, human(type.toString())), GREEN, ""));
            addInputs(lines, detail.getList("inputs", Tag.TAG_COMPOUND));
            lines.add(new DetailLine(label("supplies"), MUTED, ""));
        }
        detailContent(g, lines);
        tab(g, 326, 211, 51, label(detailHistory.isEmpty() ? "close" : "back"), false, false, this::previousDetail);
        if (detailMax > 0) {
            if (detailScroll > 0) {
                tab(g, 385, 211, 23, Component.literal("↑"), false, false, () -> scrollDetail(-3));
            }
            if (detailScroll < detailMax) {
                tab(g, 412, 211, 23, Component.literal("↓"), false, false, () -> scrollDetail(3));
            }
        }
    }

    private void addInputs(List<DetailLine> lines, ListTag tags) {
        var slots = new java.util.LinkedHashMap<String, Integer>();
        for (var raw : tags) {
            slots.merge(((CompoundTag) raw).getString("id"), 1, Integer::sum);
        }
        slots.forEach((id, count) -> lines.add(new DetailLine(
            Component.literal("› " + (count > 1 ? count + "× " : "")).append(item(id).getHoverName()), BRASS, id)));
    }

    private void detailContent(GuiGraphics g, List<DetailLine> lines) {
        int lineNumber = 0;
        for (var line : lines) {
            var wrapped = font.split(line.text(), 107);
            for (var part : wrapped) {
                int row = lineNumber++ - detailScroll;
                if (row >= 0 && row < 15) {
                    int y = 44 + row * 10;
                    if (!line.item().isEmpty() && control(325, y - 1, 110, 10, line.text(), () -> inspect(line.item()))) {
                        g.fill(325, y - 1, 435, y + 9, 0xfff6e1aa);
                    }
                    g.drawString(font, part, 326, y, line.color(), false);
                }
            }
            if (line.color() == MUTED) {
                continue;
            }
            if (line.item().isEmpty()) {
                lineNumber++;
            }
        }
        detailMax = Math.max(0, lineNumber - 15);
        detailScroll = Math.min(detailScroll, detailMax);
    }

    private void note(GuiGraphics g, Component text, int x, int y, int width, int maxLines) {
        for (var part : font.split(text, width).stream().limit(maxLines).toList()) {
            g.drawString(font, part, x, y, MUTED, false);
            y += 11;
        }
    }

    private void tab(GuiGraphics g, int x, int y, int w, Component title, boolean selected, boolean dark, Runnable action) {
        boolean active = control(x, y, w, 17, title, action);
        int background = dark ? selected ? 0xffead19e : active ? 0xff5d7350 : GREEN
            : selected ? 0xffddbe80 : active ? 0xfff5dfad : 0xffe3cda4;
        frame(g, x, y, w, 17, active ? 0xffd5a856 : dark ? 0xff718163 : 0xffad9068, background);
        write(g, title, x + 4, y + 5, w - 8, dark && !selected ? CREAM : INK);
    }

    private static void frame(GuiGraphics g, int x, int y, int w, int h, int border, int background) {
        g.fill(x, y, x + w, y + h, border);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, background);
    }

    private void write(GuiGraphics g, Component text, int x, int y, int width, int color) {
        String line = text.getString();
        if (font.width(line) > width) {
            line = font.plainSubstrByWidth(line, width - font.width("…")) + "…";
        }
        g.drawString(font, line, x, y, color, false);
    }

    private boolean control(int x, int y, int width, int height, Component tip, Runnable action) {
        var control = new Control(x, y, width, height, tip, action);
        boolean focused = controls.size() == focus;
        controls.add(control);
        if (control.contains(pointerX, pointerY)) {
            hoverTip = tip;
            return true;
        }
        return focused;
    }

    private void beginEdit() {
        edit = new EditBox(font, 326, 35, 109, 18, label("rename"));
        edit.setMaxLength(28);
        edit.setValue(data.getString("name"));
        edit.setFocused(true);
    }

    private void saveName() {
        var name = edit.getValue();
        edit = null;
        send(cell(data), view(), page(), "", true, name, data.getBoolean("home"));
    }

    private void navigate(RegionGrid.Cell cell, int target) {
        detailHistory.clear();
        detailScroll = 0;
        edit = null;
        send(cell, target, 0, "", false, "", false);
    }

    private void inspect(String id) {
        if (!id.equals(detailId()) && waiting == 0) {
            if (!detailId().isEmpty()) {
                detailHistory.push(detailId());
            }
            send(cell(data), view(), page(), id, false, "", false);
        }
    }

    private void previousDetail() {
        if (waiting == 0) {
            send(cell(data), view(), page(), detailHistory.isEmpty() ? "" : detailHistory.pop(), false, "", false);
        }
    }

    private void changePage(int by) {
        int target = page() + by;
        if (target >= 0 && target < data.getInt("pages")) {
            send(cell(data), view(), target, selection(), false, "", false);
        }
    }

    private void scrollDetail(int by) {
        detailScroll = Math.clamp(detailScroll + by, 0, detailMax);
    }

    private void send(RegionGrid.Cell cell, int view, int page, String item, boolean edit, String name, boolean home) {
        if (waiting == 0) {
            waiting = 20;
            elapsed = 0;
            PacketDistributor.sendToServer(new GuideNetwork.Request(cell, view, page, item, edit, name, home));
        }
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int localX = localX(x);
        int localY = localY(y);
        if (button == 0) {
            if (view() == GuideNetwork.MAP && insideMap(localX, localY)) {
                send(cell(data), GuideNetwork.MAP, 0, mapBiomeAt(localX, localY), false, "", false);
                return true;
            }
            if (edit != null && edit.mouseClicked(localX, localY, button)) {
                return true;
            }
            for (int i = controls.size() - 1; i >= 0; i--) {
                var control = controls.get(i);
                if (control.contains(localX, localY)) {
                    focus = -1;
                    control.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (vertical == 0) {
            return false;
        }
        int direction = vertical > 0 ? -1 : 1;
        if (localX(x) >= 320 && !detailId().isEmpty()) {
            scrollDetail(direction * 3);
            return true;
        }
        if (localX(x) >= 100 && localX(x) < 320) {
            changePage(direction);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (edit != null) {
            if (key == GLFW.GLFW_KEY_ENTER) {
                saveName();
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                edit = null;
                return true;
            }
            return edit.keyPressed(key, scan, modifiers);
        }
        if (key == GLFW.GLFW_KEY_TAB && !controls.isEmpty()) {
            focus = Math.floorMod(focus < 0 && hasShiftDown() ? -1 : focus + (hasShiftDown() ? -1 : 1), controls.size());
            triggerImmediateNarration(true);
            return true;
        }
        if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE) && focus >= 0 && focus < controls.size()) {
            controls.get(focus).action().run();
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !detailId().isEmpty()) {
            previousDetail();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return edit != null && edit.charTyped(character, modifiers);
    }

    @Override
    protected void updateNarratedWidget(NarrationElementOutput output) {
        if (edit != null) {
            edit.updateNarration(output);
        } else if (focus >= 0 && focus < controls.size()) {
            output.add(NarratedElementType.TITLE, controls.get(focus).tip());
        }
    }

    private int localX(double x) { return (int) Math.floor((x - left) / scale); }
    private int localY(double y) { return (int) Math.floor((y - top) / scale); }
    private int view() { return data.getInt("view"); }
    private int page() { return data.getInt("page"); }
    private String selection() {
        return view() == GuideNetwork.MAP ? data.getString("selected_biome") : detailId();
    }

    private String detailId() { return rowKey(data.getCompound("detail")); }

    private static String rowKey(CompoundTag row) {
        return row.contains("key") ? row.getString("key") : row.getString("id");
    }

    private static Component rowTitle(CompoundTag row, ItemStack stack) {
        return row.contains("fish_group") ? label("fish_group.title") : stack.getHoverName();
    }

    private static Component fishRarity(CompoundTag row) {
        String group = row.getString("fish_group");
        return Component.translatableWithFallback("guide.regional_diets.fish_group." + group, human(group));
    }

    private static Component label(String key, Object... args) {
        return Component.translatable("guide.regional_diets." + key, args);
    }

    private static RegionGrid.Cell cell(CompoundTag tag) {
        return new RegionGrid.Cell(tag.getLong("x"), tag.getLong("z"));
    }

    private static Component coordinates(CompoundTag tag) {
        return label("cell", tag.getLong("x"), tag.getLong("z"));
    }

    private static Component regionName(CompoundTag tag) {
        var name = tag.getString("name");
        var title = name.isEmpty() ? coordinates(tag) : Component.literal(name);
        return tag.getBoolean("home") ? Component.literal("★ ").append(title) : title;
    }

    private static Component biome(ResourceLocation id) {
        return Component.translatableWithFallback(id.toLanguageKey("biome"), human(id.toString()));
    }

    private static String human(String id) {
        var path = id.substring(id.indexOf(':') + 1).replace('_', ' ').replace("/", " / ");
        return path.isEmpty() ? path : Character.toUpperCase(path.charAt(0)) + path.substring(1);
    }

    private static ItemStack item(String id) {
        return Optional.ofNullable(ResourceLocation.tryParse(id)).flatMap(BuiltInRegistries.ITEM::getOptional)
            .map(item -> item.getDefaultInstance()).orElse(ItemStack.EMPTY);
    }

    private record Control(int x, int y, int width, int height, Component tip, Runnable action) {
        boolean contains(int px, int py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    private record DetailLine(Component text, int color, String item) { }
}
