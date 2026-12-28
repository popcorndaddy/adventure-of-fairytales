package com.aof.mysticalbees.decor.work;

import com.aof.mysticalbees.combos.MufflingCharm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The Beekeeper's Veil (rework batch 8): a straw hat with a net, found in dungeon chests. Worn in a Curios head slot, or
 * just carried when Curios isn't installed, it keeps every bee from turning on you, vanilla's, Productive Bees' and ours:
 * break a hive, take its honey or swat a bee and none of them comes for you. A bee that was already angry at you
 * calms down the moment it would pick you as its target.
 */
public final class BeekeepersVeil {
    private BeekeepersVeil() {}

    public static boolean wearing(Player p) {
        ItemStack veil = new ItemStack(Work.BEEKEEPERS_VEIL.get());
        return p.getInventory().contains(veil) || MufflingCharm.inCurios(p, veil.getItem());
    }

    @SubscribeEvent public static void target(LivingChangeTargetEvent e) {
        if (!(e.getEntity() instanceof Bee b) || b.level().isClientSide) return;
        LivingEntity t = e.getNewTarget();
        if (t instanceof Player p && wearing(p)) {
            e.setCanceled(true);
            if (b.getPersistentAngerTarget() != null && b.getPersistentAngerTarget().equals(p.getUUID())) b.stopBeingAngry();
        }
    }
}
