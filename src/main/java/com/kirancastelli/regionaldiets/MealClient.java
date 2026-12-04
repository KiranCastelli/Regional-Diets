package com.kirancastelli.regionaldiets;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = RegionalDiets.MOD_ID, value = Dist.CLIENT)
public final class MealClient {
    private static final KeyMapping CYCLE = new KeyMapping("key.regional_diets.cycle_meal_slot",
        InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.regional_diets");
    private static ClientPacketListener connection;
    private static CompoundTag snapshot = new CompoundTag();

    static void receive(CompoundTag data) {
        connection = Minecraft.getInstance().getConnection();
        if (data.contains("slots", Tag.TAG_LIST) && (data.getInt("selected") != snapshot.getInt("selected")
            || !data.get("slots").equals(snapshot.get("slots"))
            || !data.getString("exotic").equals(snapshot.getString("exotic")))) {
            MealAutoHud.reveal();
        }
        snapshot = data;
    }

    static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(CYCLE);
    }

    @SubscribeEvent
    public static void cycle(ClientTickEvent.Post event) {
        var client = Minecraft.getInstance();
        while (CYCLE.consumeClick()) {
            if (client.screen == null && hasSlots(client)) {
                PacketDistributor.sendToServer(new MealNetwork.Selection(Optional.empty()));
            }
        }
    }

    @SubscribeEvent
    public static void useExotic(InputEvent.InteractionKeyMappingTriggered event) {
        var client = Minecraft.getInstance();
        if (!event.isUseItem() || !hasSlots(client) || snapshot.getInt("selected") != RegionalMeals.EXOTIC
            || !client.player.getMainHandItem().has(net.minecraft.core.component.DataComponents.FOOD)) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(false);
        if (event.getHand() == InteractionHand.MAIN_HAND) {
            var id = BuiltInRegistries.ITEM.getKey(client.player.getMainHandItem().getItem());
            PacketDistributor.sendToServer(new MealNetwork.Selection(Optional.of(id)));
        }
    }

    private static boolean hasSlots(Minecraft client) {
        return client.player != null && connection == client.getConnection() && snapshot.contains("slots", Tag.TAG_LIST);
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        var client = Minecraft.getInstance();
        if (event.getEntity() != client.player || client.player == null || connection != client.getConnection()
            || !client.player.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
            return;
        }
        var id = BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem());
        int role = snapshot.getCompound("foods").getByte(id.toString());
        if (role > 0) {
            event.getToolTip().add(Component.translatable("food.regional_diets.tooltip." + role)
                .withStyle((role & 4) != 0 ? ChatFormatting.LIGHT_PURPLE
                    : (role & 2) != 0 ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        }
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        var client = Minecraft.getInstance();
        if (client.options.hideGui || !hasSlots(client)) {
            return;
        }
        float opacity = MealAutoHud.opacity(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        if (opacity < 0.02f) return;
        var g = event.getGuiGraphics();
        var slots = snapshot.getList("slots", Tag.TAG_COMPOUND);
        int x = g.guiWidth() - 108;
        int y = Math.max(12, g.guiHeight() - 160);
        int selected = snapshot.getInt("selected");
        if (selected == RegionalMeals.AUTO) {
            g.drawString(client.font, Component.translatable("food.regional_diets.auto"), x + 3, y - 10,
                faded(0xffcbd3bd, opacity), true);
        }
        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.getCompound(i);
            drawSlot(client, g, x, y, i, slot.getString("item"), slot.getBoolean("bonus"), i == selected, opacity);
            if (i == 2) {
                var history = snapshot.getList("variety_meals", Tag.TAG_STRING);
                for (int index = 0; index < 2; index++) {
                    int iconX = x + 63 + 18 * index;
                    g.fill(iconX, y + 1, iconX + 16, y + 17, faded(0x8837342a, opacity));
                    if (index < history.size()) {
                        drawItem(g, history.getString(index), iconX, y + 1, opacity);
                    }
                }
            }
            y += 20;
        }
        drawSlot(client, g, x, y, 3, snapshot.getString("exotic"), snapshot.getInt("exotic_seconds") > 0,
            selected == RegionalMeals.EXOTIC, opacity);
        int time = snapshot.getInt("exotic_seconds");
        if (time > 0) {
            g.drawString(client.font, (time / 60) + ":" + String.format(java.util.Locale.ROOT, "%02d", time % 60),
                x + 58, y + 6, faded(0xffffe8b8, opacity), true);
        }
    }

    private static void drawSlot(Minecraft client, net.minecraft.client.gui.GuiGraphics g, int x, int y, int role,
                                 String id, boolean bonus, boolean selected, float opacity) {
        int fill = bonus ? 0xb35a4126 : 0x950e1814;
        g.fill(x, y, x + 100, y + 19, faded(fill, opacity));
        g.fill(x, y, x + 2, y + 19, faded(bonus ? 0xffd5a856 : 0xff657957, opacity));
        if (selected) {
            g.renderOutline(x, y, 100, 19, faded(0xfff9e9a1, opacity));
        }
        drawItem(g, id, x + 3, y + 1, opacity);
        g.drawString(client.font, Component.translatable("food.regional_diets.role." + role),
            x + 22, y + 6, faded(bonus ? 0xffffe8b8 : 0xffcbd3bd, opacity), true);
    }

    private static void drawItem(net.minecraft.client.gui.GuiGraphics g, String id, int x, int y, float opacity) {
        if (id.isEmpty()) return;
        var key = ResourceLocation.tryParse(id);
        if (key == null) return;
        BuiltInRegistries.ITEM.getOptional(key).ifPresent(item -> {
            if (opacity == 1) {
                g.renderItem(item.getDefaultInstance(), x, y);
            } else {
                g.setColor(1, 1, 1, opacity);
                try {
                    g.renderItem(item.getDefaultInstance(), x, y);
                } finally {
                    g.setColor(1, 1, 1, 1);
                }
            }
        });
    }

    private static int faded(int argb, float opacity) {
        return (argb & 0x00ffffff) | (Math.round((argb >>> 24) * opacity) << 24);
    }
}
