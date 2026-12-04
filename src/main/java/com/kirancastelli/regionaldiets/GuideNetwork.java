package com.kirancastelli.regionaldiets;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

final class GuideNetwork {
    static final int GATHER = 0, PREPARE = 1, COOK = 2, INDEX = 3, SURVEY = 4, NEARBY = 5, MAP = 6, DELICACIES = 7;
    private static final Map<ServerPlayer, Integer> LAST_REQUEST = new WeakHashMap<>();

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("5");
        MealNetwork.register(registrar);
        registrar.playToServer(Request.TYPE, Request.CODEC, (request, context) -> {
            if (context.player() instanceof ServerPlayer player && player.level().dimension().equals(Level.OVERWORLD)) {
                int tick = player.getServer().getTickCount();
                if (LAST_REQUEST.getOrDefault(player, tick - 2) != tick) {
                    LAST_REQUEST.put(player, tick);
                    respond(player, request, false);
                }
            }
        });
        registrar.playToClient(Response.TYPE, Response.CODEC, (response, context) -> {
            if (FMLLoader.getDist().isClient()) {
                GuideScreen.receive(response);
            }
        });
    }

    static int open(ServerPlayer player) {
        if (!player.level().dimension().equals(Level.OVERWORLD)) {
            player.sendSystemMessage(Component.translatable("guide.regional_diets.overworld"));
            return 0;
        }
        var grid = RegionalDietsConfig.regionGrid();
        return respond(player, new Request(GuideVisits.current(player, grid), GATHER, 0, "", false, "", false), true) ? 1 : 0;
    }

    private static boolean respond(ServerPlayer player, Request request, boolean open) {
        var diet = DietCommands.forServer(player.getServer());
        if (diet == null) {
            return false;
        }
        var grid = RegionalDietsConfig.regionGrid();
        var current = GuideVisits.current(player, grid);
        var visits = GuideVisits.get(player);
        var owner = player.getUUID();
        visits.touch(owner, grid, current);
        var cell = visits.contains(owner, grid, request.cell()) ? request.cell() : current;
        if (request.edit() && cell.equals(request.cell())) {
            var name = net.minecraft.util.StringUtil.filterText(request.name()).strip();
            visits.edit(owner, grid, cell, name, request.home());
        }
        var tag = GuideViews.snapshot(player, diet, grid, visits, cell, current, request);
        PacketDistributor.sendToPlayer(player, new Response(open, tag));
        return true;
    }

    record Request(RegionGrid.Cell cell, int view, int page, String item, boolean edit, String name, boolean home)
        implements CustomPacketPayload {
        static final Type<Request> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RegionalDiets.MOD_ID, "guide_request"));
        static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC = StreamCodec.of(
            (buf, value) -> {
                buf.writeLong(value.cell.x());
                buf.writeLong(value.cell.z());
                buf.writeByte(value.view);
                buf.writeVarInt(value.page);
                buf.writeUtf(value.item, 256);
                buf.writeBoolean(value.edit);
                if (value.edit) {
                    buf.writeUtf(value.name, 28);
                    buf.writeBoolean(value.home);
                }
            },
            buf -> {
                var cell = new RegionGrid.Cell(buf.readLong(), buf.readLong());
                int view = buf.readUnsignedByte();
                int page = buf.readVarInt();
                String item = buf.readUtf(256);
                boolean edit = buf.readBoolean();
                return new Request(cell, view, page, item, edit, edit ? buf.readUtf(28) : "", edit && buf.readBoolean());
            });
        @Override public Type<Request> type() { return TYPE; }
    }

    record Response(boolean open, CompoundTag snapshot) implements CustomPacketPayload {
        static final Type<Response> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(RegionalDiets.MOD_ID, "guide_snapshot"));
        static final StreamCodec<RegistryFriendlyByteBuf, Response> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, Response::open, ByteBufCodecs.COMPOUND_TAG, Response::snapshot, Response::new);
        @Override public Type<Response> type() { return TYPE; }
    }
}
