package com.aof.industry.gear;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** A Grapple Gun's claw on its line: it flies out, bites a block (or, from the Voidstone gun, a mob or an item), and the line is hauled in. */
public final class GrappleHook extends Entity implements net.minecraftforge.entity.IEntityAdditionalSpawnData {
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(GrappleHook.class, EntityDataSerializers.INT),
            /** Ticks of age when it bit (-1 while flying), and the entity it holds (-1 for a block). */
            BIT = SynchedEntityData.defineId(GrappleHook.class, EntityDataSerializers.INT), HELD = SynchedEntityData.defineId(GrappleHook.class, EntityDataSerializers.INT);
    private static final net.minecraft.tags.TagKey<EntityType<?>> NEVER = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, new net.minecraft.resources.ResourceLocation("aof_industry", "grapple_never"));
    private ItemStack rope = ItemStack.EMPTY; private InteractionHand hand = InteractionHand.MAIN_HAND;
    public boolean chain, voidstone; private int reach, swift, stuck; private Vec3 fly = Vec3.ZERO, was = Vec3.ZERO; private BlockPos on; public int age;

    public GrappleHook(EntityType<? extends GrappleHook> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }
    public GrappleHook(Player p, InteractionHand hand, ItemStack rope, boolean chain, boolean voidstone, int reach, int swift) {
        this(Registry.GRAPPLE_HOOK.get(), p.level());
        this.rope = rope; this.hand = hand; this.chain = chain; this.voidstone = voidstone; this.reach = reach; this.swift = swift;
        entityData.set(OWNER, p.getId()); fly = p.getLookAngle().scale(GrappleMotion.FLY); Vec3 at = p.getEyePosition(); setPos(at.x, at.y - 0.1, at.z);
        setYRot(p.getYRot()); setXRot(p.getXRot()); setDeltaMovement(fly);
    }
    @Override protected void defineSynchedData() { entityData.define(OWNER, -1); entityData.define(BIT, -1); entityData.define(HELD, -1); }
    public int ownerId() { return entityData.get(OWNER); }
    public Player owner() { return level().getEntity(ownerId()) instanceof Player p ? p : null; }
    public int bit() { return entityData.get(BIT); }
    public boolean holding() { return entityData.get(HELD) >= 0; }
    private Entity held() { return holding() ? level().getEntity(entityData.get(HELD)) : null; }

    @Override public void tick() {
        super.tick(); age++;
        Player p = owner();
        if (level().isClientSide) { if (p != null && bit() < 0) setPos(position().add(getDeltaMovement())); if (p != null && p.isLocalPlayer()) haul(p); else if (holding() && held() != null) follow(held()); return; }
        if (p == null || p.isRemoved() || !p.isAlive() || p.level() != level() || !(p.getItemInHand(hand).getItem() instanceof GrappleGunItem)) { cut(); return; }
        if (bit() < 0) { fly(p); return; }
        p.resetFallDistance();
        Entity h = held();
        if (holding()) {
            if (h == null || h.isRemoved() || !h.isAlive()) { release(); return; }
            follow(h); Vec3 to = p.getEyePosition().add(0, -0.6, 0).subtract(h.position()); double left = to.length();
            if (left < (h instanceof ItemEntity ? 1.2 : 2.2) || age - bit() > 120) { h.setDeltaMovement(h.getDeltaMovement().scale(0.2)); release(); return; }
            h.setDeltaMovement(to.scale(GrappleMotion.haul(age - bit(), left, swift) / left)); h.hasImpulse = true; h.hurtMarked = true; h.resetFallDistance();
            return;
        }
        if (on != null && level().getBlockState(on).isAir()) { release(); return; }                    // what it bit is gone
        double left = distanceTo(p); if (age - bit() > GrappleMotion.BITE + GrappleMotion.RAMP) { stuck = p.position().distanceToSqr(was) < 0.01 ? stuck + 1 : 0; }
        was = p.position();
        if (left < 1.9 || stuck > 12 || left > reach + 6) release();
    }
    private void follow(Entity h) { setPos(h.getX(), h.getY() + h.getBbHeight() * 0.6, h.getZ()); }
    private void fly(Player p) {
        Vec3 from = position(), to = from.add(fly);
        HitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) to = hit.getLocation();
        if (voidstone) {
            var e = ProjectileUtil.getEntityHitResult(level(), this, from, to, new AABB(from, to).inflate(1), x -> x != p && canPull(x), 0.4f);
            if (e != null) { entityData.set(HELD, e.getEntity().getId()); bite(e.getLocation()); return; }
        }
        setPos(to);
        if (hit.getType() == HitResult.Type.BLOCK) { on = ((net.minecraft.world.phys.BlockHitResult) hit).getBlockPos(); bite(to); }
        else if (to.distanceTo(p.getEyePosition()) >= reach) { level().playSound(null, p.blockPosition(), SoundEvents.CHAIN_FALL, SoundSource.PLAYERS, 0.6f, 1.2f); release(); }
    }
    /** Mobs and loose items, but never bosses, players, or anything too big to drag. */
    private static boolean canPull(Entity e) {
        return e instanceof ItemEntity || e instanceof Mob m && m.isAlive() && m.canChangeDimensions() && m.getBbWidth() < 2.5f && !m.getType().is(NEVER) && !m.getType().is(net.minecraftforge.common.Tags.EntityTypes.BOSSES) && !m.isPassenger();
    }
    private void bite(Vec3 at) {
        setPos(at); setDeltaMovement(Vec3.ZERO); entityData.set(BIT, age);
        level().playSound(null, blockPosition(), holding() ? SoundEvents.TRIDENT_HIT : SoundEvents.TRIDENT_HIT_GROUND, SoundSource.PLAYERS, 0.9f, 1.25f);
    }
    /** On the player's own side: hauls them in (the game lets each player move themselves). */
    private void haul(Player p) {
        if (bit() < 0 || holding()) return;
        hauled++;
        Vec3 to = position().subtract(p.position().add(0, p.getBbHeight() * 0.55, 0)); double left = to.length(); if (left < 1.3) return;
        double v = GrappleMotion.haul(hauled, left, swift); if (v <= 0) return;
        p.setDeltaMovement(p.getDeltaMovement().scale(0.25).add(to.scale(v * 0.75 / left)).add(0, 0.03, 0));
        if (p.onGround() && to.y > 0.5) p.setDeltaMovement(p.getDeltaMovement().add(0, 0.12, 0));
    }
    private int hauled;

    /** Let go: the line is wound back in. */
    public void release() {
        Player p = owner(); if (isRemoved()) return;
        if (p != null && bit() >= 0 && !holding() && distanceTo(p) < 2.6) { Vec3 v = p.getDeltaMovement(); p.setDeltaMovement(v.x * 0.5, 0.42, v.z * 0.5); p.hurtMarked = true; }     // up over the edge it bit
        if (!rope.isEmpty()) { if (p != null) p.getInventory().placeItemBackInInventory(rope); else spawnAtLocation(rope); rope = ItemStack.EMPTY; }
        level().playSound(null, p == null ? blockPosition() : p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.PLAYERS, 0.5f, 1.6f);
        discard();
    }
    /** The line was cut: the rope stays where it's hooked. */
    private void cut() { if (!rope.isEmpty()) { var e = spawnAtLocation(rope, 0.1f); if (e != null) e.setUnlimitedLifetime(); } discard(); }

    @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 128 * 128; }
    @Override protected void addAdditionalSaveData(CompoundTag t) { if (!rope.isEmpty()) t.put("Rope", rope.save(new CompoundTag())); }
    @Override protected void readAdditionalSaveData(CompoundTag t) { rope = ItemStack.of(t.getCompound("Rope")); }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
    @Override public void writeSpawnData(net.minecraft.network.FriendlyByteBuf b) { b.writeBoolean(chain); b.writeBoolean(voidstone); b.writeVarInt(swift); b.writeVarInt(ownerId()); b.writeDouble(fly.x); b.writeDouble(fly.y); b.writeDouble(fly.z); b.writeBoolean(hand == InteractionHand.MAIN_HAND); }
    @Override public void readSpawnData(net.minecraft.network.FriendlyByteBuf b) { chain = b.readBoolean(); voidstone = b.readBoolean(); swift = b.readVarInt(); entityData.set(OWNER, b.readVarInt()); setDeltaMovement(b.readDouble(), b.readDouble(), b.readDouble()); hand = b.readBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND; }
    public InteractionHand hand() { return hand; }
}
