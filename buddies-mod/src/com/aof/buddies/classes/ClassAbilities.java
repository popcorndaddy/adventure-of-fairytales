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
import net.minecraft.world.entity.player.Player;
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

/**
 * Each path's two abilities: the signature (Path Ability key, rank I) and the second (sneak + the key, rank II).
 * Ranks III and V strengthen them (PathRanks). Cooldowns are kept on the player, so they survive relogging.
 */
public class ClassAbilities {
    static final String READY = "aof_ability_ready", TOLD = "aof_ability_told", READY2 = "aof_ability2_ready", TOLD2 = "aof_ability2_told",
            MARK = "aof_marked_until", MARK_MUL = "aof_marked_mul", PROSPECT = "aof_prospect", HIDDEN = "aof_vanished_until", FROZEN = "aof_frozen_until",
            STRIKE = "aof_vanish_strike", STRIDE = "aof_stride_until", VOLLEY = "aof_volley_until", VOLLEY_TAG = "aof_volley",
            VOLLEY_MARK = "aof_volley_mark", EARTH = "aof_earth_until", SURGE = "aof_surge_until", CHARGE = "aof_charge_until";

    /** Cooldown in seconds, after mastery and capstone changes. */
    static int cooldown(PlayerClass c, int rank, boolean second) {
        double s = second ? c.cooldown2 : c.cooldown;
        if (c == PlayerClass.HUMAN && rank >= 4) s *= 0.85;
        if (rank >= 5) switch (c) {
            case KNIGHT -> { if (second) s = 12; }
            case MAGE -> s *= 0.7;
            case FARMER -> s *= 0.5;
            case ROGUE -> { if (second) s = 8; }
            default -> {}
        }
        return (int) Math.round(s);
    }

    public static void use(ServerPlayer p, boolean second) {
        PlayerClass c = ClassData.get(p);
        if (c == null) { bar(p, Component.literal("Choose your path first."), 0xFF9B8E); return; }
        int rank = PathRanks.rank(p);
        String name = second ? c.ability2 : c.ability;
        if (second && rank < 2) { bar(p, Component.literal("Reach " + c.title + " Rank II to unlock " + c.ability2 + "."), 0xA39C8C); return; }
        long now = p.level().getGameTime();
        String key = second ? READY2 : READY;
        long ready = p.getPersistentData().getLong(key);
        if (now < ready) {
            bar(p, Component.literal(name + " is ready in " + PlayerClass.time((ready - now + 19) / 20)), 0xA39C8C);
            return;
        }
        boolean done = second ? switch (c) {
            case HUMAN -> stride(p, rank);
            case KNIGHT -> shieldCharge(p, rank);
            case RANGER -> volley(p, rank);
            case MAGE -> manaSurge(p, rank);
            case FARMER -> herdersCall(p, rank);
            case MINER -> earthbreaker(p, rank);
            case ROGUE -> shadowstep(p, rank);
        } : switch (c) {
            case HUMAN -> secondWind(p, rank);
            case KNIGHT -> rally(p, rank);
            case RANGER -> huntersMark(p, rank);
            case MAGE -> frostNova(p, rank);
            case FARMER -> bountifulGrowth(p, rank);
            case MINER -> prospectorsSense(p, rank);
            case ROGUE -> vanish(p, rank);
        };
        if (!done) return;                       // nothing to aim at, no room: no cooldown spent
        p.getPersistentData().putLong(key, now + cooldown(c, rank, second) * 20L);
        PathRanks.award(p, second ? "second" : "ability");
        p.getPersistentData().putBoolean(second ? TOLD2 : TOLD, false);
        bar(p, Component.literal(name + "!"), c.color);
    }

    static void bar(ServerPlayer p, Component text, int rgb) {
        p.displayClientMessage(text.copy().withStyle(Style.EMPTY.withColor(TextColor.fromRgb(rgb))), true);
    }

    // ---------------------------------------------------------------- the seven abilities

    private static boolean secondWind(ServerPlayer p, int rank) {
        p.heal(rank >= 3 ? 16f : 12f);
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1));
        p.removeEffect(MobEffects.POISON);
        p.removeEffect(MobEffects.WITHER);
        if (rank >= 5) p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.2, p.getZ(), 8, 0.5, 0.5, 0.5, 0.1);
        l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 1f, 1.2f);
        l.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 1.4f);
        return true;
    }

    private static boolean rally(ServerPlayer p, int rank) {
        ServerLevel l = p.serverLevel();
        int t = rank >= 3 ? 280 : 200;
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, t, 0));
        for (ServerPlayer o : l.getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(12), x -> !x.isSpectator() && x.distanceToSqr(p) <= 144)) {
            o.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, t, 1));
            o.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, t, 2));
            if (rank >= 5 && o != p) o.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, t, 0));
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

    /** The living thing under the crosshair, up to `range` blocks away, or null. */
    static LivingEntity looked(ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(range));
        BlockHitResult wall = p.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p, eye, end, p.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e != p, eye.distanceToSqr(end));
        return hit != null && hit.getEntity() instanceof LivingEntity t ? t : null;
    }

    static void mark(ServerPlayer by, LivingEntity t, int rank) {
        t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 600, 0));
        t.getPersistentData().putLong(MARK, by.level().getGameTime() + 600);
        t.getPersistentData().putFloat(MARK_MUL, rank >= 3 ? 1.5f : 1.35f);
        by.serverLevel().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + t.getBbHeight() + 0.3, t.getZ(), 12, 0.3, 0.2, 0.3, 0.2);
    }

    /** Up to 10 enemies in front of you (the one under the crosshair first, then the nearest to it), 30 seconds. */
    private static boolean huntersMark(ServerPlayer p, int rank) {
        LivingEntity aimed = looked(p, 48);
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        List<LivingEntity> found = new ArrayList<>(p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48), e ->
                e != p && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy && e.distanceToSqr(p) <= 48 * 48 && p.hasLineOfSight(e)
                        && e.getEyePosition().subtract(eye).normalize().dot(look) > 0.82));     // within about 35 degrees of where you look
        found.sort(java.util.Comparator.comparingDouble(e -> -e.getEyePosition().subtract(eye).normalize().dot(look)));
        if (aimed != null) { found.remove(aimed); found.add(0, aimed); }
        if (found.isEmpty()) { bar(p, Component.literal("No enemies in sight to mark."), 0xA39C8C); return false; }
        for (LivingEntity t : found.subList(0, Math.min(10, found.size()))) mark(p, t, rank);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_LOADING_END, SoundSource.PLAYERS, 1f, 1.4f);
        bar(p, Component.literal("Marked " + Math.min(10, found.size())), 0x8FC07A);
        return true;
    }

    private static boolean frostNova(ServerPlayer p, int rank) {
        ServerLevel l = p.serverLevel();
        long now = l.getGameTime();
        int hit = 0;
        double reach = rank >= 3 ? 7 : 5;
        int freeze = rank >= 3 ? 60 : 40;
        var power = net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks", "spell_power"));
        float dmg = 8f * (float) (power != null && p.getAttribute(power) != null ? p.getAttributeValue(power) : 1.0);
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(reach),
                e -> e != p && e.isAlive() && e instanceof net.minecraft.world.entity.monster.Enemy && e.distanceToSqr(p) <= reach * reach)) {
            e.hurt(p.damageSources().indirectMagic(p, p), dmg);
            // frozen solid for 2 s (can't move or attack), then slowed for 2 more
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, false, false, true));
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, freeze, 9, false, false, true));
            e.setTicksFrozen(Math.max(e.getTicksFrozen(), e.getTicksRequiredToFreeze() + freeze));
            e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0);
            e.getPersistentData().putLong(FROZEN, now + freeze);
            encase(l, e, now + freeze);
            l.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 25, 0.4, 0.6, 0.4, 0.05);
            l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.ICE.defaultBlockState()),
                    e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 30, 0.4, 0.6, 0.4, 0.1);
            hit++;
        }
        // the nova: three rings of frost racing out across the ground, ice shards and a cold burst
        for (int ring = 0; ring < 3; ring++) {
            double r = 1.0 + ring * (reach - 1) / 3, speed = 0.25 + ring * 0.12;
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

    private static boolean bountifulGrowth(ServerPlayer p, int rank) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        int grown = 0, r = rank >= 3 ? 12 : 9;
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-r, -2, -r), c.offset(r, 2, r))) {
            BlockState s = l.getBlockState(b);
            if (s.getBlock() instanceof CropBlock crop && !crop.isMaxAge(s)) {
                l.setBlock(b, crop.getStateForAge(Math.min(crop.getMaxAge(), crop.getAge(s) + 3)), 2);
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

    private static boolean prospectorsSense(ServerPlayer p, int rank) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        long until = l.getGameTime() + 200;
        int found = 0, r = rank >= 3 ? 24 : 16;
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r))) {
            if (found >= 120) break;
            BlockState s = l.getBlockState(b);
            if (!s.is(Tags.Blocks.ORES) || b.distSqr(c) > r * r) continue;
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
        if (found == 0) bar(p, Component.literal("No ore within " + r + " blocks."), 0xA39C8C);
        return true;
    }

    private static boolean vanish(ServerPlayer p, int rank) {
        hide(p, rank >= 3 ? 200 : 160, true);
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 0.8, p.getZ(), 30, 0.4, 0.6, 0.4, 0.02);
        l.playSound(null, p.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1f, 1f);
        return true;
    }

    /** Unseen for `ticks`; strike = the first hit out of it deals double damage. */
    static void hide(ServerPlayer p, int ticks, boolean strike) {
        ServerLevel l = p.serverLevel();
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1, false, false, true));
        p.getPersistentData().putLong(HIDDEN, l.getGameTime() + ticks);
        p.getPersistentData().putBoolean(STRIKE, strike);
        loseTrail(p);
    }

    // ---------------------------------------------------------------- the seven second abilities (rank II)

    private static boolean stride(ServerPlayer p, int rank) {
        int t = rank >= 5 ? 300 : 200;
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, t, 1));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, t, 1));
        if (rank >= 5) p.getPersistentData().putLong(STRIDE, p.level().getGameTime() + t);
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.1, p.getZ(), 16, 0.4, 0.05, 0.4, 0.05);
        l.playSound(null, p.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.PLAYERS, 0.8f, 1.3f);
        return true;
    }

    private record Charge(long until, java.util.Set<Integer> hit, Vec3 dir, float dmg) {}
    private static final java.util.Map<java.util.UUID, Charge> CHARGES = new java.util.HashMap<>();

    private static boolean shieldCharge(ServerPlayer p, int rank) {
        Vec3 dir = p.getLookAngle().multiply(1, 0, 1);
        if (dir.lengthSqr() < 1e-3) { bar(p, Component.literal("Face the way you want to charge."), 0xA39C8C); return false; }
        dir = dir.normalize();
        double speed = rank >= 5 ? 2.2 : 1.7;              // about 6 blocks, 8 at rank V
        p.setDeltaMovement(dir.x * speed, 0.15, dir.z * speed);
        p.hurtMarked = true;
        float dmg = 4f + 0.75f * (float) p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        CHARGES.put(p.getUUID(), new Charge(p.level().getGameTime() + 8, new java.util.HashSet<>(), dir, dmg));
        ServerLevel l = p.serverLevel();
        l.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 1.2f, 0.7f);
        l.playSound(null, p.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.4f, 1.6f);
        return true;
    }

    private static void chargeTick(ServerPlayer p) {
        Charge ch = CHARGES.get(p.getUUID());
        if (ch == null) return;
        ServerLevel l = p.serverLevel();
        if (l.getGameTime() > ch.until) { CHARGES.remove(p.getUUID()); return; }
        l.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.2, p.getZ(), 3, 0.3, 0.05, 0.3, 0.01);
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(1.0), e -> e != p && e.isAlive() && !(e instanceof Player))) {
            if (!ch.hit.add(e.getId())) continue;
            e.hurt(p.damageSources().playerAttack(p), ch.dmg);
            e.knockback(1.4, -ch.dir.x, -ch.dir.z);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, 1));
            l.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 12, 0.3, 0.3, 0.3, 0.2);
            l.playSound(null, e.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1f, 0.8f);
        }
    }

    private static boolean volley(ServerPlayer p, int rank) {
        p.getPersistentData().putLong(VOLLEY, p.level().getGameTime() + 1200);    // the next shot within a minute
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_QUICK_CHARGE_3, SoundSource.PLAYERS, 1f, 1.1f);
        bar(p, Component.literal("Volley ready: your next shot fans out"), 0x8FC07A);
        return true;
    }

    /** The shot after Volley: copies of the arrow fanned out to either side. */
    @SubscribeEvent
    public void onArrow(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof net.minecraft.world.entity.projectile.AbstractArrow a)
                || !(a.getOwner() instanceof ServerPlayer p) || a.getTags().contains(VOLLEY_TAG) || e.loadedFromDisk()) return;
        long until = p.getPersistentData().getLong(VOLLEY);
        if (until == 0 || p.level().getGameTime() > until) return;
        p.getPersistentData().remove(VOLLEY);
        int rank = PathRanks.rank(p), each = rank >= 5 ? 3 : 2;
        a.addTag(VOLLEY_TAG);
        if (rank >= 5) a.addTag(VOLLEY_MARK);
        Vec3 v = a.getDeltaMovement();
        double speed = v.length();
        for (int i = -each; i <= each; i++) {
            if (i == 0) continue;
            double ang = Math.toRadians(i * 7.0), cos = Math.cos(ang), sin = Math.sin(ang);
            Vec3 d = new Vec3(v.x * cos - v.z * sin, v.y, v.x * sin + v.z * cos).normalize();
            net.minecraft.world.entity.projectile.Arrow c = new net.minecraft.world.entity.projectile.Arrow(e.getLevel(), p);
            c.setPos(a.getX(), a.getY(), a.getZ());
            c.shoot(d.x, d.y, d.z, (float) speed, 0f);
            c.setBaseDamage(a.getBaseDamage());
            c.setCritArrow(a.isCritArrow());
            c.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.CREATIVE_ONLY;
            c.addTag(VOLLEY_TAG);
            if (rank >= 5) c.addTag(VOLLEY_MARK);
            e.getLevel().addFreshEntity(c);
        }
    }

    private static boolean manaSurge(ServerPlayer p, int rank) {
        if (!net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")) { bar(p, Component.literal("Mana Surge needs Iron's Spells."), 0xA39C8C); return false; }
        IronsMana.surge(p);
        p.getPersistentData().putLong(SURGE, p.level().getGameTime() + 160);
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.ENCHANT, p.getX(), p.getY() + 1, p.getZ(), 60, 0.6, 0.8, 0.6, 0.6);
        l.sendParticles(ParticleTypes.WITCH, p.getX(), p.getY() + 1, p.getZ(), 20, 0.5, 0.6, 0.5, 0.05);
        l.playSound(null, p.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.9f, 1.5f);
        return true;
    }

    /** Kept apart so Iron's classes load only when Iron's is installed. */
    static final class IronsMana {
        static final java.util.UUID POWER = java.util.UUID.fromString("6f1b5a2e-8c3d-4b8e-9a51-5e2d7c4a1b90");
        static void surge(ServerPlayer p) {
            var md = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);
            var max = net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks", "max_mana"));
            float cap = max != null && p.getAttribute(max) != null ? (float) p.getAttributeValue(max) : 100f;
            md.setMana(Math.min(cap, md.getMana() + cap / 2));
            power(p, true);
        }
        static void power(ServerPlayer p, boolean on) {
            var a = net.minecraftforge.registries.ForgeRegistries.ATTRIBUTES.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks", "spell_power"));
            var inst = a == null ? null : p.getAttribute(a);
            if (inst == null) return;
            inst.removeModifier(POWER);
            if (on) inst.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(POWER, "AOF Mana Surge", 0.25,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    private static boolean herdersCall(ServerPlayer p, int rank) {
        ServerLevel l = p.serverLevel();
        double r = rank >= 5 ? 16 : 8;
        int n = 0;
        for (net.minecraft.world.entity.animal.Animal a : l.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, p.getBoundingBox().inflate(r),
                a -> !a.isBaby() && a.canFallInLove() && a.distanceToSqr(p) <= r * r)) {
            a.setInLove(p);
            n++;
        }
        if (n == 0) { bar(p, Component.literal("No animals nearby are ready."), 0xA39C8C); return false; }
        l.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 1f, 1.2f);
        return true;
    }

    private static boolean earthbreaker(ServerPlayer p, int rank) {
        int t = rank >= 5 ? 300 : 200;
        p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, t, rank >= 5 ? 2 : 1));
        p.getPersistentData().putLong(EARTH, p.level().getGameTime() + t);
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 0.6f, 0.7f);
        return true;
    }

    private static final ThreadLocal<Boolean> BREAKING = ThreadLocal.withInitial(() -> false);

    /** Earthbreaker: the blocks around the one you mine, on the face you're looking at. */
    @SubscribeEvent
    public void onEarthbreak(net.minecraftforge.event.level.BlockEvent.BreakEvent e) {
        if (BREAKING.get() || !(e.getPlayer() instanceof ServerPlayer p) || p.isShiftKeyDown()) return;
        if (p.level().getGameTime() > p.getPersistentData().getLong(EARTH)) return;
        var tool = p.getMainHandItem();
        BlockState center = e.getState();
        if (!tool.isCorrectToolForDrops(center) && center.requiresCorrectToolForDrops()) return;
        float hard = center.getDestroySpeed(e.getLevel(), e.getPos());
        float pitch = p.getXRot();
        net.minecraft.core.Direction.Axis axis = Math.abs(pitch) > 50 ? net.minecraft.core.Direction.Axis.Y : p.getDirection().getAxis();
        BREAKING.set(true);
        try {
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                BlockPos q = switch (axis) {
                    case Y -> e.getPos().offset(a, 0, b);
                    case X -> e.getPos().offset(0, a, b);
                    default -> e.getPos().offset(a, b, 0);
                };
                BlockState st = e.getLevel().getBlockState(q);
                float h = st.getDestroySpeed(e.getLevel(), q);
                if (st.isAir() || h < 0 || h > hard + 1.5f || e.getLevel().getBlockEntity(q) != null) continue;
                if (st.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(st)) continue;
                if (tool.isEmpty() && h > 0.5f) continue;
                p.gameMode.destroyBlock(q);
                if (p.getMainHandItem().isEmpty()) return;    // the tool broke
            }
        } finally { BREAKING.set(false); }
    }

    private static boolean shadowstep(ServerPlayer p, int rank) {
        LivingEntity t = looked(p, 12);
        if (t == null) { bar(p, Component.literal("Look at a creature within 12 blocks."), 0xA39C8C); return false; }
        ServerLevel l = p.serverLevel();
        Vec3 back = t.getViewVector(1f).multiply(1, 0, 1);
        if (back.lengthSqr() < 1e-3) back = t.position().subtract(p.position()).multiply(1, 0, 1);
        back = back.normalize().scale(-(t.getBbWidth() / 2 + 1.0));
        Vec3 to = null;
        for (Vec3 off : new Vec3[]{back, new Vec3(-back.z, 0, back.x), new Vec3(back.z, 0, -back.x)}) {
            Vec3 cand = t.position().add(off);
            if (l.noCollision(p, p.getBoundingBox().move(cand.subtract(p.position())))) { to = cand; break; }
        }
        if (to == null) { bar(p, Component.literal("No room behind it."), 0xA39C8C); return false; }
        l.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 0.8, p.getZ(), 20, 0.3, 0.5, 0.3, 0.02);
        Vec3 face = t.position().subtract(to);
        float yaw = (float) (Math.toDegrees(Math.atan2(face.z, face.x)) - 90);
        p.teleportTo(l, to.x, to.y, to.z, yaw, p.getXRot());
        l.sendParticles(ParticleTypes.LARGE_SMOKE, to.x, to.y + 0.8, to.z, 20, 0.3, 0.5, 0.3, 0.02);
        l.playSound(null, p.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.5f);
        if (rank >= 5) hide(p, 40, false);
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
        if (p.getPersistentData().getBoolean(STRIKE)) p.getPersistentData().putLong(STRIKE + "_at", p.level().getGameTime() + 2);
        p.getPersistentData().remove(STRIKE);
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
        if (t.level().isClientSide) return;
        if (e.getSource().getDirectEntity() instanceof ServerPlayer p && p.level().getGameTime() <= p.getPersistentData().getLong(STRIKE + "_at")) {
            p.getPersistentData().remove(STRIKE + "_at");
            e.setAmount(e.getAmount() * 2f);
        }
        if (e.getSource().getDirectEntity() != null && e.getSource().getDirectEntity().getTags().contains(VOLLEY_MARK)
                && e.getSource().getEntity() instanceof ServerPlayer owner) mark(owner, t, PathRanks.rank(owner));
        if (!t.getPersistentData().contains(MARK)) return;
        if (t.level().getGameTime() < t.getPersistentData().getLong(MARK)) {
            float mul = t.getPersistentData().contains(MARK_MUL) ? t.getPersistentData().getFloat(MARK_MUL) : 1.35f;
            e.setAmount(e.getAmount() * mul);
        } else { t.getPersistentData().remove(MARK); t.getPersistentData().remove(MARK_MUL); }
    }

    /** Wayfarer's Stride at rank V: no fall damage while it lasts. */
    @SubscribeEvent
    public void onFall(net.minecraftforge.event.entity.living.LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.level().getGameTime() < p.getPersistentData().getLong(STRIDE)) e.setDamageMultiplier(0);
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
        if (d.contains(SURGE) && p.level().getGameTime() >= d.getLong(SURGE)) {
            d.remove(SURGE);
            if (net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")) IronsMana.power(p, false);
        }
        PlayerClass c = ClassData.get(p);
        if (c == null) return;
        tell(p, d, READY, TOLD, c.ability, c.color);
        if (PathRanks.rank(p) >= 2) tell(p, d, READY2, TOLD2, c.ability2, c.color);
    }

    private static void tell(ServerPlayer p, CompoundTag d, String ready, String told, String name, int color) {
        if (!d.contains(ready) || d.getBoolean(told) || p.level().getGameTime() < d.getLong(ready)) return;
        d.putBoolean(told, true);
        bar(p, Component.literal(name + " is ready"), color);
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.7f, 1.6f);
    }

    /** Shield Charge checks for hits every tick while the dash lasts. */
    @SubscribeEvent
    public void onChargeTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p && !CHARGES.isEmpty()) chargeTick(p);
    }

    /** Ore highlights are temporary: any left in a saved chunk (server stopped mid-glow) are dropped when it loads. */
    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() && e.getEntity().getTags().contains(PROSPECT)) e.setCanceled(true);
    }

    public ClassAbilities() {}
}
