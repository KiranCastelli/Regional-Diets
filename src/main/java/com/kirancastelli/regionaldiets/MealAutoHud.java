package com.kirancastelli.regionaldiets;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.neoforged.fml.ModList;

final class MealAutoHud {
    private static boolean initialized;
    private static Hotbar hotbar;

    private MealAutoHud() { }

    static float opacity(float partialTick) {
        var hook = hook();
        if (hook != null) {
            try {
                var component = hook.component().get(null);
                if (component != null && (boolean) hook.active().invoke(component)) {
                    return (boolean) hook.render().invoke(component)
                        ? Math.clamp((float) hook.alpha().invoke(component, partialTick), 0, 1) : 0;
                }
            } catch (ReflectiveOperationException error) {
                disable(error);
            }
        }
        return 1;
    }

    static void reveal() {
        var hook = hook();
        if (hook != null) {
            try {
                var component = hook.component().get(null);
                if (component != null && (boolean) hook.active().invoke(component)) {
                    hook.reveal().invoke(component);
                }
            } catch (ReflectiveOperationException error) {
                disable(error);
            }
        }
    }

    private static Hotbar hook() {
        if (!initialized) {
            initialized = true;
            if (ModList.get().isLoaded("autohud")) {
                try {
                    var prefix = "mod.crend.autohud.component.";
                    var component = Class.forName(prefix + "Component");
                    var holder = Class.forName(prefix + "Components");
                    hotbar = new Hotbar(holder.getField("Hotbar"), component.getMethod("isActive"),
                        component.getMethod("shouldRender"), component.getMethod("getAlpha", float.class), component.getMethod("reveal"));
                } catch (ReflectiveOperationException | LinkageError error) {
                    disable(error);
                }
            }
        }
        return hotbar;
    }

    private static void disable(Throwable error) {
        hotbar = null;
        RegionalDiets.LOGGER.warn("Regional meal HUD could not follow AutoHUD's hotbar visibility", error);
    }

    private record Hotbar(Field component, Method active, Method render, Method alpha, Method reveal) { }
}
