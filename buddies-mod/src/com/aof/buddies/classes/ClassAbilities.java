package com.aof.buddies.classes;

import com.aof.buddies.BuddiesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Each path's signature ability, used with the Path Ability key. Cooldowns are kept on the player, so they survive relogging. */
public class ClassAbilities {
    static final String READY = "aof_ability_ready", TOLD = "aof_ability_told", MARK = "aof_marked_until", PROSPECT = "aof_prospect", HIDDEN = "aof_vanished_until", FROZEN = "aof_frozen_until";

    public static void use(ServerPlayer p) {
        PlayerClass c = ClassData.get(p);
        if (c == null) { bar(p, Component.literal("Choose your path first."), 0xFF9B8E); return; }
        long now = p.level().getGameTime();
        long ready = p.getPersistentData().getLong(READY);
        if (now < ready) {
            bar(p, Component.literal(c.ability + " is ready in " + PlayerClass.time((ready - now + 19) / 20)), 0xA39C8C);
            return;
        }
        boolean done = switch (c) {
            case HUMAN -> secondWind(p);
            case KNIGHT -> rally(p);
            case RANGER -> huntersMark(p);
            case MAGE -> frostNova(p);
            case FARMER -> bountifulGrowth(p);
            case MINER -> prospectorsSense(p);
            case ROGUE -> vanish(p);
        };
        if (!done) return;                       // nothing to aim at, no room: no cooldown spent
        p.getPersistentData().putLong(READY, now + c.cooldown * 20L);
        p.getPersistentData().putBoolean(TOLD, false);
        bar(p, Component.literal(c.ability + "!"), c.color);
    }

    static void bar(ServerPlayer p, Component text, int rgb) {
        p.displayClientMessage(text.copy().withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))), true);
    }

    // ---------------------------------------------------------------- the seven abilities

    private static boolean secondWind(ServerPlayer p) {
        p.heal(6f);
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0));
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.2, p.getZ(), 8, 0.5, 0.5, 0.5, 0.1);
        l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 1f, 1.2f);
        l.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 1.4f);
        return true;
    }

    private static boolean rally(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        for (ServerPlayer o : l.getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(10), x -> !x.isSpectator())) {
            o.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
            o.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
            l.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, o.getX(), o.getY() + 1, o.getZ(), 12, 0.4, 0.6, 0.4, 0.2);
        }
        for (int i = 0; i < 40; i++) {
            double a = i * Math.PI * 2 / 40;
            l.sendParticles(ParticleTypes.END_ROD, p.getX() + Math.cos(a) * 3, p.getY() + 0.2, p.getZ() + Math.sin(a) * 3, 1, 0, 0, 0, 0);
        }
        l.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE, SoundSource.PLAYERS, 1.2f, 0.8f);
        l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 0.6f);
        return true;
    }

    private static boolean huntersMark(ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(48));
        BlockHitResult wall = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p, eye, end, p.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e != p, eye.distanceToSqr(end));
        if (hit == null || !(hit.getEntity() instanceof LivingEntity target)) {
            bar(p, Component.literal("Look at a creature to mark it."), 0xA39C8C);
            return false;
        }
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0));
        target.getPersistentData().putLong(MARK, p.level().getGameTime() + 300);
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() + 0.3, target.getZ(), 16, 0.3, 0.2, 0.3, 0.2);
        l.playSound(null, target.blockPosition(), SoundEvents.CROSSBOW_LOADING_END, SoundSource.PLAYERS, 1f, 1.4f);
        return true;
    }

    private static boolean frostNova(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        long now = l.getGameTime();
        int hit = 0;
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(5),
                e -> e != p && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy && e.distanceToSqr(p) <= 25)) {
            e.hurt(p.damageSources().indirectMagic(p, p), 4f);
            // frozen solid for 2 s (can't move or attack), then slowed for 2 more
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, false, false, true));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 9, false, false, true));
            e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() + 40));
            e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0);
            e.getPersistentData().putLong(FROZEN, now + 40);
            encase(l, e, now + 40);
            l.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 25, 0.4, 0.6, 0.4, 0.05);
            l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.ICE.defaultBlockState()),
                    e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 30, 0.4, 0.6, 0.4, 0.1);
            hit++;
        }
        // the nova: three rings of frost racing out across the ground, ice shards and a cold burst
        for (int ring = 0; ring < 3; ring++) {
            double r = 1.0 + ring * 1.6, speed = 0.25 + ring * 0.12;
            for (int i = 0; i < 64; i++) {
                double a = i * Math.PI * 2 / 64 + ring * 0.2;
                double cx = Math.cos(a), cz = Math.sin(a);
                l.sendParticles(ParticleTypes.SNOWFLAKE, p.getX() + cx * r, p.getY() + 0.15, p.getZ() + cz * r, 0, cx * speed, 0.01, cz * speed, 1);
                if (i % 2 == 0) l.sendParticles(ParticleTypes.ITEM_SNOWBALL, p.getX() + cx * r, p.getY() + 0.3, p.getZ() + cz * r, 1, 0.05, 0.05, 0.05, 0.02);
            }
        }
        l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.PACKED_ICE.defaultBlockState()),
                p.getX(), p.getY() + 0.2, p.getZ(), 80, 2.2, 0.1, 2.2, 0.15);
        l.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.5, p.getZ(), 30, 1.5, 0.3, 1.5, 0.05);
        l.playSound(null, p.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2f, 0.5f);
        l.playSound(null, p.blockPosition(), SoundEvents.POWDER_SNOW_BREAK, SoundSource.PLAYERS, 1.4f, 0.7f);
        l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1f, 0.6f);
        if (hit == 0) bar(p, Component.literal("The frost finds no enemies."), 0xA39C8C);
        return true;
    }

    /** A block of ice around a frozen creature, sized to it, that shatters when the freeze ends. */
    private static void encase(ServerLevel l, LivingEntity e, long until) {
        Display.BlockDisplay d = EntityType.BLOCK_DISPLAY.create(l);
        if (d == null) return;
        float w = e.getBbWidth() + 0.3f, h = e.getBbHeight() + 0.2f;
        CompoundTag t = new CompoundTag();
        t.put("block_state", NbtUtils.writeBlockState(net.minecraft.world.level.block.Blocks.ICE.defaultBlockState()));
        CompoundTag tr = new CompoundTag();
        tr.put("left_rotation", floats(0, 0, 0, 1));
        tr.put("right_rotation", floats(0, 0, 0, 1));
        tr.put("translation", floats(-w / 2, -0.05f, -w / 2));
        tr.put("scale", floats(w, h, w));
        t.put("transformation", tr);
        d.load(t);
        d.setPos(e.getX(), e.getY(), e.getZ());
        d.addTag(PROSPECT);
        l.addFreshEntity(d);
        GLOWS.add(new Glow(l, d, until, true));
    }

    private static net.minecraft.nbt.ListTag floats(float... v) {
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (float f : v) list.add(net.minecraft.nbt.FloatTag.valueOf(f));
        return list;
    }

    private static boolean bountifulGrowth(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        int grown = 0;
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-7, -2, -7), c.offset(7, 2, 7))) {
            BlockState s = l.getBlockState(b);
            if (s.getBlock() instanceof CropBlock crop && !crop.isMaxAge(s)) {
                l.setBlock(b, crop.getStateForAge(Math.min(crop.getMaxAge(), crop.getAge(s) + 2)), 2);
                l.sendParticles(ParticleTypes.HAPPY_VILLAGER, b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
                grown++;
            }
        }
        for (net.minecraft.world.entity.AgeableMob a : l.getEntitiesOfClass(net.minecraft.world.entity.AgeableMob.class, p.getBoundingBox().inflate(8), net.minecraft.world.entity.AgeableMob::isBaby)) {
            a.setAge(0);
            l.sendParticles(ParticleTypes.HAPPY_VILLAGER, a.getX(), a.getY() + 0.5, a.getZ(), 6, 0.3, 0.3, 0.3, 0);
            grown++;
        }
        if (grown == 0) { bar(p, Component.literal("Nothing nearby is growing."), 0xA39C8C); return false; }
        l.playSound(null, c, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1f, 0.9f);
        l.playSound(null, c, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 0.8f);
        return true;
    }

    private record Glow(ServerLevel level, Entity entity, long until, boolean ice) {}
    private static final List<Glow> GLOWS = new ArrayList<>();

    private static boolean prospectorsSense(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        long until = l.getGameTime() + 160;
        int found = 0;
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-11, -11, -11), c.offset(11, 11, 11))) {
            if (found >= 60) break;
            BlockState s = l.getBlockState(b);
            if (!s.is(Tags.Blocks.ORES) || b.distSqr(c) > 121) continue;
            Display.BlockDisplay d = EntityType.BLOCK_DISPLAY.create(l);
            if (d == null) break;
            CompoundTag t = new CompoundTag();
            t.put("block_state", NbtUtils.writeBlockState(s));
            d.load(t);
            d.setPos(b.getX(), b.getY(), b.getZ());
            d.setGlowingTag(true);
            d.addTag(PROSPECT);
            l.addFreshEntity(d);
            GLOWS.add(new Glow(l, d, until, false));
            found++;
        }
        l.playSound(null, c, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 0.7f);
        if (found == 0) bar(p, Component.literal("No ore within 11 blocks."), 0xA39C8C);
        return true;
    }

    private static boolean vanish(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, false, false, true));
        p.getPersistentData().putLong(HIDDEN, l.getGameTime() + 120);
        loseTrail(p);
        l.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 0.8, p.getZ(), 30, 0.4, 0.6, 0.4, 0.02);
        l.playSound(null, p.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1f, 1f);
        return true;
    }

    static boolean hidden(LivingEntity e) {
        return e instanceof ServerPlayer p && p.level().getGameTime() < p.getPersistentData().getLong(HIDDEN);
    }

    private static void loseTrail(ServerPlayer p) {
        for (Mob m : p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(32), m -> m.getTarget() == p)) {
            m.setTarget(null);
            m.getNavigation().stop();
        }
    }

    private static void reveal(ServerPlayer p) {
        p.getPersistentData().remove(HIDDEN);
        p.removeEffect(MobEffects.INVISIBILITY);
        bar(p, Component.literal("You strike from the shadows and are seen."), 0x6FA3C9);
    }

    // ---------------------------------------------------------------- upkeep

    /** While a rogue is vanished, nothing can pick them as a target. */
    @SubscribeEvent
    public void onTarget(net.minecraftforge.event.entity.living.LivingChangeTargetEvent e) {
        if (e.getNewTarget() != null && hidden(e.getNewTarget())) e.setCanceled(true);
    }

    /** A creature frozen by Frost Nova can't attack until the ice breaks. */
    @SubscribeEvent
    public void onFrozenAttack(net.minecraftforge.event.entity.living.LivingAttackEvent e) {
        if (e.getSource().getEntity() instanceof LivingEntity a && a.level().getGameTime() < a.getPersistentData().getLong(FROZEN)) e.setCanceled(true);
    }

    /** Attacking from Vanish breaks it. */
    @SubscribeEvent
    public void onAttack(net.minecraftforge.event.entity.player.AttackEntityEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && hidden(p)) reveal(p);
    }

    /** Breaking a highlighted ore removes its glow straight away. */
    @SubscribeEvent
    public void onBreak(net.minecraftforge.event.level.BlockEvent.BreakEvent e) {
        for (Glow g : GLOWS) if (!g.ice && g.entity.blockPosition().equals(e.getPos())) g.entity.discard();
    }

    @SubscribeEvent
    public void onHurt(LivingHurtEvent e) {
        LivingEntity t = e.getEntity();
        if (t.level().isClientSide || !t.getPersistentData().contains(MARK)) return;
        if (t.level().getGameTime() < t.getPersistentData().getLong(MARK)) e.setAmount(e.getAmount() * 1.25f);
        else t.getPersistentData().remove(MARK);
    }

    /** Prospector's Sense highlights fade after their time is up. */
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        for (Iterator<Glow> it = GLOWS.iterator(); it.hasNext(); ) {
            Glow g = it.next();
            if (g.ice) {
                if (g.entity.isAlive() && g.level.getGameTime() < g.until) continue;
                // the ice shatters
                g.level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.ICE.defaultBlockState()),
                        g.entity.getX(), g.entity.getY() + 1, g.entity.getZ(), 40, 0.4, 0.6, 0.4, 0.2);
                g.level.playSound(null, g.entity.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.9f, 1.3f);
                g.entity.discard(); it.remove();
                continue;
            }
            if (!g.entity.isAlive() || g.level.getGameTime() >= g.until || g.level.getBlockState(g.entity.blockPosition()).isAir()) { g.entity.discard(); it.remove(); }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        var d = p.getPersistentData();
        if (hidden(p)) loseTrail(p);
        if (!d.contains(READY) || d.getBoolean(TOLD) || p.level().getGameTime() < d.getLong(READY)) return;
        d.putBoolean(TOLD, true);
        PlayerClass c = ClassData.get(p);
        if (c == null) return;
        bar(p, Component.literal(c.ability + " is ready"), c.color);
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.7f, 1.6f);
    }

    /** Ore highlights are temporary: any left in a saved chunk (server stopped mid-glow) are dropped when it loads. */
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() && e.getEntity().getTags().contains(PROSPECT)) e.setCanceled(true);
    }

    public ClassAbilities() {}
}
