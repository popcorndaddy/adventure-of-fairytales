package com.aof.mysticalbees.compat;

import net.minecraft.world.entity.player.Player;

import java.lang.reflect.Method;

/**
 * Paragliders' stamina, asked by name so the mod is never needed to build or run (rework batch 7, the Storm tonic's Gale:
 * "slower Paragliders stamina drain"). Each tick it gives back half of whatever stamina was spent since the last. Paragliders
 * 1.20.1 keeps stamina on the player's movement; the class and method names below are checked in order, and if none is
 * there it does nothing (logged once).
 */
public final class Paragliders {
    private Paragliders() {}

    private static final String KEY = "mysticalbees_gale_stamina";
    private static boolean looked, missing;
    private static Method get, read, write;

    public static void gale(Player p) {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("paraglider") || missing) return;
        if (!looked) find();
        if (missing) return;
        try {
            Object holder = get.invoke(null, p);
            if (holder == null) return;
            int now = ((Number) read.invoke(holder)).intValue();
            var data = p.getPersistentData();
            int before = data.contains(KEY) ? data.getInt(KEY) : now;
            int back = com.aof.mysticalbees.still.TonicRules.galeRefund(before - now);
            if (back > 0) { now += back; write.invoke(holder, now); }
            data.putInt(KEY, now);
        } catch (ReflectiveOperationException | ClassCastException e) {
            missing = true;
            com.aof.mysticalbees.MysticalBees.LOG.warn("Paragliders' stamina could not be read; the Gale effect does nothing: {}", e.toString());
        }
    }

    private static void find() {
        looked = true;
        String[][] tries = {   // holder class, its static getter, the stamina getter and setter
                {"tictim.paraglider.api.stamina.Stamina", "get", "stamina", "setStamina"},
                {"tictim.paraglider.forge.capability.PlayerMovementProvider", "of", "getStamina", "setStamina"},
                {"tictim.paraglider.capabilities.PlayerMovement", "of", "getStamina", "setStamina"}};
        for (String[] t : tries) {
            try {
                Class<?> c = Class.forName(t[0]);
                Method g = c.getMethod(t[1], Player.class);
                Class<?> h = g.getReturnType();
                read = h.getMethod(t[2]);
                write = h.getMethod(t[3], int.class);
                get = g;
                return;
            } catch (ReflectiveOperationException ignored) { }
        }
        missing = true;
        com.aof.mysticalbees.MysticalBees.LOG.warn("Paragliders is loaded but its stamina API wasn't found; the Gale effect does nothing");
    }
}
