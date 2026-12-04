package com.kirancastelli.regionaldiets;

import net.minecraft.ChatFormatting;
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
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = RegionalDiets.MOD_ID, value = Dist.CLIENT)
public final class MealClient {
    private static ClientPacketListener connection;
    private static CompoundTag snapshot = new CompoundTag();

    static void receive(CompoundTag data) {
        connection = Minecraft.getInstance().getConnection();
        snapshot = data;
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
        if (client.player == null || client.options.hideGui || connection != client.getConnection()
            || !snapshot.contains("slots", Tag.TAG_LIST)) {
            return;
        }
        var g = event.getGuiGraphics();
        var slots = snapshot.getList("slots", Tag.TAG_COMPOUND);
        int x = g.guiWidth() - 96;
        int y = Math.max(12, g.guiHeight() - 160);
        for (int i = 0; i < slots.size(); i++) {
            var slot = slots.getCompound(i);
            drawSlot(client, g, x, y, i, slot.getString("item"), slot.getBoolean("bonus"));
            y += 20;
        }
        drawSlot(client, g, x, y, 3, snapshot.getString("exotic"), snapshot.getInt("exotic_seconds") > 0);
        int time = snapshot.getInt("exotic_seconds");
        if (time > 0) {
            g.drawString(client.font, (time / 60) + ":" + String.format(java.util.Locale.ROOT, "%02d", time % 60),
                x + 58, y + 6, 0xffffe8b8, true);
        }
    }

    private static void drawSlot(Minecraft client, net.minecraft.client.gui.GuiGraphics g, int x, int y, int role,
                                 String id, boolean bonus) {
        int fill = bonus ? 0xb35a4126 : 0x950e1814;
        g.fill(x, y, x + 88, y + 19, fill);
        g.fill(x, y, x + 2, y + 19, bonus ? 0xffd5a856 : 0xff657957);
        if (!id.isEmpty()) {
            var key = ResourceLocation.tryParse(id);
            if (key != null) {
                BuiltInRegistries.ITEM.getOptional(key).ifPresent(item -> g.renderItem(item.getDefaultInstance(), x + 3, y + 1));
            }
        }
        g.drawString(client.font, Component.translatable("food.regional_diets.role." + role),
            x + 22, y + 6, bonus ? 0xffffe8b8 : 0xffcbd3bd, true);
    }
}
