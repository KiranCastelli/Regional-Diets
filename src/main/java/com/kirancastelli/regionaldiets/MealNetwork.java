package com.kirancastelli.regionaldiets;

import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

final class MealNetwork {
    static void register(PayloadRegistrar registrar) {
        registrar.playToServer(Selection.TYPE, Selection.CODEC, (selection, context) -> {
            if (context.player() instanceof ServerPlayer player) {
                RegionalMeals.input(player, selection.exoticItem());
            }
        });
        registrar.playToClient(Payload.TYPE, Payload.CODEC, (payload, context) -> {
            if (FMLLoader.getDist().isClient()) {
                MealClient.receive(payload.data());
            }
        });
    }

    record Selection(Optional<ResourceLocation> exoticItem) implements CustomPacketPayload {
        static final Type<Selection> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RegionalDiets.MOD_ID, "meal_selection"));
        static final StreamCodec<RegistryFriendlyByteBuf, Selection> CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), Selection::exoticItem, Selection::new);

        @Override public Type<Selection> type() { return TYPE; }
    }

    record Payload(CompoundTag data) implements CustomPacketPayload {
        static final Type<Payload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(RegionalDiets.MOD_ID, "meal_snapshot"));
        static final StreamCodec<? super RegistryFriendlyByteBuf, Payload> CODEC =
            ByteBufCodecs.COMPOUND_TAG.map(Payload::new, Payload::data);

        @Override public Type<Payload> type() { return TYPE; }
    }
}
