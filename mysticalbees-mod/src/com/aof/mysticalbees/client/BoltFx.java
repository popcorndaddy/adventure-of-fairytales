package com.aof.mysticalbees.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Client-side chain lightning: jagged forked bolts drawn from sparks, re-struck a few times so they crackle. */
public final class BoltFx {
    private static final DustParticleOptions CORE = new DustParticleOptions(new Vector3f(0.86f, 0.88f, 1.0f), 0.42f);
    private static final DustParticleOptions GLOW = new DustParticleOptions(new Vector3f(0.55f, 0.48f, 1.0f), 0.55f);
    private static final DustParticleOptions FORK = new DustParticleOptions(new Vector3f(0.42f, 0.55f, 1.0f), 0.32f);

    private record Strike(Vec3 a, Vec3 b, long seed, int[] left) {}
    private static final List<Strike> PENDING = new ArrayList<>();

    /** Called for each segment the server sends. Draws now, then re-strikes twice with new shapes. */
    public static void receive(List<Vec3[]> segments, long seed) {
        int i = 0;
        ClientLevel lvl = Minecraft.getInstance().level;
        if (lvl != null && !segments.isEmpty()) Fx.ring(lvl, segments.get(0)[0], 0.9f);
        for (Vec3[] s : segments) {
            long sd = seed + 7919L * i++;
            draw(s[0], s[1], sd);
            PENDING.add(new Strike(s[0], s[1], sd, new int[]{1}));
        }
    }

    /** Client tick: flicker the pending strikes. */
    public static void tick() {
        Iterator<Strike> it = PENDING.iterator();
        while (it.hasNext()) {
            Strike s = it.next();
            draw(s.a, s.b, s.seed + s.left[0] * 104729L);
            if (--s.left[0] <= 0) it.remove();
        }
    }

    private static void draw(Vec3 a, Vec3 b, long seed) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        RandomSource r = RandomSource.create(seed);
        List<Vec3> path = new ArrayList<>();
        path.add(a);
        subdivide(path, a, b, a.distanceTo(b) * 0.22, 4, r);
        path.add(b);
        // main bolt: a zap along each leg of the jagged path, doubled on the first strike for a thicker core
        for (int k = 0; k < path.size() - 1; k += 4) {
            Vec3 p = path.get(k), q = path.get(Math.min(path.size() - 1, k + 4));
            Fx.arc(level, p, q, r);
        }
        // forks: short jagged branches peeling off the main bolt
        for (int k = 2; k < path.size() - 2; k++) {
            if (r.nextFloat() < 0.12f) {
                Vec3 from = path.get(k);
                Vec3 dir = path.get(k + 1).subtract(path.get(k - 1)).normalize();
                Vec3 rnd = new Vec3(r.nextGaussian(), r.nextGaussian() * 0.6, r.nextGaussian()).normalize();
                Vec3 to = from.add(dir.scale(0.35).add(rnd.scale(0.55 + r.nextFloat() * 0.7)));
                List<Vec3> fork = new ArrayList<>();
                fork.add(from);
                subdivide(fork, from, to, from.distanceTo(to) * 0.3, 2, r);
                fork.add(to);
                Fx.arc(level, from, to, r);
            }
        }
        Fx.spark(level, b, r, 0.04);
    }

    private static void subdivide(List<Vec3> out, Vec3 a, Vec3 b, double jitter, int depth, RandomSource r) {
        if (depth == 0) return;
        Vec3 mid = a.add(b).scale(0.5).add((r.nextFloat() - 0.5) * 2 * jitter, (r.nextFloat() - 0.5) * 2 * jitter, (r.nextFloat() - 0.5) * 2 * jitter);
        subdivide(out, a, mid, jitter * 0.55, depth - 1, r);
        out.add(mid);
        subdivide(out, mid, b, jitter * 0.55, depth - 1, r);
    }

    private static void trace(ClientLevel level, List<Vec3> path, DustParticleOptions dust, double step, RandomSource r, boolean main) {
        for (int k = 0; k < path.size() - 1; k++) {
            Vec3 p = path.get(k), q = path.get(k + 1);
            double len = p.distanceTo(q);
            int n = Math.max(1, (int) (len / step));
            for (int j = 0; j < n; j++) {
                Vec3 v = p.add(q.subtract(p).scale(j / (double) n));
                level.addParticle(dust, v.x, v.y, v.z, 0, 0, 0);
                if (main && j % 3 == 0) level.addParticle(GLOW, v.x, v.y, v.z, 0, 0, 0);
                if (main && r.nextFloat() < 0.05f) level.addParticle(ParticleTypes.ELECTRIC_SPARK, v.x, v.y, v.z, 0, 0, 0);
            }
        }
    }

    private BoltFx() {}
}
