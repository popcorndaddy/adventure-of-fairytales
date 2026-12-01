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
import net.minecraft.world.entity.AgeableMob;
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
    static final String READY = "aof_ability_ready", TOLD = "aof_ability_told", MARK = "aof_marked_until", PROSPECT = "aof_prospect";

    public static void use(ServerPlayer p) {
        PlayerClass c = ClassData.get(p);
        if (c == null) { bar(p, Component.literal("Choose your path first."), 0xFF9B8E); return; }
        long now = p.level().getGameTime();
        long ready = p.getPersistentData().getLong(READY);
        if (now < ready) {
            bar(p, Component.literal(c.ability + " is ready in " + ((ready - now + 19) / 20) + "s"), 0xA39C8C);
            return;
        }
        boolean done = switch (c) {
            case HUMAN -> secondWind(p);
            case KNIGHT -> rally(p);
            case RANGER -> huntersMark(p);
            case MAGE -> blink(p);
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

    private static boolean blink(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        BlockHitResult hit = l.clip(new ClipContext(eye, eye.add(look.scale(10)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        double reach = hit.getType() == HitResult.Type.MISS ? 10 : hit.getLocation().distanceTo(eye) - 0.6;
        Vec3 from = p.position();
        // step back from the furthest point until the player fits there
        for (double d = reach; d >= 2; d -= 0.5) {
            Vec3 to = from.add(look.scale(d));
            if (l.noCollision(p, p.getBoundingBox().move(to.subtract(from)))) {
                l.sendParticles(ParticleTypes.REVERSE_PORTAL, from.x, from.y + 1, from.z, 30, 0.3, 0.6, 0.3, 0.05);
                p.teleportTo(to.x, to.y, to.z);
                p.fallDistance = 0;
                l.sendParticles(ParticleTypes.PORTAL, to.x, to.y + 1, to.z, 40, 0.3, 0.6, 0.3, 0.3);
                l.playSound(null, from.x, from.y, from.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.3f);
                l.playSound(null, to.x, to.y, to.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.5f);
                return true;
            }
        }
        bar(p, Component.literal("No room to blink there."), 0xA39C8C);
        return false;
    }

    private static boolean bountifulGrowth(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        int grown = 0;
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-6, -2, -6), c.offset(6, 2, 6))) {
            BlockState s = l.getBlockState(b);
            if (s.getBlock() instanceof CropBlock crop && !crop.isMaxAge(s)) {
                l.setBlock(b, crop.getStateForAge(Math.min(crop.getMaxAge(), crop.getAge(s) + 2)), 2);
                l.sendParticles(ParticleTypes.HAPPY_VILLAGER, b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0);
                grown++;
            }
        }
        for (AgeableMob a : l.getEntitiesOfClass(AgeableMob.class, p.getBoundingBox().inflate(8), AgeableMob::isBaby)) {
            a.setAge(0);
            l.sendParticles(ParticleTypes.HAPPY_VILLAGER, a.getX(), a.getY() + 0.5, a.getZ(), 6, 0.3, 0.3, 0.3, 0);
            grown++;
        }
        if (grown == 0) { bar(p, Component.literal("Nothing nearby is growing."), 0xA39C8C); return false; }
        l.playSound(null, c, SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1f, 0.9f);
        l.playSound(null, c, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 0.8f);
        return true;
    }

    private record Glow(ServerLevel level, Entity entity, long until) {}
    private static final List<Glow> GLOWS = new ArrayList<>();

    private static boolean prospectorsSense(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        long until = l.getGameTime() + 160;
        int found = 0;
        for (BlockPos b : BlockPos.betweenClosed(c.offset(-12, -12, -12), c.offset(12, 12, 12))) {
            if (found >= 60) break;
            BlockState s = l.getBlockState(b);
            if (!s.is(Tags.Blocks.ORES) || b.distSqr(c) > 144) continue;
            Display.BlockDisplay d = EntityType.BLOCK_DISPLAY.create(l);
            if (d == null) break;
            CompoundTag t = new CompoundTag();
            t.put("block_state", NbtUtils.writeBlockState(s));
            d.load(t);
            d.setPos(b.getX(), b.getY(), b.getZ());
            d.setGlowingTag(true);
            d.addTag(PROSPECT);
            l.addFreshEntity(d);
            GLOWS.add(new Glow(l, d, until));
            found++;
        }
        l.playSound(null, c, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1f, 0.7f);
        if (found == 0) bar(p, Component.literal("No ore within 12 blocks."), 0xA39C8C);
        return true;
    }

    private static boolean vanish(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0, false, false, true));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, false, false, true));
        for (Mob m : l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24), m -> m.getTarget() == p)) m.setTarget(null);
        l.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 0.8, p.getZ(), 30, 0.4, 0.6, 0.4, 0.02);
        l.playSound(null, p.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1f, 1f);
        return true;
    }

    // ---------------------------------------------------------------- upkeep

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
            if (!g.entity.isAlive() || g.level.getGameTime() >= g.until) { g.entity.discard(); it.remove(); }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        var d = p.getPersistentData();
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
