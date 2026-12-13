package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Gives a mob a mind. The mind lives beside the entity (no entity class has to change to get one) and is saved in
 * the entity's persistent data under "aof_mind", so it survives chunk unloads and restarts.
 */
public final class MindHost {
    private MindHost() {}

    public static final String KEY = "aof_mind";
    /** Every creature's mind on or off at once (/creature mind on|off); off = each creature's old fixed rules. */
    public static volatile boolean ENABLED = true;

    // ---- profiling: time spent thinking (perception, appraisal, decisions), for /creature perf
    private static long perfNanos, perfRuns, perfSince = System.nanoTime(), perfMax;
    private static long surveyNanos, surveyRuns;
    /** Leafy's chest survey (OrganizeChestsGoal), timed separately so the two costs can be compared. */
    public static void timedSurvey(long nanos) { surveyNanos += nanos; surveyRuns++; }
    public static void timed(long nanos) { perfNanos += nanos; perfRuns++; if (nanos > perfMax) perfMax = nanos; }
    /** "N mind updates, X us average, Y us worst, Z ms per second of server time", then resets the counters. */
    public static String perfReport() {
        double secs = Math.max(1e-9, (System.nanoTime() - perfSince) / 1e9);
        String r = String.format(java.util.Locale.ROOT, "%d mind updates in %.1f s: %.1f us average, %.1f us worst, %.3f ms of thinking per server tick",
                perfRuns, secs, perfRuns == 0 ? 0 : perfNanos / 1000.0 / perfRuns, perfMax / 1000.0, perfNanos / 1e6 / (secs * 20));
        r += String.format(java.util.Locale.ROOT, "; Leafy chest surveys: %d, %.1f us average, %.3f ms per server tick",
                surveyRuns, surveyRuns == 0 ? 0 : surveyNanos / 1000.0 / surveyRuns, surveyNanos / 1e6 / (secs * 20));
        r += String.format(java.util.Locale.ROOT, "; storage index: %d discovery scans (%d skipped), %d chest reads (%d reused)",
                com.aof.buddies.mind.storage.mc.StorageIndexData.discoveryScans, com.aof.buddies.mind.storage.mc.StorageIndexData.discoverySkipped,
                com.aof.buddies.mind.storage.mc.StorageIndexData.reads, com.aof.buddies.mind.storage.mc.StorageIndexData.readsSkipped);
        com.aof.buddies.mind.storage.mc.StorageIndexData.discoveryScans = com.aof.buddies.mind.storage.mc.StorageIndexData.discoverySkipped = 0;
        com.aof.buddies.mind.storage.mc.StorageIndexData.reads = com.aof.buddies.mind.storage.mc.StorageIndexData.readsSkipped = 0;
        perfNanos = 0; perfRuns = 0; perfMax = 0; perfSince = System.nanoTime(); surveyNanos = 0; surveyRuns = 0;
        return r;
    }
    private static final Map<Mob, Mind> MINDS = new WeakHashMap<>();

    /** The mob's mind, created on first use if its type has a species. Null for mobs without one. */
    public static Mind of(Mob mob) {
        if (mob.level().isClientSide) return null;
        Mind m = MINDS.get(mob);
        if (m != null) return m;
        String type = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()));
        var sp = MindSpecies.REGISTRY.forEntity(type).orElse(null);
        if (sp == null) return null;
        var data = mob.getPersistentData();
        m = data.contains(KEY) ? Mind.load(sp, mob.getUUID(), MindNbt.read(data.getCompound(KEY))) : Mind.create(sp, mob.getUUID());
        if (mob instanceof TamableAnimal t && t.getOwnerUUID() != null && m.owner() == null) m.setOwner(t.getOwnerUUID());
        MINDS.put(mob, m);
        return m;
    }

    /** Of a few spots it could walk to, the one whose light is closest to what its species likes. */
    public static Vec3 comfortSpot(PathfinderMob mob, Mind m) {
        Vec3 best = null; double bestOff = Double.MAX_VALUE;
        var h = m.species.habitat;
        for (int t = 0; t < 8; t++) {
            Vec3 c = LandRandomPos.getPos(mob, 12, 5);
            if (c == null) continue;
            int light = mob.level().getMaxLocalRawBrightness(net.minecraft.core.BlockPos.containing(c));
            double off = light < h.lightMin() ? h.lightMin() - light : light > h.lightMax() ? light - h.lightMax() : 0;
            if (off < bestOff) { bestOff = off; best = c; }
        }
        return best;
    }

    public static void save(Mob mob) {
        Mind m = MINDS.get(mob);
        if (m != null) mob.getPersistentData().put(KEY, MindNbt.write(m.save()));
    }

    /** Runs the mind and carries out what it wants. Add with the priority the entity's other goals need. */
    public static final class MindGoal extends Goal {
        private final PathfinderMob mob;
        private Intent doing = Intent.IDLE;
        private int repath;

        public MindGoal(PathfinderMob mob) { this.mob = mob; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }

        @Override public boolean canUse() { return ENABLED && of(mob) != null; }
        @Override public boolean canContinueToUse() { return ENABLED; }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            Mind m = of(mob);
            if (m == null) return;
            long now = mob.level().getGameTime(), t0 = System.nanoTime();
            if (m.wantsPerception(now)) m.perceive(Perceiver.look(mob, m), now);
            Intent i = m.tick(now);
            timed(System.nanoTime() - t0);
            if (!i.equals(doing)) { doing = i; repath = 0; }
            if (mob instanceof MindBody body && body.perform(i)) return;
            run(m, i);
            if (mob.tickCount % 200 == 0) save(mob);
        }

        private void run(Mind m, Intent i) {
            var nav = mob.getNavigation();
            Entity target = i.target() == null ? null : ((ServerLevel) mob.level()).getEntity(i.target());
            switch (i.action()) {
                case "follow", "approach", "greet", "shelter_with", "attack", "stalk", "prowl", "investigate", "eat", "play" -> {
                    if (target == null) { nav.stop(); return; }
                    mob.getLookControl().setLookAt(target, 30, 30);
                    double close = switch (i.action()) { case "attack" -> 1.5; case "greet", "shelter_with", "play" -> 2; case "stalk" -> 6; default -> 2.5; };
                    if (mob.distanceTo(target) > close && --repath <= 0) { nav.moveTo(target, Math.max(0.3, i.speed())); repath = 10; }
                    else if (mob.distanceTo(target) <= close) nav.stop();
                    if (i.is("attack") && mob.distanceTo(target) <= 2.2 && target instanceof net.minecraft.world.entity.LivingEntity le
                            && mob.getTarget() != le) mob.setTarget(le);     // the entity's own attack goal lands the hit
                }
                case "flee", "retreat" -> {
                    if (repath-- > 0 && !nav.isDone()) return;
                    Vec3 from = target != null ? target.position() : mob.position();
                    Vec3 away = DefaultRandomPos.getPosAway(mob, 16, 7, from);
                    if (away != null) nav.moveTo(away.x, away.y, away.z, Math.max(1.0, i.speed()));
                    repath = 20;
                }
                case "wander", "patrol", "patrol_home" -> {
                    if (!nav.isDone()) return;
                    Vec3 p = LandRandomPos.getPos(mob, 10, 7);
                    if (p != null) nav.moveTo(p.x, p.y, p.z, Math.max(0.5, i.speed()));
                }
                case "seek_comfort" -> {                       // off to where the light suits it
                    if (!nav.isDone()) return;
                    Vec3 c = comfortSpot(mob, m);
                    if (c != null) nav.moveTo(c.x, c.y, c.z, Math.max(0.6, i.speed()));
                }
                case "stay", "rest", "watch", "peek", "look_around", "idle" -> {
                    if (!i.is("look_around")) nav.stop();
                    if (target != null) mob.getLookControl().setLookAt(target, 20, 20);
                }
                default -> {
                    if (i.action().startsWith("rest")) {      // rest, at its remembered spot if it has one
                        if (i.hasPlace()) {
                            Vec3 c = Vec3.atBottomCenterOf(net.minecraft.core.BlockPos.of(i.place()));
                            if (mob.position().distanceTo(c) > 1.5 && --repath <= 0) { nav.moveTo(c.x, c.y, c.z, 0.7); repath = 20; return; }
                        }
                        nav.stop();
                    }
                    // other species verbs the body didn't take: do nothing rather than guess
                }
            }
        }
    }
}
