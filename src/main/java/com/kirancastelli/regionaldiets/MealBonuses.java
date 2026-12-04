package com.kirancastelli.regionaldiets;

import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;

final class MealBonuses {
    static final double DELICACY_DURATION = 1.5;
    static final double STAPLE_REGEN = 12;
    static final double VARIETY_SPEED = 1.5;

    private MealBonuses() { }

    static void clear(CompoundTag state, int index) {
        String key = Integer.toString(index);
        state.getCompound("active").remove(key);
        state.getCompound("meal_state").remove(key);
    }

    static void record(CompoundTag state, int index, ValheimSlots.Slot slot, boolean local, boolean qualified) {
        String key = Integer.toString(index);
        var meal = new CompoundTag();
        var id = id(slot);
        meal.putString("item", id);
        meal.putBoolean("local", local);
        state.getCompound("meal_state").put(key, meal);
        if (qualified) {
            state.getCompound("active").putString(key, id);
        }
    }

    static boolean active(CompoundTag state, ValheimSlots.Slot[] slots, int index) {
        return !slots[index].empty() && id(slots[index]).equals(state.getCompound("active").getString(Integer.toString(index)));
    }

    // Existing 0.9.x saves contain the original bonuses directly in the native slot values.
    static boolean migrate(CompoundTag state, ValheimSlots.Slot[] slots) {
        if (state.contains("meal_state")) return false;
        state.put("meal_state", new CompoundTag());
        if (!state.contains("active")) state.put("active", new CompoundTag());
        boolean changed = false;
        for (int i = 0; i < slots.length; i++) {
            if (!active(state, slots, i)) continue;
            var slot = slots[i];
            slots[i] = new ValheimSlots.Slot(slot.item(),
                slot.ticks() / (i == 1 ? 1.15 : 1), slot.health() / (i == 0 ? 1.20 : 1),
                slot.regen() / (i == 0 ? 1.20 : i == 2 ? 1.10 : 1));
            record(state, i, slots[i], true, true);
            changed = true;
        }
        return changed;
    }

    static boolean reconcile(CompoundTag state, ValheimSlots.Slot[] slots) {
        boolean changed = migrate(state, slots);
        for (int i = 0; i < slots.length; i++) {
            String key = Integer.toString(i);
            if (slots[i].empty() || !Objects.equals(id(slots[i]), state.getCompound("meal_state").getCompound(key).getString("item"))) {
                clear(state, i);
            }
        }
        boolean delicacy = active(state, slots, 0);
        boolean staple = active(state, slots, 1);
        for (int i = 0; i < slots.length; i++) {
            var meal = state.getCompound("meal_state").getCompound(Integer.toString(i));
            if (!meal.getBoolean("local")) continue;
            var slot = slots[i];
            boolean extended = meal.getBoolean("extended");
            boolean fortified = meal.getBoolean("fortified");
            if (extended != delicacy || fortified != staple) {
                double ticks = slot.ticks() * (extended == delicacy ? 1 : delicacy ? DELICACY_DURATION : 1 / DELICACY_DURATION);
                double regen = slot.regen() + (fortified == staple ? 0 : staple ? STAPLE_REGEN : -STAPLE_REGEN);
                slots[i] = new ValheimSlots.Slot(slot.item(), ticks, slot.health(), regen);
                meal.putBoolean("extended", delicacy);
                meal.putBoolean("fortified", staple);
                changed = true;
            }
        }
        return changed;
    }

    static double regenerationPeriod(double nativePeriod, boolean varied) {
        return varied ? Math.max(1, Math.round(nativePeriod / VARIETY_SPEED)) : nativePeriod;
    }

    private static String id(ValheimSlots.Slot slot) {
        return BuiltInRegistries.ITEM.getKey(slot.item().getItem()).toString();
    }
}
