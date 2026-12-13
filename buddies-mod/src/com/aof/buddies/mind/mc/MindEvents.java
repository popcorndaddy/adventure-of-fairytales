package com.aof.buddies.mind.mc;

import com.aof.buddies.BuddiesMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tells minds what happened to creatures that keep their own AI (bosses, knights): damage taken and by whom, a boss
 * defeated, a player killed by a boss. One place, so their tuned combat code doesn't need touching. (Leafy and the
 * Cave Dweller report their own.)
 */
@Mod.EventBusSubscriber(modid = BuddiesMod.MODID)
public final class MindEvents {
    private MindEvents() {}

    static boolean reportsItself(Mob m) {
        return m instanceof com.aof.buddies.leafy.LeafyTravelerEntity || m instanceof com.aof.buddies.cavedweller.CaveDwellerEntity;
    }

    @SubscribeEvent
    public static void onDamage(LivingDamageEvent e) {
        if (e.getEntity() instanceof Mob mob && !mob.level().isClientSide && !reportsItself(mob) && e.getAmount() > 0)
            MindDriver.hurt(mob, e.getSource());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (!MindHost.ENABLED || e.getEntity().level().isClientSide) return;
        if (e.getEntity() instanceof Mob mob && isBoss(mob)) MindDriver.bossDefeated(mob);
        if (e.getEntity() instanceof ServerPlayer p && e.getSource().getEntity() instanceof Mob killer && isBoss(killer)) MindDriver.bossWon(killer, p);
    }

    static boolean isBoss(Mob m) {
        var mind = MindHost.of(m);
        return mind != null && ("boss".equals(mind.species.family) || mind.species.modules.contains("boss"));
    }
}
