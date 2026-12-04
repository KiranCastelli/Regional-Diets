package com.kirancastelli.regionaldiets;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.attachment.AttachmentType;

final class ValheimSlots {
    static final String MOD_ID = "sol_valheim_reforged";
    private static final String VERIFIED_VERSION = "1.1.7";
    private final Supplier<? extends AttachmentType<?>> attachment;
    private final Field[] items = new Field[3];
    private final Field[] durations = new Field[3];
    private final Field[] health = new Field[3];
    private final Field[] regeneration = new Field[3];
    private final Field regenCooldown;
    private final Method sync;
    private final Method healthCheck;

    private ValheimSlots() throws ReflectiveOperationException {
        var prefix = "sol_valheim_reforged.";
        var variables = Class.forName(prefix + "network.SolValheimReforgedModVariables");
        var type = Class.forName(variables.getName() + "$PlayerVariables");
        @SuppressWarnings("unchecked")
        var supplier = (Supplier<? extends AttachmentType<?>>) variables.getField("PLAYER_VARIABLES").get(null);
        attachment = supplier;
        for (int i = 0; i < items.length; i++) {
            int slot = i + 1;
            items[i] = type.getField("last_consumed_" + slot);
            durations[i] = type.getField("last_consumed_" + slot + "_duration");
            health[i] = type.getField("health_boost_slot_" + slot);
            regeneration[i] = type.getField("regen_factor_slot_" + slot);
        }
        regenCooldown = type.getField("regen_cooldown");
        sync = type.getMethod("markSyncDirty");
        healthCheck = Class.forName(prefix + "procedures.HealthCheckProcedure").getMethod("execute", Entity.class);
    }

    static ValheimSlots bind() {
        var mod = ModList.get().getModContainerById(MOD_ID);
        if (mod.isEmpty()) {
            return null;
        }
        String version = mod.get().getModInfo().getVersion().toString();
        if (!VERIFIED_VERSION.equals(version)) {
            RegionalDiets.LOGGER.warn("Regional food bonuses are disabled for unverified Valheim Reforged version {}", version);
            return null;
        }
        try {
            return new ValheimSlots();
        } catch (ReflectiveOperationException | LinkageError error) {
            RegionalDiets.LOGGER.error("Could not bind Valheim Reforged food slots", error);
            return null;
        }
    }

    Slot[] read(Entity player) throws ReflectiveOperationException {
        var variables = player.getData(attachment.get());
        var result = new Slot[3];
        for (int i = 0; i < result.length; i++) {
            result[i] = new Slot((ItemStack) items[i].get(variables), durations[i].getDouble(variables),
                health[i].getDouble(variables), regeneration[i].getDouble(variables));
        }
        return result;
    }

    void update(Entity player, Slot[] slots) throws ReflectiveOperationException {
        var variables = player.getData(attachment.get());
        for (int i = 0; i < slots.length; i++) {
            items[i].set(variables, slots[i].item());
            durations[i].setDouble(variables, slots[i].ticks());
            health[i].setDouble(variables, slots[i].health());
            regeneration[i].setDouble(variables, slots[i].regen());
        }
        healthCheck.invoke(null, player);
        sync.invoke(variables);
    }

    void restoreRegenerationPeriod(Entity player) throws ReflectiveOperationException {
        healthCheck.invoke(null, player);
    }

    void shortenDamageCooldown(Entity player) throws ReflectiveOperationException {
        var variables = player.getData(attachment.get());
        double cooldown = regenCooldown.getDouble(variables);
        if (cooldown > 0) {
            regenCooldown.setDouble(variables, MealBonuses.varietyDamageDelay(cooldown));
            sync.invoke(variables);
        }
    }

    record Slot(ItemStack item, double ticks, double health, double regen) {
        boolean empty() {
            return item.isEmpty() || ticks <= 0;
        }
    }
}
