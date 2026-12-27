package com.aof.buddies.rift;

import com.aof.buddies.team.Teams;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A rift cut by a Rift Blade. It opens (see {@link RiftMotion}), and whoever made it, or anyone on their team, who walks
 * into it comes out at the blade's bound home. Once its maker has gone through it stays open three more seconds for the
 * team, then closes; if nobody uses it, it closes after twelve seconds. Never saved: a rift doesn't outlive the moment.
 */
public class RiftEntity extends Entity {
    private static final EntityDataAccessor<Integer> CLOSING = SynchedEntityData.defineId(RiftEntity.class, EntityDataSerializers.INT);
    static final int WAIT = 240, GRACE = 60;
    /** One rift per player: opening a new one closes the old. */
    private static final Map<UUID, RiftEntity> OPEN = new HashMap<>();
    private static final Map<UUID, Long> JUST_WENT = new HashMap<>();
    private UUID owner;
    private ResourceKey<Level> homeDim;
    private Vec3 home;
    private float homeYaw;
    private int closeAfter = -1;

    public RiftEntity(EntityType<? extends RiftEntity> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }

    void setup(ServerPlayer maker, ResourceKey<Level> dim, Vec3 at, float yaw) {
        owner = maker.getUUID(); homeDim = dim; home = at; homeYaw = yaw;
        OPEN.put(owner, this);
    }
    static void closeOld(ServerLevel l, UUID who) {
        RiftEntity old = OPEN.remove(who);
        if (old != null && !old.isRemoved()) old.startClosing();
    }

    @Override protected void defineSynchedData() { entityData.define(CLOSING, -1); }
    /** Age at which it began closing, or -1. */
    public int closing() { return entityData.get(CLOSING); }
    void startClosing() {
        if (closing() >= 0) return;
        entityData.set(CLOSING, tickCount);
        level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, .55f);
    }

    @Override public void tick() {
        super.tick();
        int c = closing();
        if (c >= 0 && tickCount - c >= RiftMotion.CLOSE) {
            if (!level().isClientSide) {
                ((ServerLevel) level()).sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.1, getZ(), 24, .05, .5, .05, .15);
                if (owner != null && OPEN.get(owner) == this) OPEN.remove(owner);
            }
            discard();
            return;
        }
        if (level().isClientSide) { clientTick(); return; }
        ServerLevel l = (ServerLevel) level();
        if (tickCount == 1) {
            l.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2f, .7f);
            l.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, .6f, 1.6f);
        }
        if (tickCount == RiftMotion.LINE) l.playSound(null, getX(), getY() + 1, getZ(), SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, .25f, 1.8f);
        if (owner == null || home == null) { startClosing(); return; }                  // made before a restart: nothing to lead to
        if (c < 0 && (tickCount > WAIT || closeAfter >= 0 && tickCount >= closeAfter)) { startClosing(); return; }
        if (c >= 0 || tickCount < RiftMotion.TEAR) return;                             // you can only step in once it has torn open
        AABB door = getBoundingBox().inflate(.1, 0, .1);
        for (ServerPlayer p : l.getEntitiesOfClass(ServerPlayer.class, door)) {
            if (p.isSpectator() || !p.isAlive()) continue;
            if (!p.getUUID().equals(owner) && !Teams.same(owner, p.getUUID())) continue;
            Long last = JUST_WENT.get(p.getUUID());
            if (last != null && l.getGameTime() - last < 40) continue;
            send(l, p);
        }
    }

    private void send(ServerLevel from, ServerPlayer p) {
        ServerLevel to = from.getServer().getLevel(homeDim);
        if (to == null) { p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.lost"), true); return; }
        Vec3 land = safeSpot(to, BlockPos.containing(home));
        if (land == null) { p.displayClientMessage(Component.translatable("item.aof_buddies.rift_blade.blocked"), true); return; }
        from.sendParticles(ParticleTypes.PORTAL, p.getX(), p.getY() + 1, p.getZ(), 40, .3, .6, .3, .4);
        from.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1, .8f);
        JUST_WENT.put(p.getUUID(), to.getGameTime());
        p.teleportTo(to, land.x, land.y, land.z, homeYaw, p.getXRot());
        p.resetFallDistance();
        to.sendParticles(ParticleTypes.REVERSE_PORTAL, land.x, land.y + 1, land.z, 50, .3, .7, .3, .08);
        to.playSound(null, land.x, land.y, land.z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1, 1.1f);
        if (p.getUUID().equals(owner) && closeAfter < 0) closeAfter = tickCount + GRACE;
    }

    /** Where to stand at home: the bound spot if there's room, otherwise the nearest spot with room within a few blocks. */
    public static Vec3 safeSpot(ServerLevel l, BlockPos want) {
        for (int r = 0; r <= 3; r++)
            for (int dy : new int[]{0, 1, -1, 2, 3, 4, 5, 6, -2})
                for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    BlockPos p = want.offset(dx, dy, dz);
                    if (fits(l, p)) return Vec3.atBottomCenterOf(p);
                }
        return null;
    }
    private static boolean fits(ServerLevel l, BlockPos p) {
        if (p.getY() <= l.getMinBuildHeight() || p.getY() >= l.getMaxBuildHeight() - 2) return false;
        BlockState feet = l.getBlockState(p), head = l.getBlockState(p.above()), floor = l.getBlockState(p.below());
        if (!feet.getCollisionShape(l, p).isEmpty() || !head.getCollisionShape(l, p.above()).isEmpty()) return false;
        if (!feet.getFluidState().isEmpty() || !head.getFluidState().isEmpty()) return false;
        if (floor.getCollisionShape(l, p.below()).isEmpty() || floor.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK) || floor.is(net.minecraft.world.level.block.Blocks.CACTUS)) return false;
        return !feet.is(net.minecraft.tags.BlockTags.FIRE) && !floor.getFluidState().is(net.minecraft.tags.FluidTags.LAVA);
    }

    /** Motes of light drawn in toward the tear while it's open. */
    private void clientTick() {
        int c = closing();
        float t = tickCount, w = RiftMotion.width(t, c >= 0 ? t - c : -1), h = RiftMotion.height(t, c >= 0 ? t - c : -1);
        if (w < .1f) return;
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        for (int i = 0; i < 2; i++) {
            double side = (random.nextDouble() - .5) * 2.4, up = (RiftMotion.HEIGHT - h) / 2 + random.nextDouble() * h;
            double x = getX() + Mth.cos(yaw) * side, z = getZ() + Mth.sin(yaw) * side;
            level().addParticle(ParticleTypes.PORTAL, x, getY() + up, z, (getX() - x) * 1.5, 0, (getZ() - z) * 1.5);
        }
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 96 * 96; }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
}
