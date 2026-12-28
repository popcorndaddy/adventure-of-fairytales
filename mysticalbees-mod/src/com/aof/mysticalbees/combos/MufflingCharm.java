package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.species.SpeciesItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.GameEventTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Method;
import java.util.Optional;

/**
 * The Muffling Charm (silent grove): worn in a Curios charm slot or just carried, it keeps your steps and actions from
 * setting off sculk sensors and shriekers, for ancient cities and Deeper and Darker's Otherside. A warden within 8
 * blocks still notices you. Curios is asked by name, so the charm also works (from the inventory) without it.
 */
public final class MufflingCharm {
    /** A warden this close still hears you. */
    public static final int WARDEN_HEARS = 8;

    @SubscribeEvent
    public static void onGameEvent(VanillaGameEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getCause() instanceof Player player)) return;
        if (!e.getVanillaEvent().is(GameEventTags.VIBRATIONS) || !wearing(player)) return;
        if (!level.getEntitiesOfClass(Warden.class, new AABB(player.blockPosition()).inflate(WARDEN_HEARS),
                w -> w.distanceToSqr(player) <= (double) WARDEN_HEARS * WARDEN_HEARS).isEmpty()) return;
        e.setCanceled(true);
    }

    /** Each player's answer, kept a second: every footstep asks, and the inventory and Curios needn't be read each time. */
    private static final java.util.Map<java.util.UUID, long[]> WEARING = new java.util.concurrent.ConcurrentHashMap<>();

    public static boolean wearing(Player player) {
        long now = player.level().getGameTime();
        long[] kept = WEARING.get(player.getUUID());
        if (kept != null && now - kept[0] < 20 && now >= kept[0]) return kept[1] == 1;
        Item charm = SpeciesItems.MUFFLING_CHARM.get();
        boolean on = player.getInventory().contains(new net.minecraft.world.item.ItemStack(charm)) || inCurios(player, charm);
        if (WEARING.size() > 512) WEARING.clear();
        WEARING.put(player.getUUID(), new long[]{now, on ? 1 : 0});
        return on;
    }

    private static Method getInventory, findFirst;
    private static boolean noCurios;

    /** Curios 5 (1.20.1): CuriosApi.getCuriosInventory(entity) gives a handler whose findFirstCurio(item) is filled. */
    public static boolean inCurios(LivingEntity entity, Item item) {
        if (noCurios) return false;
        try {
            if (getInventory == null) {
                Class<?> api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
                getInventory = api.getMethod("getCuriosInventory", LivingEntity.class);
                findFirst = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler").getMethod("findFirstCurio", Item.class);
            }
            Object lazy = getInventory.invoke(null, entity);
            Optional<?> handler = (Optional<?>) lazy.getClass().getMethod("resolve").invoke(lazy);
            if (handler.isEmpty()) return false;
            return ((Optional<?>) findFirst.invoke(handler.get(), item)).isPresent();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            noCurios = true;
            return false;
        }
    }

    private MufflingCharm() {}
}
