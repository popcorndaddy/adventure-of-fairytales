package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.Event;
import com.aof.buddies.mind.Intent;
import com.aof.buddies.mind.Mind;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/**
 * Runs a mind beside a creature that keeps its own AI (bosses, knights). The creature calls {@link #tick} from its
 * server AI step and {@link #hurt} when damaged; it reads {@link Mind#intent()} and acts on it its own way. Nothing
 * here moves the creature except {@link RetreatGoal}, which a creature adds only if stepping back suits it.
 */
public final class MindDriver {
    private MindDriver() {}

    /** Perceives and thinks on the mind's own schedule. Returns the mind, or null if minds are off or it has none. */
    public static Mind tick(Mob mob) {
        if (!MindHost.ENABLED || mob.level().isClientSide) return null;
        Mind m = MindHost.of(mob);
        if (m == null) return null;
        long now = mob.level().getGameTime(), t0 = System.nanoTime();
        if (m.wantsPerception(now)) m.perceive(Perceiver.look(mob, m), now);
        m.tick(now);
        MindHost.timed(System.nanoTime() - t0);
        return m;
    }

    public static void hurt(Mob mob, DamageSource src) {
        if (!MindHost.ENABLED || mob.level().isClientSide) return;
        Mind m = MindHost.of(mob);
        if (m != null) m.event(Event.of(Event.Kind.HURT, src.getEntity() instanceof LivingEntity le ? le.getUUID() : null), mob.level().getGameTime());
    }

    /** The living entity the intent is about, if it's still here. */
    public static LivingEntity target(Mob mob, Intent i) {
        if (i.target() == null) return null;
        Entity e = ((ServerLevel) mob.level()).getEntity(i.target());
        return e instanceof LivingEntity le && le.isAlive() ? le : null;
    }

    /** Saves the mind into the creature's own save data (call from addAdditionalSaveData). */
    public static void save(Mob mob, CompoundTag tag) {
        if (mob.level().isClientSide || MindHost.of(mob) == null) return;
        MindHost.save(mob);
        tag.put("AofMind", mob.getPersistentData().getCompound(MindHost.KEY).copy());
    }

    /** Restores it (call from readAdditionalSaveData). */
    public static void load(Mob mob, CompoundTag tag) {
        if (tag.contains("AofMind")) mob.getPersistentData().put(MindHost.KEY, tag.getCompound("AofMind").copy());
    }

    /** Steps back from a fight it's losing (the "retreat" intent): drops its target and walks away from the foe. */
    public static final class RetreatGoal extends Goal {
        private final PathfinderMob mob;
        private int repath;
        public RetreatGoal(PathfinderMob mob) { this.mob = mob; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        private boolean wants() {
            if (!MindHost.ENABLED) return false;
            Mind m = MindHost.of(mob);
            return m != null && m.intent().is("retreat");
        }
        @Override public boolean canUse() { return wants(); }
        @Override public boolean canContinueToUse() { return wants(); }
        @Override public void start() { mob.setTarget(null); repath = 0; }
        @Override public void stop() { mob.getNavigation().stop(); }
        @Override public void tick() {
            Mind m = MindHost.of(mob);
            LivingEntity foe = m == null ? null : target(mob, m.intent());
            if (foe != null) mob.getLookControl().setLookAt(foe, 30, 30);
            if (mob.getTarget() != null) mob.setTarget(null);
            if (--repath > 0 && !mob.getNavigation().isDone()) return;
            Vec3 away = DefaultRandomPos.getPosAway(mob, 12, 5, foe != null ? foe.position() : mob.position());
            if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, 1.25);
            repath = 20;
        }
    }

    // ================================================================== bosses
    /** A boss's challengers, kept by the world, so a boss knows who beat one of its kind before, even a new one. */
    public static final class BossRecords extends SavedData {
        /** species id -> player -> {fights, times the player won} */
        private final Map<String, Map<UUID, int[]>> bySpecies = new HashMap<>();

        public static BossRecords get(ServerLevel level) {
            return level.getServer().overworld().getDataStorage().computeIfAbsent(BossRecords::load, BossRecords::new, "aof_boss_records");
        }

        static BossRecords load(CompoundTag t) {
            BossRecords r = new BossRecords();
            for (String sp : t.getAllKeys()) {
                Map<UUID, int[]> m = new HashMap<>();
                for (Tag e : t.getList(sp, Tag.TAG_COMPOUND)) {
                    CompoundTag c = (CompoundTag) e;
                    m.put(c.getUUID("p"), new int[]{c.getInt("f"), c.getInt("w")});
                }
                r.bySpecies.put(sp, m);
            }
            return r;
        }

        @Override public CompoundTag save(CompoundTag t) {
            bySpecies.forEach((sp, m) -> {
                ListTag l = new ListTag();
                m.forEach((p, v) -> { CompoundTag c = new CompoundTag(); c.putUUID("p", p); c.putInt("f", v[0]); c.putInt("w", v[1]); l.add(c); });
                t.put(sp, l);
            });
            return t;
        }

        public Map<UUID, int[]> of(String species) { return bySpecies.getOrDefault(species, Map.of()); }
        void fought(String species, UUID p, boolean won) {
            int[] v = bySpecies.computeIfAbsent(species, k -> new HashMap<>()).computeIfAbsent(p, k -> new int[2]);
            v[0]++; if (won) v[1]++;
            setDirty();
        }
    }

    static String species(Mob mob) { return String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType())); }

    /** A new boss mind learns from the world's records who has beaten its kind before (called once per boss). */
    public static void seedFromRecords(Mob boss) {
        Mind m = MindHost.of(boss);
        if (m == null || !(boss.level() instanceof ServerLevel sl)) return;
        if (m.memory.preferences.value("seeded") != null) return;
        long now = sl.getGameTime();
        BossRecords.get(sl).of(species(boss)).forEach((p, v) -> {
            if (v[1] <= 0) return;
            m.memory.relationships.adjust(p, "player", now, 0, 0, 0, Math.min(1, 0.5 + 0.15 * v[1]));
            m.memory.episodes.record("defeated_by", p, com.aof.buddies.mind.Perception.NOWHERE, 1.0, -1.0, now);
        });
        m.memory.preferences.set("seeded", "1", com.aof.buddies.mind.Provenance.INDIVIDUAL_START, 1, now);
    }

    /** The boss died: everyone who fought it is recorded, as winners. */
    public static void bossDefeated(Mob boss) {
        Mind m = MindHost.of(boss);
        if (m == null || !(boss.level() instanceof ServerLevel sl)) return;
        String sp = species(boss);
        var rec = BossRecords.get(sl);
        for (var b : m.memory.relationships.all()) {
            if (!"player".equals(b.kind) || b.fear + b.rivalry <= 0) continue;     // only people who actually fought it
            rec.fought(sp, b.id, true);
        }
    }

    /** A player died to the boss: a fight it won. */
    public static void bossWon(Mob boss, ServerPlayer victim) {
        if (boss.level() instanceof ServerLevel sl) BossRecords.get(sl).fought(species(boss), victim.getUUID(), false);
    }

    /** "The Gate Knight remembers you." Said once to a returning challenger, with the boss's own sound. */
    public static void challenge(Mob boss, LivingEntity who, net.minecraft.sounds.SoundEvent sound) {
        if (sound != null) boss.playSound(sound, 3f, 0.9f);
        if (who instanceof ServerPlayer sp)
            sp.displayClientMessage(Component.literal(boss.getName().getString() + " remembers you."), true);
        Mind m = MindHost.of(boss);
        if (m != null) m.finish(true, boss.level().getGameTime());
    }

    /** Applies the boss intents every boss shares: focus on the most dangerous attacker, challenge a returning one. */
    public static Intent bossStep(Mob boss, net.minecraft.sounds.SoundEvent challengeSound) {
        Mind m = tick(boss);
        if (m == null) return Intent.IDLE;
        seedFromRecords(boss);
        Intent i = m.intent();
        LivingEntity who = target(boss, i);
        switch (i.action()) {
            case "focus" -> { if (who != null && boss.getTarget() != who && boss.distanceTo(who) < 32) boss.setTarget(who); }
            case "challenge" -> { if (who != null) { boss.getLookControl().setLookAt(who, 30, 30); challenge(boss, who, challengeSound); } else m.finish(false, boss.level().getGameTime()); }
            default -> { }
        }
        return i;
    }
}
