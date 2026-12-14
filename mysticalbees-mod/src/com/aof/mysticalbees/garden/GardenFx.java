package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.Pollination;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.function.Predicate;

/**
 * Server pass every 40 ticks: forgets plots whose crop is gone, then lets Thriving crops near a player give off
 * the Thrive Glint now and then. Capped so a huge farm costs no more than a small one.
 */
public final class GardenFx {
    public static final int EVERY = 40, MAX_PER_PASS = 200;
    public static final double RANGE = 32, CHANCE = 0.3;
    /** Test hooks for /mysticalbees selftest: chance override (null in play) and the plots the last pass found near a player. */
    public static Double chanceOverride;
    public static int lastEligible;

    private GardenFx() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (now % EVERY == 0) pass(level, now);
    }

    public static int pass(ServerLevel level, long now) {
        return pass(level, now, p -> nearPlayer(level, p),
                p -> !level.isLoaded(p) || Pollination.tendable(level.getBlockState(p)));   // unloaded plots are kept, not loaded
    }

    /** A living player is within {@link #RANGE} blocks of the crop's centre. */
    public static boolean nearPlayer(ServerLevel level, BlockPos p) {
        return level.hasNearbyAlivePlayer(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, RANGE);
    }

    /** Returns the particles sent. {@code watched}: a player is close enough to see it. {@code stillACrop}: keep the plot. */
    public static int pass(ServerLevel level, long now, Predicate<BlockPos> watched, Predicate<BlockPos> stillACrop) {
        GardenData data = GardenData.get(level);
        data.prune(now, stillACrop);
        double chance = chanceOverride != null ? chanceOverride : CHANCE;
        int[] sent = {0}, eligible = {0};
        data.forEachThriving(now, (p, plot) -> {
            if (sent[0] >= MAX_PER_PASS || !watched.test(p)) return;
            eligible[0]++;
            if (level.getRandom().nextDouble() >= chance) return;
            level.sendParticles(MysticalBees.THRIVE_GLINT.get(), p.getX() + 0.5, p.getY() + 0.45, p.getZ() + 0.5, 1, 0.25, 0.2, 0.25, 0);
            sent[0]++;
        });
        lastEligible = eligible[0];
        return sent[0];
    }
}
