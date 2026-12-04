package com.kirancastelli.regionaldiets;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

@Mod(RegionalDiets.MOD_ID)
public final class RegionalDiets {
    public static final String MOD_ID = "regional_diets";
    static final Logger LOGGER = LogUtils.getLogger();

    public RegionalDiets(IEventBus modBus, ModContainer container) {
        var modifiers = DeferredRegister.<MapCodec<? extends BiomeModifier>>create(
            NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, MOD_ID);
        modifiers.register("animal_distribution", () -> AnimalDistribution.CODEC);
        modifiers.register("creature_generation", () -> CreatureGeneration.CODEC);
        modifiers.register("natural_water_habitat", () -> NaturalWaterHabitat.CODEC);
        modifiers.register("wild_feature_fallback", () -> WildFeatureFallback.CODEC);
        modifiers.register(modBus);
        GuideItems.ITEMS.register(modBus);
        modBus.addListener(GuideItems::creativeTab);
        modBus.addListener(GuideNetwork::register);
        if (FMLLoader.getDist().isClient()) {
            modBus.addListener(MealClient::registerKeys);
        }

        container.registerConfig(ModConfig.Type.COMMON, RegionalDietsConfig.SPEC);
        container.registerConfig(ModConfig.Type.SERVER, RegionalDietsConfig.REGION_SPEC);
        NeoForge.EVENT_BUS.addListener(RegionalDiets::registerReloadListener);
        NeoForge.EVENT_BUS.addListener(RegionalDiets::registerCommands);
        NeoForge.EVENT_BUS.addListener(RegionalDiets::onServerStarted);
        NeoForge.EVENT_BUS.addListener(RegionSampling::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(GuideVisits::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(NaturalWaterHabitat::check);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RegionalMeals::beforeFinish);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RegionalMeals::afterFinish);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RegionalMeals::onDamage);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, RegionalMeals::tick);

        LOGGER.info("Regional Diets initialized");
    }

    private static void registerReloadListener(AddReloadListenerEvent event) {
        event.addListener(new RegionalDietsDataReloadListener());
        var ecology = new EcologyDataReloadListener(event.getRegistryAccess().registryOrThrow(Registries.BIOME));
        EcologyCommands.register(event.getServerResources().getCommands().getDispatcher(), ecology::snapshot);
        RegionCommands.register(event.getServerResources().getCommands().getDispatcher(), ecology::snapshot);
        DietCommands.register(event.getServerResources().getCommands().getDispatcher(), ecology);
        event.addListener(ecology);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("regionaldiet").executes(context -> {
            context.getSource().sendSuccess(() -> Component.translatableWithFallback(
                "commands.regional_diets.ready", "Regional Diets is loaded."
            ), false);
            return 1;
        }));
    }

    private static void onServerStarted(ServerStartedEvent event) {
        RegionalMeals.initialize();
        LOGGER.info("Regional Diets ready in world {}", event.getServer().getWorldData().getLevelName());
    }
}
