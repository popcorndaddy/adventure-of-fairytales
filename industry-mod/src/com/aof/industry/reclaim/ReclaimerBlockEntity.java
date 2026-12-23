package com.aof.industry.reclaim;

import com.aof.industry.Registry;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Holds the item being taken apart and when the work began; the hammer's motion follows from that ({@link ReclaimMotion}).
 * At each blow: an anvil ring and sparks. At the last: the item breaks into shards, and its parts and raw experience pop out of
 * the front onto the ground (owner, 21 Dec 19:07: you pick them up yourself). Badly worn gear with gems gets a warning first;
 * offering it again within ten seconds goes ahead.
 */
public class ReclaimerBlockEntity extends BlockEntity {
    /** A Mending Sigil is bound to it. */
    private boolean mended() { return level != null && com.aof.industry.rune.SigilMark.on(level, worldPosition, com.aof.industry.rune.SigilType.MENDING); }
    private ItemStack item = ItemStack.EMPTY;
    private long start = -1;
    private UUID warned; private long warnedAt;

    public ReclaimerBlockEntity(BlockPos p, BlockState s) { super(Registry.RECLAIMER_BE.get(), p, s); }
    public ItemStack item() { return item; }
    /** Ticks since the work began (with partial ticks), or -1 when the hammer is at rest. */
    public double since(float pt) { return start < 0 || level == null ? -1 : level.getGameTime() - start + pt; }
    public Direction front() { return getBlockState().getValue(ReclaimerBlock.FACING); }
    boolean busy() { return start >= 0 && level != null && level.getGameTime() - start < ReclaimMotion.END; }

    void offer(Player p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);
        if (busy()) { p.displayClientMessage(Component.translatable("message.aof_industry.reclaimer.busy"), true); return; }
        if (!Reclaiming.accepts(held) || Reclaiming.reclaim(held.copyWithCount(1), level.getRecipeManager(), level.registryAccess(), level.random).isEmpty()) {
            p.displayClientMessage(Component.translatable("message.aof_industry.reclaimer.nothing"), true); return;
        }
        if (!mended() && Reclaiming.worn(held) && Reclaiming.hasGems(held) && !(p.getUUID().equals(warned) && level.getGameTime() - warnedAt < 200)) {
            warned = p.getUUID(); warnedAt = level.getGameTime();
            p.displayClientMessage(Component.translatable("message.aof_industry.reclaimer.worn"), true);
            level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BASS.get(), SoundSource.BLOCKS, 0.6f, 0.7f);
            return;
        }
        warned = null;
        item = p.getAbilities().instabuild ? held.copyWithCount(1) : held.split(1);
        start = level.getGameTime();
        level.playSound(null, worldPosition, SoundEvents.ANVIL_STEP, SoundSource.BLOCKS, 0.7f, 1.1f);
        sync();
    }

    public static void serverTick(Level l, BlockPos pos, BlockState s, ReclaimerBlockEntity be) {
        if (be.start < 0) return;
        long t = l.getGameTime() - be.start;
        ServerLevel sl = (ServerLevel) l;
        Vec3 on = be.world(ReclaimMotion.IX, ReclaimMotion.TOP + 0.5, ReclaimMotion.IZ);
        if (t == (long) ReclaimMotion.TAP1 || t == (long) ReclaimMotion.TAP2) {
            l.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, t == (long) ReclaimMotion.TAP1 ? 0.25f : 0.35f, 1.6f);
            sl.sendParticles(ParticleTypes.CRIT, on.x, on.y, on.z, t == (long) ReclaimMotion.TAP1 ? 4 : 7, 0.1, 0.05, 0.1, 0.25);
        }
        if (t == (long) ReclaimMotion.BREAK && !be.item.isEmpty()) be.breakIt(sl, on);
        if (t >= ReclaimMotion.END) { be.start = -1; be.sync(); }
    }
    /** The magic that lifts the hammer: a few violet motes round its head while it works. */
    public static void clientTick(Level l, BlockPos pos, BlockState s, ReclaimerBlockEntity be) {
        double t = be.since(0);
        if (t < 3 || t > ReclaimMotion.END - 6 || l.getGameTime() % 3 != 0) return;
        double[] head = ReclaimMotion.corners(ReclaimMotion.hammer(t))[7];
        Vec3 w = be.world(head[0], head[1], head[2]);
        l.addParticle(ParticleTypes.WITCH, w.x + (l.random.nextDouble() - .5) * .15, w.y, w.z + (l.random.nextDouble() - .5) * .15, 0, 0.01, 0);
    }
    private void breakIt(ServerLevel sl, Vec3 on) {
        Reclaiming.Result r = Reclaiming.reclaim(item, sl.getRecipeManager(), sl.registryAccess(), sl.random, mended());
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, item), on.x, on.y, on.z, 18, 0.12, 0.05, 0.12, 0.12);
        sl.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.45f, 1.25f);
        sl.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 0.9f, 0.9f);
        Vec3 out = Vec3.atLowerCornerOf(front().getNormal());
        for (ItemStack s : r.items()) {                            // they pop out of the front in arcs
            ItemEntity e = new ItemEntity(sl, on.x, on.y + 0.1, on.z, s);
            e.setDeltaMovement(out.x * 0.16 + (sl.random.nextDouble() - .5) * 0.14, 0.28 + sl.random.nextDouble() * 0.06, out.z * 0.16 + (sl.random.nextDouble() - .5) * 0.14);
            e.setDefaultPickUpDelay(); sl.addFreshEntity(e);
        }
        if (r.xp() > 0) ExperienceOrb.award(sl, on.add(out.scale(0.4)), r.xp());
        item = ItemStack.EMPTY;
        sync();
    }
    /** Broken mid-work: the item comes back whole. */
    void dropItem() {
        if (level == null || level.isClientSide || item.isEmpty()) return;
        net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + 1, worldPosition.getZ() + .5, item);
        item = ItemStack.EMPTY;
    }
    /** A point in model pixels (front at z = 0) in the world, turned with the block. */
    public Vec3 world(double x, double y, double z) {
        double dx = x / 16 - .5, dz = z / 16 - .5, rx, rz;
        switch (front()) {
            case SOUTH -> { rx = -dx; rz = -dz; }
            case EAST -> { rx = -dz; rz = dx; }
            case WEST -> { rx = dz; rz = -dx; }
            default -> { rx = dx; rz = dz; }
        }
        return new Vec3(worldPosition.getX() + .5 + rx, worldPosition.getY() + y / 16, worldPosition.getZ() + .5 + rz);
    }

    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (!item.isEmpty()) t.put("Item", item.save(new CompoundTag())); t.putLong("Start", start); }
    @Override public void load(CompoundTag t) { super.load(t); item = t.contains("Item") ? ItemStack.of(t.getCompound("Item")) : ItemStack.EMPTY; start = t.contains("Start") ? t.getLong("Start") : -1; }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(1); }
}
