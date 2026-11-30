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
 * The Bunny Courier as the story's postman. The pack's story script calls {@link #dispatch} when a player has a lost
 * letter waiting; the courier runs in, blows his horn, hands it over and runs off. On the hand-off he writes the
 * letter's id into the player's persistent data ("fairytale_delivered"), which the script turns into the page.
 */
public final class Couriers {
    private Couriers() {}

    /**
     * The letter changed hands. KubeJS keeps its own persistent data on every entity (saved apart from Forge's), and
     * that is what the story script reads as player.persistentData, so the letter's id goes there.
     */
    public static void handedOver(Player p, String letter) {
        if (letter != null && letter.startsWith(Errands.PREFIX)) { Errands.handedOver(p, letter); return; }
        net.minecraft.nbt.CompoundTag data = kubeData(p);
        net.minecraft.nbt.ListTag got = data.getList("fairytale_delivered", net.minecraft.nbt.Tag.TAG_STRING);
        got.add(net.minecraft.nbt.StringTag.valueOf(letter));
        data.put("fairytale_delivered", got);
        BuddiesMod.LOG.info("Bunny Courier handed {} letter {}", p.getGameProfile().getName(), letter);
    }

    private static java.lang.reflect.Method kjsData;
    private static boolean kjsLooked;

    private static net.minecraft.nbt.CompoundTag kubeData(Player p) {
        if (!kjsLooked) {
            kjsLooked = true;
            try { kjsData = net.minecraft.world.entity.Entity.class.getMethod("kjs$getPersistentData"); }
            catch (Throwable t) { BuddiesMod.LOG.warn("KubeJS persistent data not found, using Forge's: {}", t.toString()); }
        }
        if (kjsData != null) {
            try { return (net.minecraft.nbt.CompoundTag) kjsData.invoke(p); }
            catch (Throwable t) { BuddiesMod.LOG.warn("KubeJS persistent data failed: {}", t.toString()); }
        }
        return p.getPersistentData();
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
