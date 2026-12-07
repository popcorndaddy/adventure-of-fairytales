package com.aof.mysticalbees.storm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Small, physical touches for the Stormforged Battleaxe, Spade and Bulwark. Everything here is cosmetic: particles
 * and sounds sent from the server so every nearby player sees them. Kept short-ranged and brief on purpose.
 */
public class StormEffects {

    // ---------------------------------------------------------------- Battleaxe

    /** A heavy blow: a spray of sparks where the blade bites in, blood-red crit flecks, and a dull metal thunk. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onAxeHit(LivingHurtEvent e) {
        if (e.isCanceled() || !(e.getSource().getDirectEntity() instanceof Player p)) return;
        if (!(p.getMainHandItem().getItem() instanceof StormWeapons.Axe)) return;
        if (!(p.level() instanceof ServerLevel level)) return;
        LivingEntity t = e.getEntity();
        Vec3 at = impact(p, t);
        Vec3 dir = at.subtract(p.getEyePosition()).normalize();
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 10, 0.15, 0.2, 0.15, 0.35);
        level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 6, 0.1, 0.1, 0.1, 0.25);
        // a few sparks thrown on through the target, the way the swing travels
        for (int i = 0; i < 4; i++) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 0, dir.x + rnd(level, 0.4), dir.y + 0.2 + rnd(level, 0.3), dir.z + rnd(level, 0.4), 0.45);
        }
        level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.18f, 1.7f + level.random.nextFloat() * 0.2f);
        level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 0.6f, 0.75f);
    }

    // ---------------------------------------------------------------- Sword

    /** A clean cut: a thin line of sparks along the edge where it lands and a bright ring of steel. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onSwordHit(LivingHurtEvent e) {
        if (e.isCanceled() || !(e.getSource().getDirectEntity() instanceof Player p)) return;
        if (!(p.getMainHandItem().getItem() instanceof StormWeapons.Sword)) return;
        if (!(p.level() instanceof ServerLevel level)) return;
        LivingEntity t = e.getEntity();
        Vec3 at = impact(p, t);
        Vec3 look = p.getLookAngle();
        Vec3 side = new Vec3(-look.z, 0, look.x).normalize();
        // a short diagonal cut of sparks across the target, the line the blade drew
        for (int i = -3; i <= 3; i++) {
            Vec3 q = at.add(side.scale(i * 0.09)).add(0, i * 0.07, 0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.01, 0.01, 0.01, 0.02);
        }
        level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 4, 0.1, 0.12, 0.1, 0.2);
        level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5f, 1.8f);
    }

    /** A fully charged swing: an arc of static follows the blade; a falling (critical) strike cracks like a small bolt. */
    @SubscribeEvent
    public void onSwordSwing(net.minecraftforge.event.entity.player.AttackEntityEvent e) {
        Player p = e.getEntity();
        if (!(p.level() instanceof ServerLevel level) || !(p.getMainHandItem().getItem() instanceof StormWeapons.Sword)) return;
        if (p.getAttackStrengthScale(0.5f) < 0.9f) return;
        float yaw = p.getYRot();
        Vec3 c = p.position().add(0, p.getBbHeight() * 0.62, 0);
        for (int i = 0; i <= 10; i++) {
            double a = Math.toRadians(yaw - 60 + i * 12);
            Vec3 q = c.add(-Math.sin(a) * 1.6, (i - 5) * -0.04, Math.cos(a) * 1.6);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, 0.02, 0.02, 0.02, 0.01);
        }
        boolean crit = p.fallDistance > 0 && !p.onGround() && !p.onClimbable() && !p.isInWater() && !p.isPassenger();
        if (crit && e.getTarget() instanceof LivingEntity t) {
            Vec3 m = t.position().add(0, t.getBbHeight() * 0.6, 0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.x, m.y, m.z, 18, 0.2, 0.35, 0.2, 0.45);
            level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.35f, 1.6f);
        }
    }

    // ---------------------------------------------------------------- Battleaxe on wood, Spade on earth

    @SubscribeEvent
    public void onBreak(BlockEvent.BreakEvent e) {
        Player p = e.getPlayer();
        if (p == null || !(e.getLevel() instanceof ServerLevel level)) return;
        BlockState st = e.getState();
        BlockPos pos = e.getPos();
        Vec3 c = Vec3.atCenterOf(pos);
        var held = p.getMainHandItem().getItem();
        if (held instanceof StormWeapons.Axe && st.is(BlockTags.LOGS)) {
            // wood chips fly off toward you, with a crackle of static where the edge bit
            Vec3 back = p.getEyePosition().subtract(c).normalize();
            for (int i = 0; i < 14; i++) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x + back.x * 0.5, c.y + rnd(level, 0.4), c.z + back.z * 0.5,
                        0, back.x + rnd(level, 0.5), 0.35 + level.random.nextDouble() * 0.4, back.z + rnd(level, 0.5), 0.35);
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x + back.x * 0.5, c.y, c.z + back.z * 0.5, 4, 0.15, 0.2, 0.15, 0.2);
            level.playSound(null, pos, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.9f, 0.7f);
        } else if (held instanceof StormWeapons.Shovel && (st.is(BlockTags.MINEABLE_WITH_SHOVEL))) {
            // a clod of earth thrown up and out, and a faint discharge into the ground
            Vec3 back = p.getEyePosition().subtract(c).multiply(1, 0, 1).normalize();
            for (int i = 0; i < 12; i++) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x, c.y + 0.4, c.z,
                        0, back.x * 0.4 + rnd(level, 0.35), 0.5 + level.random.nextDouble() * 0.35, back.z * 0.4 + rnd(level, 0.35), 0.4);
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y - 0.3, c.z, 3, 0.3, 0.05, 0.3, 0.05);
        }
    }

    // ---------------------------------------------------------------- Bulwark

    /** Anything stopped by the Bulwark: sparks burst off the face where it struck, and the steel rings. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onBlock(ShieldBlockEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof Player p) || !(p.level() instanceof ServerLevel level)) return;
        if (!(p.getUseItem().getItem() instanceof StormWeapons.Shield)) return;
        Vec3 face = shieldFace(p, p.getUsedItemHand());
        Vec3 from = e.getDamageSource().getSourcePosition();
        Vec3 out = (from != null ? from.subtract(face) : p.getLookAngle()).normalize();
        for (int i = 0; i < 12; i++) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, face.x, face.y, face.z, 0,
                    out.x + rnd(level, 0.7), out.y + 0.25 + rnd(level, 0.5), out.z + rnd(level, 0.7), 0.5);
        }
        level.sendParticles(ParticleTypes.CRIT, face.x, face.y, face.z, 5, 0.15, 0.15, 0.15, 0.2);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.15f, 1.9f);
    }

    /** While the Bulwark is raised: now and then a faint spark crawls over its rim. Called from the item's tick. */
    public static void raised(ServerLevel level, Player p) {
        if (level.getGameTime() % 7 != 0 || level.random.nextFloat() > 0.6f) return;
        Vec3 f = shieldFace(p, p.getUsedItemHand());
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, f.x, f.y, f.z, 1, 0.25, 0.35, 0.25, 0.02);
    }

    // ---------------------------------------------------------------- helpers

    /** Roughly where a shield held in that hand sits: in front of the body, at chest height, toward that side. */
    static Vec3 shieldFace(Player p, InteractionHand hand) {
        boolean right = (hand == InteractionHand.MAIN_HAND) == (p.getMainArm() == HumanoidArm.RIGHT);
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        Vec3 side = new Vec3(-look.z, 0, look.x).scale(right ? 0.3 : -0.3);
        return p.position().add(0, p.getBbHeight() * 0.62, 0).add(look.scale(0.65)).add(side);
    }

    /** Where the blade meets the target: the point on its box nearest the swing, at chest height. */
    static Vec3 impact(Player p, LivingEntity t) {
        Vec3 eye = p.getEyePosition();
        Vec3 mid = t.position().add(0, t.getBbHeight() * 0.6, 0);
        Vec3 d = mid.subtract(eye);
        double r = Math.min(t.getBbWidth() * 0.5, d.length() * 0.5);
        return mid.subtract(d.normalize().scale(r));
    }

    static double rnd(ServerLevel l, double s) { return (l.random.nextDouble() - 0.5) * 2 * s; }
}
