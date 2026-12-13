package com.aof.buddies.leafy;

import com.aof.buddies.mind.*;
import com.aof.buddies.mind.mc.MindHost;
import com.aof.buddies.mind.mc.Perceiver;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Leafy's Creature Mind, wired into his body.
 *
 * The mind runs every server tick (it does real work only on its own schedule). It decides how frightened he is and
 * of whom, who he likes, when he greets you or his friends, when he plays, eats or rests, and what he does with his
 * free time. His jobs (follow, stay, organize) are still done by the goals that did them before; the mind decides
 * when a fright interrupts them and what he does when there's nothing to do.
 *
 * Everything that happens to him is reported to the mind as it happens: fed (by anyone), tamed, hurt (and by whom),
 * given a backpack or charm, corrected on where something goes, finished a chest, helped by another Leafy. That is
 * how he learns who to trust, what he likes, and how bold to be. {@link #ENABLED} switches back to the old fixed
 * rules at once (/creature mind on|off).
 */
public final class LeafyMind {
    private LeafyMind() {}

    public static volatile boolean ENABLED = true;

    /** The intents the reflex goal carries out (they interrupt his jobs). */
    static final Set<String> REFLEX = Set.of("flee", "shelter_with");
    /** The intents the free-time goal carries out. */
    static final Set<String> FREE_TIME = Set.of("wander", "look_around", "rest", "rest_at:under_leaves", "eat", "watch", "peek",
            "approach", "greet", "play", "investigate", "seek_comfort");

    static Mind mind(LeafyTravelerEntity l) { return ENABLED && !l.level().isClientSide ? MindHost.of(l) : null; }

    /** Called every server tick from aiStep. */
    static void tick(LeafyTravelerEntity l) {
        Mind m = mind(l);
        if (m == null) return;
        long now = l.level().getGameTime(), t0 = System.nanoTime();
        String job = !l.isTame() ? null : switch (l.getMode()) {
            case FOLLOW -> "follow"; case STAY -> "stay"; case ORGANIZE -> "organize"; case FREE -> "free";
        };
        if (!Objects.equals(job, m.assignment())) m.assign(job);
        if (l.isTame() && l.getOwnerUUID() != null && !l.getOwnerUUID().equals(m.owner())) m.setOwner(l.getOwnerUUID());
        m.grant("hide", true);
        m.grant("sort", l.hasCharm());
        if (m.wantsPerception(now)) m.perceive(Perceiver.look(l, m), now);
        if ((now + l.getId()) % 40 == 0) LeafySocial.listen(l, m);         // hears what kin called out
        Intent before = m.intent();
        Intent i = m.tick(now);
        if (i.is("greet") && !before.is("greet")) l.greetedAt = now;
        MindHost.timed(System.nanoTime() - t0);
        l.setExpression(m.expression());
        express(l, m, i);
        // his owner just came back: even in the middle of a job he stops for a moment to wave
        if (m.reunitedAt() == now && l.getOwner() != null) {
            l.getLookControl().setLookAt(l.getOwner(), 30, 30);
            l.triggerAnim("main", "wave");
        }
    }

    /** What clients need to choose his animation: his mood (held 2 s so it never flickers), what he's doing, his pace. */
    static void express(LeafyTravelerEntity l, Mind m, Intent i) {
        int mood;
        if (m.feel(Emotion.FEAR) > 0.3 || (m.feel(Emotion.ALERTNESS) > 0.6 && m.feel(Emotion.FEAR) > 0.15)) mood = LeafyTravelerEntity.NERVOUS;
        else if (m.feel(Emotion.LONELINESS) > 0.45 || m.feel(Emotion.STRESS) > 0.5) mood = LeafyTravelerEntity.SAD;
        else if (m.feel(Emotion.CONTENTMENT) > 0.5 || m.feel(Emotion.AFFECTION) > 0.5 || m.feel(Emotion.EXCITEMENT) > 0.45
                || m.feel(Emotion.PLAYFULNESS) > 0.5) mood = LeafyTravelerEntity.HAPPY;
        else mood = LeafyTravelerEntity.CALM;
        if (mood != l.moodCandidate) { l.moodCandidate = mood; l.moodSince = l.tickCount; }
        else if (l.tickCount - l.moodSince == 40 && l.getMood() != mood) {
            l.setMood(mood);
            var voice = switch (mood) {                         // he says how he feels once, when it changes
                case LeafyTravelerEntity.HAPPY -> com.aof.buddies.BuddiesMod.LEAFY_HAPPY;
                case LeafyTravelerEntity.NERVOUS -> com.aof.buddies.BuddiesMod.LEAFY_NERVOUS;
                case LeafyTravelerEntity.SAD -> com.aof.buddies.BuddiesMod.LEAFY_SAD;
                default -> null;
            };
            if (voice != null && !l.isHiding()) l.playSound(voice.get(), 0.6f, (float) (0.95 + 0.1 * l.getRandom().nextDouble()));
        }
        String a = i.action();
        l.setActivity(a.startsWith("rest") ? LeafyTravelerEntity.RESTING
                // curious only when he's examining something (a flower patch, a new chest): "watch" is him keeping
                // an eye on a player, which is attention, not curiosity (his species verb makes both "peek")
                : "investigate".equals(i.behaviour()) && (i.hasPlace() || i.target() != null) ? LeafyTravelerEntity.LOOKING
                : a.equals("play") ? LeafyTravelerEntity.PLAYING : LeafyTravelerEntity.NONE);
        l.setPace((float) (0.9 + 0.2 * m.trait(Trait.EAGERNESS)));
    }

    /** The mind wants him in his pack (replaces the fixed distance rules). */
    static boolean wantsToHide(LeafyTravelerEntity l) {
        Mind m = mind(l);
        return m != null && m.intent().is(m.species.verb(Trait.FEARFULNESS, "hide"));
    }

    /** True while he still feels threatened (keeps him in the pack until it's really calm). */
    static boolean stillAfraid(LeafyTravelerEntity l) {
        Mind m = mind(l);
        return m != null && m.threat() >= 0.18;
    }

    static void event(LeafyTravelerEntity l, Event.Kind k, UUID who, String detail) {
        Mind m = mind(l);
        if (m != null) m.event(Event.of(k, who, detail), l.level().getGameTime());
    }

    /** He just dived into his pack: every other Leafy close by gets the warning. */
    static void alarmKin(LeafyTravelerEntity l) {
        if (!ENABLED) return;
        Mind m = mind(l);
        String what = m == null || m.threatSource() == null ? "fright" : m.threatSource().type();
        LeafySocial.call(l, "danger", what, l.blockPosition());
        for (LeafyTravelerEntity o : LeafyTravelerEntity.near(l.level(), l.getBoundingBox().inflate(10, 4, 10)))
            if (o != l && !o.isHiding()) event(o, Event.Kind.STARTLED, l.getUUID(), "kin_hid");
    }

    /** He finished a chest. Satisfaction and confidence for him; nearby Leafies of the same owner see him help. */
    static void workDone(LeafyTravelerEntity l, String what) {
        Mind m = mind(l);
        if (m == null) return;
        m.event(Event.of(Event.Kind.TASK_DONE, null, what), l.level().getGameTime());
        for (LeafyTravelerEntity o : LeafyTravelerEntity.near(l.level(), l.getBoundingBox().inflate(16, 6, 16)))
            if (o != l && o.isTame() && Objects.equals(o.getOwnerUUID(), l.getOwnerUUID()))
                event(o, Event.Kind.KIN_HELPED, l.getUUID(), what);
    }

    /** Eager Leafies hurry, patient ones take their time: walking speed for his jobs. */
    static double pace(LeafyTravelerEntity l) {
        Mind m = mind(l);
        return m == null ? 1.0 : 0.88 + 0.3 * m.trait(Trait.EAGERNESS) + 0.1 * m.feel(Emotion.EXCITEMENT);
    }

    /** Ticks between stacks while sorting a chest: eager ones dig faster. */
    static int sortInterval(LeafyTravelerEntity l) {
        Mind m = mind(l);
        // eagerness sets his pace; experience makes him quicker still (a seasoned sorter wastes no time)
        if (m == null) return 6;
        double practice = Math.max(m.skill("deposit"), Math.max(m.skill("collect"), m.skill("fetch")));   // his chest jobs
        return Math.max(2, (int) Math.round(7.5 - 3 * m.trait(Trait.EAGERNESS) - 2 * practice));
    }

    /** In Organize mode free time stays by his chests: targets farther than this from home are ignored. */
    static boolean withinReach(LeafyTravelerEntity l, Vec3 p) {
        if (l.getMode() != LeafyTravelerEntity.Mode.ORGANIZE) return true;
        return p.distanceTo(Vec3.atCenterOf(l.getHome())) <= LeafyTravelerEntity.IDLE_RADIUS + 3;
    }

    // ================================================================== goals

    /** Frights that interrupt his jobs: running away, or running to someone he trusts. */
    static final class ReflexGoal extends Goal {
        private final LeafyTravelerEntity l;
        private int repath;
        ReflexGoal(LeafyTravelerEntity l) { this.l = l; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }

        private Intent want() { Mind m = mind(l); return m == null || l.isHiding() || l.isOrderedToSit() ? null : m.intent(); }
        @Override public boolean canUse() { Intent i = want(); return i != null && REFLEX.contains(i.action()); }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public void start() { repath = 0; }
        @Override public void stop() { l.getNavigation().stop(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override public void tick() {
            Intent i = want();
            if (i == null) return;
            Mind m = mind(l);
            Entity from = m.threatSource() == null ? null : ((net.minecraft.server.level.ServerLevel) l.level()).getEntity(m.threatSource().id());
            if (i.is("shelter_with")) {
                Entity owner = l.getOwner();
                if (owner == null) return;
                if (from != null) l.getLookControl().setLookAt(from, 30, 30);
                if (l.distanceTo(owner) > 2 && --repath <= 0) { l.getNavigation().moveTo(owner, 1.25); repath = 10; }
                else if (l.distanceTo(owner) <= 2) l.getNavigation().stop();
            } else {                                                       // flee
                if (--repath > 0 && !l.getNavigation().isDone()) return;
                Vec3 away = DefaultRandomPos.getPosAway(l, 14, 6, from != null ? from.position() : l.position());
                if (away != null) l.getNavigation().moveTo(away.x, away.y, away.z, 1.3);
                repath = 20;
            }
        }
    }

    /** His free time: wandering, greeting, playing with friends, eating berries off the ground, resting, watching. */
    static final class FreeTimeGoal extends Goal {
        private final LeafyTravelerEntity l;
        private Intent doing = Intent.IDLE;
        private int ticks, repath;
        private boolean waved;
        FreeTimeGoal(LeafyTravelerEntity l) { this.l = l; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }

        private Intent want() {
            Mind m = mind(l);
            if (m == null || l.isHiding() || l.isOrderedToSit() || l.isWorking()) return null;
            Intent i = m.intent();
            return FREE_TIME.contains(i.action()) ? i : null;
        }

        @Override public boolean canUse() { return want() != null; }
        @Override public boolean canContinueToUse() { return want() != null; }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void stop() { l.getNavigation().stop(); doing = Intent.IDLE; }

        @Override public void tick() {
            Intent i = want();
            if (i == null) return;
            Mind m = mind(l);
            if (!i.equals(doing)) { doing = i; ticks = 0; repath = 0; waved = false; }
            ticks++;
            var level = (net.minecraft.server.level.ServerLevel) l.level();
            Entity target = i.target() == null ? null : level.getEntity(i.target());
            if (target != null && !withinReach(l, target.position())) target = null;     // organizing: stays by his chests
            long now = level.getGameTime();
            double speed = Math.max(0.5, i.speed()) * pace(l);
            switch (i.action()) {
                case "wander" -> {
                    if (!l.getNavigation().isDone()) return;
                    if (l.getRandom().nextInt(4) != 0) return;             // little pauses between strolls
                    // a stroll never heads into a place he knows (or was told) is dangerous
                    Vec3 p = null;
                    for (int tries = 0; tries < 4 && p == null; tries++) {
                        Vec3 c = LandRandomPos.getPos(l, l.getMode() == LeafyTravelerEntity.Mode.ORGANIZE ? 5 : 10, 4);
                        if (c != null && !LeafySocial.dangerous(m, c.x, c.y, c.z)) p = c;
                    }
                    if (p != null) l.getNavigation().moveTo(p.x, p.y, p.z, speed * 0.8);
                }
                case "approach" -> { if (target != null) walkTo(target, 4, speed); }
                case "greet" -> {
                    if (target == null) { done(m, false, now); return; }
                    l.getLookControl().setLookAt(target, 30, 30);
                    if (walkTo(target, 2.2, speed) && !waved) {
                        waved = true;
                        l.triggerAnim("main", "wave");
                        level.sendParticles(net.minecraft.core.particles.ParticleTypes.HEART, l.getX(), l.getY() + 1.2, l.getZ(), 1, 0.2, 0.1, 0.2, 0);
                    }
                    if (waved && ticks > 30) done(m, true, now);
                }
                case "play" -> {
                    if (target == null) { done(m, false, now); return; }
                    // play tag: dart round his friend in short hops
                    if (--repath <= 0) {
                        double a = l.getRandom().nextDouble() * Math.PI * 2;
                        l.getNavigation().moveTo(target.getX() + Math.cos(a) * 2.5, target.getY(), target.getZ() + Math.sin(a) * 2.5, 1.15);
                        repath = 25;
                    }
                    if (l.onGround() && l.getRandom().nextInt(18) == 0) l.getJumpControl().jump();
                    if (ticks > 120) done(m, true, now);
                }
                case "eat" -> {
                    if (!(target instanceof ItemEntity it) || it.getItem().isEmpty()) { done(m, false, now); return; }
                    if (walkTo(it, 2.0, speed)) {
                        String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(it.getItem().getItem()));
                        it.getItem().shrink(1);
                        l.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT, 0.6f, 1.3f);
                        l.heal(2);
                        m.event(Event.of(Event.Kind.FED, null, id), now);
                        l.triggerAnim("main", "happy_hop");
                        l.playSound(com.aof.buddies.BuddiesMod.LEAFY_CHIRP.get(), 0.6f, 1f);
                        done(m, true, now);
                    }
                }
                case "watch", "peek", "investigate" -> {
                    if (i.hasPlace()) {                                    // something new: go and have a look
                        var at = net.minecraft.core.BlockPos.of(i.place());
                        Vec3 c = Vec3.atCenterOf(at);
                        if (!withinReach(l, c)) { done(m, false, now); return; }
                        l.getLookControl().setLookAt(c.x, c.y, c.z);
                        if (l.position().distanceTo(c) > 2.2) { if (--repath <= 0) { l.getNavigation().moveTo(c.x, at.getY(), c.z, speed * 0.8); repath = 10; } }
                        else { l.getNavigation().stop(); if (ticks > 60) done(m, true, now); }
                        return;
                    }
                    l.getNavigation().stop();
                    if (target != null) l.getLookControl().setLookAt(target, 20, 20);
                }
                case "seek_comfort" -> {                                   // off to where the light suits him
                    if (!l.getNavigation().isDone()) return;
                    Vec3 best = null; double bestScore = Double.MAX_VALUE;
                    for (int t = 0; t < 8; t++) {
                        Vec3 c = LandRandomPos.getPos(l, 10, 4);
                        if (c == null) continue;
                        int light = l.level().getMaxLocalRawBrightness(net.minecraft.core.BlockPos.containing(c));
                        var h = m.species.habitat;
                        double off = light < h.lightMin() ? h.lightMin() - light : light > h.lightMax() ? light - h.lightMax() : 0;
                        if (off < bestScore) { bestScore = off; best = c; }
                    }
                    if (best != null) l.getNavigation().moveTo(best.x, best.y, best.z, speed);
                    if (ticks > 100) done(m, true, now);
                }
                case "look_around" -> {
                    if (ticks % 40 == 1) l.getLookControl().setLookAt(l.getX() + l.getRandom().nextGaussian() * 4, l.getEyeY(), l.getZ() + l.getRandom().nextGaussian() * 4);
                }
                default -> {                                               // rest, at his favourite spot if he has one
                    if (i.hasPlace()) {
                        Vec3 c = Vec3.atBottomCenterOf(net.minecraft.core.BlockPos.of(i.place()));
                        if (withinReach(l, c) && l.position().distanceTo(c) > 1.5 && ticks < 200) {
                            if (--repath <= 0) { l.getNavigation().moveTo(c.x, c.y, c.z, speed * 0.8); repath = 20; }
                            return;
                        }
                    }
                    l.getNavigation().stop();
                    if (ticks > 400) done(m, true, now);
                }
            }
        }

        /** A free-time activity is over: tell the mind once, then start counting afresh if it picks the same again. */
        private void done(Mind m, boolean ok, long now) {
            m.finish(ok, now);
            doing = Intent.IDLE; ticks = 0; waved = false; repath = 0;
        }

        /** Walks toward something; true once he's within reach of it. */
        private boolean walkTo(Entity e, double reach, double speed) {
            if (l.distanceTo(e) <= reach) { l.getNavigation().stop(); return true; }
            if (--repath <= 0) { l.getNavigation().moveTo(e, speed); repath = 10; }
            return false;
        }
    }

    /** Who hurt him, if anyone did. */
    static UUID attacker(net.minecraft.world.damagesource.DamageSource src) {
        Entity e = src.getEntity();
        return e instanceof LivingEntity ? e.getUUID() : null;
    }
}
