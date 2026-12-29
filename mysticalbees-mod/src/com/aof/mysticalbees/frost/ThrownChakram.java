package com.aof.mysticalbees.frost;

import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The thrown Frost Chakram. Its path follows ChakramMotion; the server moves it, the client draws it spinning. */
public class ThrownChakram extends Projectile {
    enum Mode { OUT, HANG, BACK, RICOCHET }
    private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(ThrownChakram.class, EntityDataSerializers.ITEM_STACK);

    private Mode mode = Mode.OUT;
    private Vec3 origin = Vec3.ZERO, dir = new Vec3(0, 0, 1);
    private int phase, slot = -1, hops;
    private boolean offhand;
    private final Set<Integer> hit = new HashSet<>();
    private LivingEntity target;
    /** Client only: the spin, in degrees, now and last tick (for smooth drawing between ticks). */
    public float spin, spinO;

    public ThrownChakram(EntityType<? extends ThrownChakram> type, Level level) { super(type, level); setNoGravity(true); noPhysics = true; }

    public ItemStack item() { return entityData.get(ITEM); }
    boolean ricocheting() { return mode == Mode.RICOCHET; }

    /** Throws it from the player's hand. With {@code ricochet}, it goes for the mob the player looks at (within 12 blocks and
     *  20 degrees); with no such mob it flies as a plain throw and costs nothing. */
    public static ThrownChakram throwFrom(ServerLevel level, ServerPlayer p, ItemStack st, InteractionHand hand, boolean ricochet) {
        ThrownChakram t = Frost.THROWN_CHAKRAM.get().create(level);
        if (t == null) return null;
        Vec3 look = p.getLookAngle();
        Vec3 side = new Vec3(-look.z, 0, look.x).normalize().scale(hand == InteractionHand.MAIN_HAND ? 0.3 : -0.3);
        Vec3 start = p.getEyePosition().add(0, -0.25, 0).add(side).add(look.scale(0.6));
        t.moveTo(start.x, start.y, start.z, p.getYRot(), 0);
        t.setOwner(p);
        t.entityData.set(ITEM, st.copy());
        t.origin = start; t.dir = look;
        t.offhand = hand == InteractionHand.OFF_HAND;
        t.slot = t.offhand ? -1 : p.getInventory().selected;
        if (ricochet) {
            LivingEntity first = null;
            double best = -1;
            for (LivingEntity m : level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(FrostRules.THROW_RANGE), StormAbilities::validTarget)) {
                // the part of the mob level with the player's eyes, or as near to it as its body reaches: a mob right in front counts as aimed at
                var body = m.getBoundingBox();
                Vec3 eye = p.getEyePosition(), mid = body.getCenter();
                Vec3 level0 = new Vec3(mid.x, net.minecraft.util.Mth.clamp(eye.y, body.minY, body.maxY), mid.z).subtract(eye), to = mid.subtract(eye);
                if (level0.normalize().dot(look) > to.normalize().dot(look)) to = level0;
                if (!FrostRules.inCone(look.x, look.y, look.z, to.x, to.y, to.z) || !p.hasLineOfSight(m)) continue;
                double cos = to.normalize().dot(look);
                if (cos > best) { best = cos; first = m; }
            }
            if (first != null) { t.mode = Mode.RICOCHET; t.target = first; }
        }
        level.addFreshEntity(t);
        return t;
    }

    @Override protected void defineSynchedData() { entityData.define(ITEM, ItemStack.EMPTY); }

    @Override public void tick() {
        Vec3 before = position();
        super.tick();
        if (level().isClientSide) { clientTick(); return; }
        Entity owner = getOwner();
        if (!(owner instanceof Player p) || !p.isAlive() || p.level() != level()) { dropHere(); return; }
        if (tickCount > ChakramMotion.MAX_AWAY * 2) { giveBack(p); return; }
        if (tickCount > ChakramMotion.MAX_AWAY && mode != Mode.BACK) turnBack();
        boolean caught = false;
        Vec3 next = switch (mode) {
            case OUT -> {
                phase++;
                Vec3 n = origin.add(dir.scale(ChakramMotion.outDistance(phase, FrostRules.THROW_RANGE)));
                if (phase >= ChakramMotion.OUT_TICKS) { mode = Mode.HANG; phase = 0; }
                yield n;
            }
            case HANG -> { if (++phase >= ChakramMotion.HANG_TICKS) turnBack(); yield position(); }
            case BACK -> {
                phase++;
                Vec3 to = chest(p).subtract(position());
                double v = ChakramMotion.returnSpeed(phase);
                if (to.length() <= Math.max(ChakramMotion.CATCH, v)) { caught = true; yield position(); }
                yield position().add(to.normalize().scale(v));
            }
            case RICOCHET -> {
                if (target == null || !target.isAlive() || target.isRemoved()) { nextTarget(); yield position(); }
                Vec3 to = target.getBoundingBox().getCenter().subtract(position());
                double v = ChakramMotion.RICOCHET_SPEED;
                if (to.length() <= v + target.getBbWidth() * 0.5) {
                    strike(target, FrostRules.RICOCHET_CHILL);
                    hops++;
                    yield target.getBoundingBox().getCenter();
                }
                yield position().add(to.normalize().scale(v));
            }
        };
        if (caught) { giveBack(p); return; }
        // blocks stop it on the way out and between bounces; on the way back it passes through, like a loyal trident
        if (mode != Mode.BACK) {
            BlockHitResult b = level().clip(new ClipContext(position(), next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (b.getType() != HitResult.Type.MISS) {
                next = b.getLocation().subtract(next.subtract(position()).normalize().scale(0.2));
                level().playSound(null, b.getBlockPos(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.8f, 1.6f);
                turnBack();
            }
        }
        // anything in its path is cut, once a throw
        if (mode != Mode.RICOCHET) {
            AABB swept = getBoundingBox().expandTowards(next.subtract(position())).inflate(0.3);
            for (LivingEntity m : level().getEntitiesOfClass(LivingEntity.class, swept, StormAbilities::validTarget))
                if (!hit.contains(m.getId())) strike(m, FrostRules.THROW_CHILL);
        }
        if (mode == Mode.RICOCHET && hops > 0 && (target == null || hit.contains(target.getId()))) nextTarget();
        setDeltaMovement(next.subtract(before));
        setPos(next);
    }

    private void turnBack() { mode = Mode.BACK; phase = 0; target = null; }

    /** After a bounce: the nearest hostile within 8 blocks of the last one that it hasn't cut yet, or home. */
    private void nextTarget() {
        if (hops >= FrostRules.RICOCHET_TARGETS) { turnBack(); return; }
        Vec3 from = position();
        LivingEntity best = null;
        double bestD = FrostRules.RICOCHET_HOP * FrostRules.RICOCHET_HOP;
        for (LivingEntity m : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, from).inflate(FrostRules.RICOCHET_HOP), StormAbilities::validTarget)) {
            if (hit.contains(m.getId())) continue;
            double d = m.getBoundingBox().getCenter().distanceToSqr(from);
            if (d > bestD) continue;
            Vec3 c = m.getBoundingBox().getCenter();
            if (level().clip(new ClipContext(from, c, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
            bestD = d; best = m;
        }
        if (best == null) turnBack(); else target = best;
    }

    private void strike(LivingEntity m, int chill) {
        hit.add(m.getId());
        Entity owner = getOwner();
        m.invulnerableTime = 0;
        m.hurt(damageSources().thrown(this, owner == null ? this : owner), FrostRules.THROW_DAMAGE);
        if (owner instanceof ServerPlayer sp) { FrostAbilities.chill(sp, m, chill); }
        if (level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.SNOWFLAKE, m.getX(), m.getY(0.6), m.getZ(), 6, 0.2, 0.2, 0.2, 0.05);
        level().playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 0.7f, 1.5f);
        level().playSound(null, m.getX(), m.getY(), m.getZ(), SoundEvents.GLASS_HIT, SoundSource.PLAYERS, 0.6f, 1.8f);
    }

    static Vec3 chest(Player p) { return p.position().add(0, p.getBbHeight() * 0.6, 0); }

    /** Back in the hand it left (or anywhere in the inventory, or at the player's feet if it's full). */
    private void giveBack(Player p) {
        ItemStack st = item().copy();
        discard();
        if (st.isEmpty() || p.getAbilities().instabuild) return;
        var inv = p.getInventory();
        if (offhand && p.getOffhandItem().isEmpty()) p.setItemInHand(InteractionHand.OFF_HAND, st);
        else if (slot >= 0 && slot < 9 && inv.getItem(slot).isEmpty()) inv.setItem(slot, st);
        else if (!inv.add(st)) p.drop(st, false);
        level().playSound(null, p.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.7f, 1.6f);
    }

    /** Nobody to come back to: it drops where it is. */
    private void dropHere() {
        if (!item().isEmpty()) spawnAtLocation(item().copy(), 0.1f);
        discard();
    }

    private void clientTick() {
        spinO = spin;
        double speed = getDeltaMovement().length();
        spin += ChakramMotion.spinRate(speed);
        if (tickCount % 2 == 0) level().addParticle(ParticleTypes.SNOWFLAKE, getX(), getY(), getZ(), 0, 0, 0);
    }

    @Override public boolean isPickable() { return false; }
    @Override protected boolean canHitEntity(Entity e) { return false; }   // it cuts in tick(), not on the projectile path

    @Override protected void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.put("Chakram", item().save(new CompoundTag()));
        t.putInt("Slot", slot);
        t.putBoolean("Offhand", offhand);
    }
    @Override protected void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(ITEM, ItemStack.of(t.getCompound("Chakram")));
        slot = t.getInt("Slot");
        offhand = t.getBoolean("Offhand");
        turnBack();   // a chakram loaded from a save just comes home
    }

    /** For the self-test: run its flight to the end. */
    public void flyFor(int ticks) { for (int i = 0; i < ticks && !isRemoved(); i++) tick(); }
    public List<Integer> cut() { return new ArrayList<>(hit); }
}
