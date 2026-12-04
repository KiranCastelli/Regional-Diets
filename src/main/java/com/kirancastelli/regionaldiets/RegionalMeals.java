package com.kirancastelli.regionaldiets;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class RegionalMeals {
    static final int AUTO = -1;
    static final int EXOTIC = 3;
    private static final Map<ServerPlayer, Integer> SELECTED = new WeakHashMap<>();
    private static final Map<ServerPlayer, Integer> LAST_INPUT = new WeakHashMap<>();
    private static final int EXOTIC_TICKS = 6 * 60 * 20;
    private static final ResourceLocation EXOTIC_SPEED = ResourceLocation.fromNamespaceAndPath(RegionalDiets.MOD_ID, "exotic_travel");
    private static final List<String> EXCLUDED = List.of("not_food", "not_food_compat", "spoiled_food", "spoiled_food_compat");
    private static final Map<ServerPlayer, ValheimSlots.Slot[]> BEFORE = new WeakHashMap<>();
    private static final Map<ServerPlayer, CompoundTag> LAST_SYNC = new WeakHashMap<>();
    private static ValheimSlots valheim;
    private static boolean initialized;

    static void initialize() {
        if (!initialized) {
            initialized = true;
            valheim = ValheimSlots.bind();
        }
    }

    static void beforeFinish(LivingEntityUseItemEvent.Finish event) {
        if (valheim != null && event.getEntity() instanceof ServerPlayer player && allowed(event.getItem())) {
            try {
                var slots = valheim.read(player);
                reconcile(player, slots, false);
                BEFORE.put(player, slots);
            } catch (ReflectiveOperationException error) {
                disable(error);
            }
        }
    }

    static void afterFinish(LivingEntityUseItemEvent.Finish event) {
        if (valheim == null || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var before = BEFORE.remove(player);
        if (before == null) {
            return;
        }
        try {
            var after = valheim.read(player);
            int accepted = -1;
            for (int i = 0; i < after.length; i++) {
                if (!after[i].empty() && after[i].item().is(event.getItem().getItem())
                    && (before[i].empty() || before[i].item() != after[i].item() || before[i].ticks() != after[i].ticks())) {
                    accepted = i;
                    break;
                }
            }
            if (accepted < 0) {
                return;
            }
            var state = state(player);
            MealBonuses.clear(state, accepted);
            var meal = current(player);
            int chosen = SELECTED.getOrDefault(player, AUTO);
            if (chosen != AUTO) SELECTED.remove(player);
            if (meal != null) {
                var item = itemId(event.getItem());
                var roles = meal.roles();
                var family = roles.family(item);
                var history = state.getList("variety", Tag.TAG_STRING);
                boolean local = roles.menu().available().containsKey(item);
                boolean varied = local && history.stream().noneMatch(value -> value.getAsString().equals(family.toString()));
                boolean[] eligible = { roles.delicacies().contains(item), roles.staples().contains(item), varied };
                int reserved = target(accepted, after, chosen, eligible);
                int destination = reserved < 0 ? accepted : reserved;
                boolean qualified = reserved >= 0 && eligible[reserved];
                if (destination != accepted) {
                    var food = after[accepted];
                    after[accepted] = after[destination];
                    after[destination] = food;
                    MealBonuses.clear(state, destination);
                }
                MealBonuses.record(state, destination, after[destination], local, qualified);
                if (qualified) {
                    if (destination == 2) {
                        var next = new ListTag();
                        next.add(StringTag.valueOf(family.toString()));
                        if (!history.isEmpty()) next.add(history.getFirst());
                        state.put("variety", next);
                        var previousMeals = state.getList("variety_meals", Tag.TAG_STRING);
                        var recentMeals = new ListTag();
                        recentMeals.add(StringTag.valueOf(item.toString()));
                        if (!previousMeals.isEmpty()) recentMeals.add(previousMeals.getFirst());
                        state.put("variety_meals", recentMeals);
                    }
                    player.displayClientMessage(Component.translatable("food.regional_diets.earned",
                        Component.translatable("food.regional_diets.role." + destination)).withStyle(ChatFormatting.GOLD), true);
                }
                reconcile(player, after, destination != accepted);
            } else {
                reconcile(player, after, false);
            }
            sync(player);
        } catch (ReflectiveOperationException error) {
            disable(error);
        }
    }

    static int target(int accepted, ValheimSlots.Slot[] slots, int chosen, boolean[] eligible) {
        if (chosen >= 0 && chosen < EXOTIC) {
            return chosen == accepted || slots[chosen].empty() ? chosen : -1;
        }
        for (int i = 0; i < eligible.length; i++) {
            if (eligible[i] && (i == accepted || slots[i].empty())) return i;
        }
        return -1;
    }

    static int nextSlot(int selected, boolean[] available) {
        for (int next = selected + 1; next <= EXOTIC; next++) {
            if (available[next]) return next;
        }
        return AUTO;
    }

    static void input(ServerPlayer player, java.util.Optional<ResourceLocation> exoticItem) {
        if (valheim == null || !player.isAlive() || player.isSpectator() || player.isUsingItem()) return;
        int tick = player.tickCount;
        if (LAST_INPUT.getOrDefault(player, tick - 1) == tick) return;
        LAST_INPUT.put(player, tick);
        int selected = SELECTED.getOrDefault(player, AUTO);
        if (exoticItem.isPresent()) {
            if (selected == EXOTIC && itemId(player.getMainHandItem()).equals(exoticItem.get())) {
                exotic(player);
            }
            return;
        }
        try {
            var slots = valheim.read(player);
            var held = player.getMainHandItem();
            boolean[] available = new boolean[4];
            for (int i = 0; i < slots.length; i++) {
                available[i] = slots[i].empty() || slots[i].item().is(held.getItem());
            }
            var meal = current(player);
            available[EXOTIC] = meal != null && !meal.context().partial() && allowed(held)
                && state(player).getInt("exotic_ticks") <= 0 && !meal.roles().menu().available().containsKey(itemId(held));
            int next = nextSlot(selected, available);
            if (next == AUTO) SELECTED.remove(player);
            else SELECTED.put(player, next);
            player.displayClientMessage(Component.translatable("food.regional_diets.selected",
                Component.translatable(next == AUTO ? "food.regional_diets.auto" : "food.regional_diets.role." + next)), true);
            sync(player);
        } catch (ReflectiveOperationException error) {
            disable(error);
        }
    }

    private static void reconcile(ServerPlayer player, ValheimSlots.Slot[] slots, boolean moved)
            throws ReflectiveOperationException {
        var state = state(player);
        if (MealBonuses.reconcile(state, slots) || moved) {
            valheim.update(player, slots);
        } else if (state.getBoolean("accelerated")) {
            // Clear the previous release's saved cadence modifier when upgrading.
            valheim.restoreRegenerationPeriod(player);
        }
        state.remove("accelerated");
    }

    static void onDamage(LivingDamageEvent.Pre event) {
        if (valheim == null || event.getNewDamage() <= 0 || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            if (MealBonuses.active(state(player), valheim.read(player), 2)) {
                // Valheim starts its cooldown on the same event at normal priority.
                valheim.shortenDamageCooldown(player);
            }
        } catch (ReflectiveOperationException error) {
            disable(error);
        }
    }

    static int exotic(ServerPlayer player) {
        if (valheim == null) return reject(player, "integration_disabled");
        var meal = current(player);
        if (meal == null) return reject(player, "overworld");
        if (player.isUsingItem() || !player.isAlive() || player.isSpectator()) return reject(player, "busy");
        var item = player.getMainHandItem();
        var properties = item.getFoodProperties(player);
        if (properties == null || !allowed(item)) return reject(player, "hold_food");
        var id = itemId(item);
        if (meal.roles().menu().available().containsKey(id)) return reject(player, "local");
        if (meal.context().partial()) return reject(player, "unconfirmed");
        if (state(player).getInt("exotic_ticks") > 0) return reject(player, "exotic_active");

        if (!player.getAbilities().instabuild) {
            item.shrink(1);
            properties.usingConvertsTo().ifPresent(container -> {
                var remainder = container.copy();
                if (!player.getInventory().add(remainder)) player.drop(remainder, false);
            });
        }
        state(player).putInt("exotic_ticks", EXOTIC_TICKS);
        state(player).putString("exotic_item", id.toString());
        applySpeed(player, true);
        player.displayClientMessage(Component.translatable("food.regional_diets.exotic_earned").withStyle(ChatFormatting.GOLD), true);
        SELECTED.remove(player);
        sync(player);
        return 1;
    }

    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var state = state(player);
        int ticks = state.getInt("exotic_ticks");
        if (ticks > 0) {
            applySpeed(player, valheim != null);
            state.putInt("exotic_ticks", ticks - 1);
            if (ticks == 1) {
                applySpeed(player, false);
                state.remove("exotic_item");
            }
        }
        if (valheim != null) {
            try {
                reconcile(player, valheim.read(player), false);
            } catch (ReflectiveOperationException error) {
                disable(error);
            }
        }
        if (player.tickCount % 40 == 0) {
            if (ticks <= 0) applySpeed(player, false);
            sync(player);
        }
    }

    private static void applySpeed(ServerPlayer player, boolean active) {
        var attribute = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (attribute != null && active != attribute.hasModifier(EXOTIC_SPEED)) {
            if (active) {
                attribute.addTransientModifier(new AttributeModifier(EXOTIC_SPEED, 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            } else {
                attribute.removeModifier(EXOTIC_SPEED);
            }
        }
    }

    private static void sync(ServerPlayer player) {
        var packet = new CompoundTag();
        var meal = current(player);
        if (meal != null) {
            var roles = meal.roles();
            var foods = new CompoundTag();
            var indexed = meal.diet().index(meal.source()).foods();
            roles.menu().available().keySet().stream().filter(indexed::contains).forEach(id -> foods.putByte(id.toString(),
                (byte) (1 | (roles.delicacies().contains(id) ? 4 : 0) | (roles.staples().contains(id) ? 2 : 0))));
            packet.put("foods", foods);
        }
        if (valheim != null) {
            try {
                var slots = valheim.read(player);
                var active = state(player).getCompound("active");
                var items = new ListTag();
                for (int i = 0; i < slots.length; i++) {
                    var slot = slots[i];
                    var tag = new CompoundTag();
                    if (!slot.empty()) {
                        var id = itemId(slot.item()).toString();
                        tag.putString("item", id);
                        tag.putBoolean("bonus", id.equals(active.getString(Integer.toString(i))));
                    } else {
                        active.remove(Integer.toString(i));
                    }
                    items.add(tag);
                }
                packet.put("slots", items);
                packet.putInt("selected", SELECTED.getOrDefault(player, AUTO));
                var state = state(player);
                packet.put("variety_meals", state.getList("variety_meals", Tag.TAG_STRING).copy());
                packet.putString("exotic", state.getString("exotic_item"));
                packet.putInt("exotic_seconds", Math.ceilDiv(state.getInt("exotic_ticks"), 20));
            } catch (ReflectiveOperationException error) {
                disable(error);
            }
        }
        if (!packet.equals(LAST_SYNC.get(player))) {
            LAST_SYNC.put(player, packet);
            PacketDistributor.sendToPlayer(player, new MealNetwork.Payload(packet));
        }
    }

    private static Meal current(ServerPlayer player) {
        if (!player.level().dimension().equals(Level.OVERWORLD)) return null;
        var diet = DietCommands.forServer(player.getServer());
        if (diet == null) return null;
        var source = player.createCommandSourceStack();
        var context = diet.context(source);
        return context == null ? null : new Meal(diet, source, context, RegionalFoodRoles.resolve(diet, source, context));
    }

    private static CompoundTag state(ServerPlayer player) {
        var data = player.getPersistentData();
        if (!data.contains("regional_diets_meals", Tag.TAG_COMPOUND)) {
            data.put("regional_diets_meals", new CompoundTag());
        }
        return data.getCompound("regional_diets_meals");
    }

    private static ResourceLocation itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    private static boolean allowed(ItemStack stack) {
        return stack.has(DataComponents.FOOD) && EXCLUDED.stream().noneMatch(tag ->
            stack.is(ItemTags.create(ResourceLocation.fromNamespaceAndPath(ValheimSlots.MOD_ID, tag))));
    }

    private static int reject(ServerPlayer player, String reason) {
        player.displayClientMessage(Component.translatable("food.regional_diets.exotic." + reason), false);
        return 0;
    }

    private static void disable(ReflectiveOperationException error) {
        valheim = null;
        RegionalDiets.LOGGER.error("Regional food bonuses disabled after a Valheim slot access failure", error);
    }

    private record Meal(DietCommands diet, net.minecraft.commands.CommandSourceStack source,
                        DietCommands.Context context, RegionalFoodRoles roles) { }
}
