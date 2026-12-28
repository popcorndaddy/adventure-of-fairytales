package com.aof.buddies.courier;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.entity.BunnyCourierEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Sending the Bunny Courier: {@link Errands} calls {@link #dispatch} when a player has something waiting (a quest
 * report, a village's letter); the courier runs in, blows his horn, hands it over and runs off.
 */
public final class Couriers {
    private Couriers() {}

    /** The letter changed hands. */
    public static void handedOver(Player p, String letter) {
        if (letter != null && letter.startsWith(Errands.PREFIX)) Errands.handedOver(p, letter);
        else BuddiesMod.LOG.info("Bunny Courier handed {} an unknown letter {}", p.getGameProfile().getName(), letter);
    }

    /** True if a courier for this player is already on his way. */
    public static boolean onTheWay(ServerPlayer p) {
        return !p.serverLevel().getEntitiesOfClass(BunnyCourierEntity.class, new AABB(p.blockPosition()).inflate(96),
                b -> b.isMessenger() && b.isAlive() && b.isFor(p)).isEmpty();
    }

    /** Sends a courier with {@code letter} to {@code p}. Returns false if there was nowhere to put him. */
    public static boolean dispatch(ServerPlayer p, String letter) {
        ServerLevel level = p.serverLevel();
        Vec3 at = spotNear(level, p, 9, 14, true);
        if (at == null) at = spotNear(level, p, 4, 8, false);
        if (at == null) return false;
        BunnyCourierEntity b = BuddiesMod.BUNNY_COURIER.get().create(level);
        if (b == null) return false;
        b.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360f, 0);
        b.finalizeSpawn(level, level.getCurrentDifficultyAt(b.blockPosition()), MobSpawnType.EVENT, null, null);
        b.makeMessenger(p, letter);
        level.addFreshEntity(b);
        BuddiesMod.LOG.info("Bunny Courier sent to {} with letter {}", p.getGameProfile().getName(), letter);
        return true;
    }

    /**
     * A spot he can stand on between min and max blocks from the player, at the player's own height give or take
     * a few blocks (so it works in caves too). Prefers spots behind the player when {@code behind} is set.
     */
    public static Vec3 spotNear(ServerLevel level, Player p, int min, int max, boolean behind) {
        var r = level.random;
        Vec3 look = p.getViewVector(1f).multiply(1, 0, 1);
        double base = Math.atan2(look.z, look.x) + (behind ? Math.PI : 0);
        for (int tries = 0; tries < 40; tries++) {
            double ang = base + (r.nextDouble() - 0.5) * (behind && tries < 20 ? Math.PI * 0.8 : Math.PI * 2);
            double dist = min + r.nextDouble() * (max - min);
            int x = (int) Math.floor(p.getX() + Math.cos(ang) * dist), z = (int) Math.floor(p.getZ() + Math.sin(ang) * dist);
            for (int dy = 0; dy <= 6; dy++)
                for (int sign : new int[]{-1, 1}) {
                    BlockPos q = new BlockPos(x, p.getBlockY() + dy * sign, z);
                    if (standable(level, q)) return Vec3.atBottomCenterOf(q);
                }
        }
        return null;
    }

    private static boolean standable(ServerLevel level, BlockPos q) {
        return level.isLoaded(q)
                && level.getBlockState(q).getCollisionShape(level, q).isEmpty() && level.getFluidState(q).isEmpty()
                && level.getBlockState(q.above()).getCollisionShape(level, q.above()).isEmpty()
                && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), Direction.UP);
    }
}
