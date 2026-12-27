package com.aof.buddies.rift.client;

import com.aof.buddies.rift.RiftBladeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Starlight around a held Rift Blade: motes drifting off the blade, and a short arc of stars behind each swing. */
public final class RiftBladeFx {
    private static final RandomSource R = RandomSource.create();
    static final Vector3f[] STAR = {new Vector3f(.78f, .45f, 1f), new Vector3f(1f, .6f, .95f), new Vector3f(.55f, .85f, 1f), new Vector3f(1f, .95f, 1f)};
    private RiftBladeFx() {}

    /** Where the blade is, roughly: out in front of the hand that holds it. */
    static Vec3 blade(LivingEntity e, InteractionHand hand, float forward) {
        boolean right = (hand == InteractionHand.MAIN_HAND) == (e.getMainArm() == HumanoidArm.RIGHT);
        float yaw = e.yBodyRot * Mth.DEG_TO_RAD;
        double side = right ? -.38 : .38;
        return e.position().add(Mth.cos(yaw) * side - Mth.sin(yaw) * forward, e.getBbHeight() * .5, Mth.sin(yaw) * side + Mth.cos(yaw) * forward);
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) return;
        for (Player p : mc.level.players()) {
            if (p.distanceToSqr(mc.gameRenderer.getMainCamera().getPosition()) > 24 * 24 || p.isInvisible()) continue;
            for (InteractionHand h : InteractionHand.values()) {
                if (!(p.getItemInHand(h).getItem() instanceof RiftBladeItem)) continue;
                if (p == mc.player && mc.options.getCameraType().isFirstPerson() && R.nextInt(3) != 0) continue;   // fewer in your own face
                if (R.nextInt(4) != 0) continue;
                Vec3 at = blade(p, h, .35f).add((R.nextDouble() - .5) * .3, R.nextDouble() * .5, (R.nextDouble() - .5) * .3);
                if (R.nextInt(6) == 0) mc.level.addParticle(ParticleTypes.END_ROD, at.x, at.y, at.z, 0, .005, 0);
                else mc.level.addParticle(new DustParticleOptions(STAR[R.nextInt(STAR.length)], .45f), at.x, at.y, at.z, 0, .01, 0);
            }
        }
    }

    /** A sweep of stars along the swing's arc, in front of the swinger. */
    public static void swing(LivingEntity e, InteractionHand hand) {
        var l = e.level();
        float yaw = e.getYRot() * Mth.DEG_TO_RAD, pitch = e.getXRot() * Mth.DEG_TO_RAD;
        Vec3 eye = e.getEyePosition();
        for (int i = 0; i < 10; i++) {
            float a = (i / 9f - .5f) * 1.6f;                                     // an arc across the front, right to left
            float y2 = yaw + a;
            double r = 1.3;
            Vec3 at = eye.add(-Mth.sin(y2) * Mth.cos(pitch) * r, -Mth.sin(pitch) * r - .25 + a * .15, Mth.cos(y2) * Mth.cos(pitch) * r);
            l.addParticle(new DustParticleOptions(STAR[R.nextInt(STAR.length)], .6f), at.x, at.y, at.z, 0, 0, 0);
            if (i % 3 == 0) l.addParticle(ParticleTypes.END_ROD, at.x, at.y, at.z, (R.nextDouble() - .5) * .02, .01, (R.nextDouble() - .5) * .02);
        }
    }
}
