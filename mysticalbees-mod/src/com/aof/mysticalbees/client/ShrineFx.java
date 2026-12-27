package com.aof.mysticalbees.client;

import com.aof.mysticalbees.shrine.ShrineCoreBlockEntity;
import com.aof.mysticalbees.shrine.ShrineRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * The five rituals' particles, beat by beat (docs/superpowers/specs/2026-12-27-mystical-bees-shrine-design.md and the beat
 * sheet in docs/superpowers/specs/2026-12-27-mystical-bees-ritual-beats.md). Each runs on the shared frame in ShrineRules:
 * anticipation (0 to 20), build-up (20 to 60), the ingredients stream in (60 to 75), the peak (75 to 80) and the settle
 * (80 to 100). Amounts follow eased curves, never a constant rate. The crystals' lift, the beams, the circle and the
 * drifting ingredients are drawn by ShrineRenderers.
 */
public final class ShrineFx {
    private ShrineFx() {}

    public static void tick(ShrineCoreBlockEntity be) {
        Level level = be.getLevel();
        if (level == null) return;
        ShrineGhost.seen(be);
        if (be.ritual().isEmpty() || be.started() < 0) return;
        int t = (int) (level.getGameTime() - be.started());
        if (t < 0 || t > ShrineRules.LENGTH) return;
        Ctx c = new Ctx(level, be.getBlockPos(), t);
        switch (be.ritual()) {
            case "thunder" -> thunder(c);
            case "ember" -> ember(c);
            case "frost" -> frost(c);
            case "grove" -> grove(c);
            case "wraith" -> wraith(c);
            default -> { }
        }
    }

    /** Where things are, from the core's lower block: the jar, the floor, each crystal (lifted as drawn). */
    record Ctx(Level level, BlockPos core, int t) {
        RandomSource rnd() { return level.random; }
        Vec3 jar() { return Vec3.atLowerCornerOf(core).add(0.5, 1.35, 0.5); }
        double floor() { return core.getY() + 0.05; }
        Vec3 crystal(int i) {
            int[] k = ShrineRules.CORNERS[i];
            return Vec3.atLowerCornerOf(core).add(k[0] + 0.5, 3.55 + ShrineRules.crystalLift(t), k[1] + 0.5);
        }
        Vec3 pillarFoot(int i) {
            int[] k = ShrineRules.CORNERS[i];
            return new Vec3(core.getX() + k[0] + 0.5, floor(), core.getZ() + k[1] + 0.5);
        }
        double e(double a, double b) { return ShrineRules.ease(t, a, b); }
        void add(ParticleOptions p, Vec3 at, double vx, double vy, double vz) { level.addParticle(p, at.x, at.y, at.z, vx, vy, vz); }
        /** A count that follows a curve: {@code n} is fractional, the remainder rolled, so 0.3 means about 1 in 3 ticks. */
        int count(double n) { int whole = (int) n; return whole + (rnd().nextDouble() < n - whole ? 1 : 0); }
        Vec3 jitter(Vec3 v, double r) { return v.add((rnd().nextDouble() - .5) * r, (rnd().nextDouble() - .5) * r, (rnd().nextDouble() - .5) * r); }
    }

    /** Points along each crystal's path to the jar, thicker as the build-up grows (every ritual's beams have particles too). */
    private static void alongBeams(Ctx c, ParticleOptions p, double n) {
        for (int i = 0; i < 4; i++)
            for (int k = c.count(n); k > 0; k--) {
                double f = c.rnd().nextDouble();
                Vec3 at = c.crystal(i).lerp(c.jar(), f);
                c.add(p, c.jitter(at, 0.15), 0, 0, 0);
            }
    }

    // ---------------------------------------------------------------- Thunder: a little storm gathers, sparks arc, a bolt
    private static void thunder(Ctx c) {
        int t = c.t();
        Vec3 cloud = Vec3.atLowerCornerOf(c.core()).add(0.5, 4.2, 0.5);
        if (t < 20) for (int i = 0; i < 4; i++)                                   // small clouds puff from the aercloud tops
            if (c.count(0.25 + 0.35 * c.e(0, 20)) > 0) c.add(ParticleTypes.CLOUD, c.jitter(c.crystal(i).add(0, -0.9, 0), 0.5), 0, 0.02, 0);
        if (t >= 14 && t < 82) {                                                  // the storm cloud gathers over the core
            double size = 1.6 - 0.7 * c.e(20, 60), dense = 1.5 + 4 * c.e(14, 60) - 5 * c.e(78, 82);
            for (int k = c.count(dense); k > 0; k--) {
                double a = c.rnd().nextDouble() * Math.PI * 2, r = size * Math.sqrt(c.rnd().nextDouble());
                c.add(t % 3 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.CLOUD,
                        cloud.add(Math.cos(a) * r, (c.rnd().nextDouble() - .5) * 0.4, Math.sin(a) * r), 0, 0, 0);
            }
        }
        if (t >= 20 && t < 76) {                                                  // sparks arc from each pillar to the cloud, faster
            double rate = 0.15 + 0.85 * c.e(20, 70);
            for (int i = 0; i < 4; i++) if (c.rnd().nextDouble() < rate) {
                Vec3 from = c.crystal(i);
                for (int s = 0; s < 6; s++) {
                    double f = s / 5.0;
                    Vec3 at = from.lerp(cloud, f).add(0, Math.sin(Math.PI * f) * 0.6, 0);
                    c.add(ParticleTypes.ELECTRIC_SPARK, c.jitter(at, 0.25), 0, 0, 0);
                }
            }
        }
        if (t >= 60 && t < 76) alongBeams(c, ParticleTypes.ELECTRIC_SPARK, 0.8);
        if (t == ShrineRules.CHANGE_AT) {                                         // the flash at the cage
            c.add(ParticleTypes.FLASH, c.jar(), 0, 0, 0);
            for (int k = 0; k < 40; k++) c.add(ParticleTypes.ELECTRIC_SPARK, c.jar(), (c.rnd().nextDouble() - .5) * 0.9, c.rnd().nextDouble() * 0.5, (c.rnd().nextDouble() - .5) * 0.9);
        }
        if (t > 80) for (int k = c.count(1.2 * (1 - c.e(80, 100))); k > 0; k--)   // sparks scatter and the cloud thins away
            c.add(ParticleTypes.CLOUD, c.jitter(cloud, 1.6), 0, 0.03, 0);
    }

    // ---------------------------------------------------------------- Ember: embers spiral into a ring, a column of flame
    private static void ember(Ctx c) {
        int t = c.t();
        Vec3 core = Vec3.atLowerCornerOf(c.core()).add(0.5, 0, 0.5);
        if (t < 20) for (int i = 0; i < 4; i++)
            if (c.count(0.2 + 0.4 * c.e(0, 20)) > 0) c.add(ParticleTypes.SMALL_FLAME, c.jitter(c.crystal(i), 0.3), 0, 0.01, 0);
        if (t >= 20 && t < 76) {                                                  // embers lift and spiral inward and up into a ring
            double turn = t * 0.12 + 0.35 * t * c.e(20, 76), radius = 4.2 - 3.0 * c.e(20, 72), up = 1.2 + 1.4 * c.e(20, 60);
            int n = c.count(6 + 8 * c.e(20, 70));
            for (int k = 0; k < n; k++) {
                double a = turn + k * (Math.PI * 2 / Math.max(1, n)) + c.rnd().nextDouble() * 0.3;
                c.add(k % 3 == 0 ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME,
                        core.add(Math.cos(a) * radius, up + (c.rnd().nextDouble() - .5) * 0.3, Math.sin(a) * radius), 0, 0.005, 0);
            }
            if (c.count(0.3 * c.e(30, 70)) > 0) c.add(ParticleTypes.SMOKE, c.jitter(c.jar().add(0, 0.6, 0), 0.6), 0, 0.03, 0);   // heat over the core
        }
        if (t >= 60 && t < 76) alongBeams(c, ParticleTypes.FLAME, 0.6);
        if (t >= ShrineRules.CHANGE_AT && t < 84) {                               // a column of flame rises from the jar
            for (int k = 0; k < 14; k++) c.add(ParticleTypes.FLAME, c.jitter(c.jar(), 0.4), 0, 0.25 + c.rnd().nextDouble() * 0.25, 0);
            if (t == ShrineRules.CHANGE_AT) for (int k = 0; k < 6; k++) c.add(ParticleTypes.LAVA, c.jar(), 0, 0, 0);
        }
        if (t > 84) for (int k = c.count(2 * (1 - c.e(84, 100))); k > 0; k--) {   // embers drift down and cool into smoke
            Vec3 at = c.jitter(core.add(0, 3.0, 0), 3.0);
            c.add(c.rnd().nextBoolean() ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE, at, 0, -0.03, 0);
        }
    }

    // ---------------------------------------------------------------- Frost: frost creeps in, a snow vortex, a burst
    private static void frost(Ctx c) {
        int t = c.t();
        Vec3 core = Vec3.atLowerCornerOf(c.core()).add(0.5, 0, 0.5);
        if (t < 60) for (int i = 0; i < 4; i++) {                                 // frost creeps across the ground from each pillar
            double reach = c.e(4, 56);
            Vec3 foot = c.pillarFoot(i), to = new Vec3(core.x, c.floor(), core.z);
            for (int k = c.count(1.5 + 1.5 * c.e(4, 40)); k > 0; k--) {
                Vec3 at = foot.lerp(to, reach * c.rnd().nextDouble());
                c.add(ParticleTypes.SNOWFLAKE, c.jitter(at, 0.35).add(0, 0.05, 0), 0, 0.002, 0);
            }
            if (c.count(0.25 * c.e(10, 50)) > 0)                                  // ice forming on the pillars
                c.add(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), c.jitter(c.crystal(i).add(0, -1.6, 0), 0.6), 0, 0, 0);
        }
        if (t >= 24 && t < 76) {                                                  // a snow vortex spins up around the core
            double radius = 1.9 - 0.9 * c.e(40, 74), spin = t * (0.2 + 0.5 * c.e(24, 70)), height = 0.4 + 2.2 * c.e(24, 60);
            int n = c.count(3 + 6 * c.e(24, 70));
            for (int k = 0; k < n; k++) {
                double a = spin + k * 2.4, y = c.rnd().nextDouble() * height;
                c.add(ParticleTypes.SNOWFLAKE, core.add(Math.cos(a) * radius, y + 0.2, Math.sin(a) * radius),
                        -Math.sin(a) * 0.08, 0.01, Math.cos(a) * 0.08);
            }
        }
        if (t >= 60 && t < 76) alongBeams(c, ParticleTypes.SNOWFLAKE, 0.6);
        if (t == ShrineRules.CHANGE_AT) for (int k = 0; k < 70; k++) {             // it bursts outward in snowflakes
            double a = c.rnd().nextDouble() * Math.PI * 2, s = 0.25 + c.rnd().nextDouble() * 0.35;
            c.add(ParticleTypes.SNOWFLAKE, c.jar(), Math.cos(a) * s, (c.rnd().nextDouble() - 0.3) * 0.2, Math.sin(a) * s);
        }
        if (t > 80) for (int k = c.count(3 * (1 - c.e(80, 100))); k > 0; k--)     // and settles into falling snow
            c.add(ParticleTypes.SNOWFLAKE, c.jitter(core.add(0, 4.5, 0), 6.0), 0, -0.04, 0);
    }

    // ---------------------------------------------------------------- Grove (earthy, not flowery): rumble, roots, a thump
    private static final DustParticleOptions EARTH_MOTE = new DustParticleOptions(new Vector3f(0.52f, 0.62f, 0.27f), 1.0f);

    private static void grove(Ctx c) {
        int t = c.t();
        Vec3 core = Vec3.atLowerCornerOf(c.core()).add(0.5, 0, 0.5);
        var dirt = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState());
        var moss = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState());
        var soil = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState());
        if (t < 30) for (int i = 0; i < 4; i++)                                   // the ground rumbles at each pillar: dirt and root dust
            for (int k = c.count(1.0 + 2.0 * c.e(0, 20) - 1.5 * c.e(20, 30)); k > 0; k--)
                c.add(dirt, c.jitter(c.pillarFoot(i), 1.0).add(0, 0.1, 0), 0, 0.06, 0);
        if (t >= 16 && t < 64) for (int i = 0; i < 4; i++) {                      // roots creep along the ground to the core
            double reach = c.e(16, 60);
            Vec3 foot = c.pillarFoot(i), tip = foot.lerp(new Vec3(core.x, c.floor(), core.z), reach);
            for (int k = c.count(2.5); k > 0; k--) c.add(dirt, c.jitter(tip, 0.3).add(0, 0.05, 0), 0, 0.04, 0);   // the root's tip pushing up soil
            for (int k = c.count(1.5); k > 0; k--) c.add(moss, c.jitter(foot.lerp(tip, c.rnd().nextDouble()), 0.15).add(0, 0.05, 0), 0, 0, 0);   // its track
        }
        if (t >= 40 && t < 76) for (int k = c.count(1 + 2 * c.e(40, 70)); k > 0; k--) {   // moss and soil spread over the plinth
            double a = c.rnd().nextDouble() * Math.PI * 2, r = 0.5 + 0.5 * c.rnd().nextDouble();
            c.add(c.rnd().nextBoolean() ? moss : soil, core.add(Math.cos(a) * r, 0.3, Math.sin(a) * r), 0, 0.01, 0);
        }
        if (t >= 60 && t < 76) alongBeams(c, EARTH_MOTE, 0.6);                    // motes of earth, not petals
        if (t == ShrineRules.CHANGE_AT) for (int k = 0; k < 60; k++) {             // a deep thump heaves soil and leaves up from the core
            double a = c.rnd().nextDouble() * Math.PI * 2, s = 0.1 + c.rnd().nextDouble() * 0.25;
            ParticleOptions p = k % 4 == 0 ? new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()) : k % 2 == 0 ? soil : dirt;
            c.add(p, core.add(0, 0.6, 0), Math.cos(a) * s, 0.35 + c.rnd().nextDouble() * 0.3, Math.sin(a) * s);
        }
        if (t == ShrineRules.CHANGE_AT) {                                         // and the ground heaves: a ring of soil runs outward
            c.add(ParticleTypes.EXPLOSION, core.add(0, 0.3, 0), 0, 0, 0);
            for (int k = 0; k < 48; k++) {
                double a = k * Math.PI * 2 / 48;
                c.add(k % 3 == 0 ? moss : dirt, core.add(Math.cos(a) * 0.8, 0.1, Math.sin(a) * 0.8), Math.cos(a) * 0.32, 0.12, Math.sin(a) * 0.32);
            }
        }
    }

    // ---------------------------------------------------------------- Wraith (haunted): lights gutter, souls circle, a shriek
    private static final DustParticleOptions SOUL_MIST = new DustParticleOptions(new Vector3f(0.65f, 0.48f, 1.0f), 1.2f);

    private static void wraith(Ctx c) {
        int t = c.t();
        Vec3 core = Vec3.atLowerCornerOf(c.core()).add(0.5, 0, 0.5);
        if (t < 70) for (int i = 0; i < 4; i++)                                  // the pillars' own lanterns gutter first,
            if (c.rnd().nextDouble() < 0.15 + 0.35 * c.e(0, 30)) {                // then every torch and lantern near the shrine
                int[] k = ShrineRules.CORNERS[i];
                Vec3 lamp = Vec3.atLowerCornerOf(c.core()).add(k[0] + 0.5, 1.45, k[1] + 0.5);
                c.add(ParticleTypes.SOUL_FIRE_FLAME, c.jitter(lamp, 0.35), 0, 0.01, 0);
                c.add(ParticleTypes.SMOKE, c.jitter(lamp, 0.3), 0, 0.02, 0);
            }
        if (t < 70 && t % 5 == 0)
            for (BlockPos q : BlockPos.betweenClosed(c.core().offset(-8, -2, -8), c.core().offset(8, 4, 8))) {
                var s = c.level().getBlockState(q);
                if (!(s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN) || s.is(Blocks.SOUL_LANTERN)
                        || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH) || s.is(Blocks.CAMPFIRE) || s.is(Blocks.SOUL_CAMPFIRE))) continue;
                if (c.rnd().nextDouble() > 0.35 + 0.4 * c.e(0, 40)) continue;
                Vec3 at = Vec3.atCenterOf(q).add(0, 0.25, 0);
                c.add(ParticleTypes.SOUL_FIRE_FLAME, at, 0, 0.01, 0);
                c.add(ParticleTypes.SMOKE, at, 0, 0.03, 0);
            }
        if (t >= 10 && t < 76) for (int i = 0; i < 4; i++) {                      // pale souls rise from each pillar and circle the core,
            double spin = t * (0.05 + 0.18 * c.e(20, 72)) + i * Math.PI / 2;      // lower and faster as it builds
            double r = 4.2 - 2.8 * c.e(20, 72), y = 3.4 - 1.8 * c.e(30, 72);
            Vec3 at = core.add(Math.cos(spin) * r, y, Math.sin(spin) * r);
            if (t < 24) at = c.crystal(i).lerp(at, c.e(10, 24));
            c.add(ParticleTypes.SOUL, at, 0, 0.005, 0);
            if (c.count(0.5) > 0) c.add(SOUL_MIST, c.jitter(at, 0.3), 0, 0, 0);
        }
        if (t >= 60 && t < 76) alongBeams(c, SOUL_MIST, 0.6);
        if (t == ShrineRules.CHANGE_AT) {                                         // a sculk shriek, and the souls dive into the cage
            c.add(new ShriekParticleOption(0), c.jar().add(0, 0.3, 0), 0, 0, 0);
            c.add(new ShriekParticleOption(5), c.jar().add(0, 0.3, 0), 0, 0, 0);
            for (int k = 0; k < 24; k++) {
                double a = c.rnd().nextDouble() * Math.PI * 2;
                Vec3 from = core.add(Math.cos(a) * 1.6, 1.8, Math.sin(a) * 1.6);
                Vec3 v = c.jar().subtract(from).scale(0.25);
                c.add(ParticleTypes.SOUL, from, v.x, v.y, v.z);
            }
        }
        if (t > 82) for (int k = c.count(0.5 * (1 - c.e(82, 100))); k > 0; k--)   // a few drift up and fade
            c.add(ParticleTypes.SOUL, c.jitter(c.jar(), 0.8), 0, 0.04, 0);
    }
}
