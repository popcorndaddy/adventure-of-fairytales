package com.aof.buddies.world;

import com.aof.buddies.courier.VillageLetters;
import com.aof.buddies.knights.KnightEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Bosses treat hired knights the way they treat players. Every half second each boss in a fight weighs everyone it
 * could be fighting (players and hired knights, within 32 blocks) by how much damage they have done to it lately and
 * how close they are, and turns on the biggest threat. It sticks with its current target unless someone else is
 * clearly ahead (so it doesn't flicker), and it won't switch more than once every 3 seconds.
 */
public final class BossThreat {
    private static final double RANGE = 32, AGGRO = 16;
    private static final float DECAY = 0.9f;         // per half second: damage keeps counting for about 5 seconds
    private static final double STICK = 1.3;          // the current target's score counts 30% more
    private static final int SWITCH_COOLDOWN = 60;

    private static final class Fight { final Map<UUID, Float> damage = new HashMap<>(); long switched; }
    private static final Map<Mob, Fight> BOSSES = new WeakHashMap<>();

    /** For /leafy boss: the damage each fighter has done lately. */
    public static String describe(Mob boss) {
        Fight f; synchronized (BOSSES) { f = BOSSES.get(boss); }
        if (f == null) return "untracked";
        StringBuilder sb = new StringBuilder();
        f.damage.forEach((u, v) -> { Entity en = ((ServerLevel) boss.level()).getEntity(u); sb.append(en == null ? u.toString().substring(0, 8) : String.join(",", en.getTags())).append('=').append(Math.round(v)).append(' '); });
        return sb.toString().trim();
    }

    public static boolean isBoss(Entity e) { return e instanceof Mob m && !(e instanceof KnightEntity) && VillageLetters.counts(m); }

    /** Players, and knights that are hired or already fighting this boss. */
    static boolean fighter(LivingEntity e, Mob boss) {
        if (!e.isAlive() || e == boss) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        if (e instanceof KnightEntity k) return k.kind() != KnightEntity.Kind.DESERTER && (k.hired() || k.getTarget() == boss);
        return false;
    }

    @SubscribeEvent public void onJoin(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && isBoss(e.getEntity())) synchronized (BOSSES) { BOSSES.putIfAbsent((Mob) e.getEntity(), new Fight()); }
    }

    @SubscribeEvent public void onHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Mob boss) || boss.level().isClientSide) return;
        Fight f;
        synchronized (BOSSES) { f = BOSSES.get(boss); }
        if (f == null) return;
        Entity src = e.getSource().getEntity();                         // the shooter, not the arrow
        if (src instanceof LivingEntity l && fighter(l, boss)) f.damage.merge(l.getUUID(), e.getAmount(), Float::sum);
    }

    @SubscribeEvent public void onTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level) || level.getGameTime() % 10 != 0) return;
        Mob[] bosses;
        synchronized (BOSSES) { bosses = BOSSES.keySet().toArray(new Mob[0]); }
        for (Mob boss : bosses) {
            if (boss.level() != level) continue;
            if (!boss.isAlive()) { synchronized (BOSSES) { BOSSES.remove(boss); } continue; }
            Fight f;
            synchronized (BOSSES) { f = BOSSES.get(boss); }
            if (f == null) continue;
            f.damage.replaceAll((k, v) -> v * DECAY);
            f.damage.values().removeIf(v -> v < 0.5f);
            weigh(level, boss, f);
        }
    }

    private static void weigh(ServerLevel level, Mob boss, Fight f) {
        LivingEntity current = boss.getTarget();
        boolean fighting = current != null && current.isAlive();
        LivingEntity best = null;
        double bestScore = -1, currentScore = -1;
        for (LivingEntity c : level.getEntitiesOfClass(LivingEntity.class, boss.getBoundingBox().inflate(RANGE), c -> fighter(c, boss))) {
            double d = Math.sqrt(boss.distanceToSqr(c));
            if (!fighting && f.damage.isEmpty() && d > AGGRO) continue;          // not in a fight yet: only notice close ones
            if (!(c instanceof Player) && !boss.hasLineOfSight(c) && !f.damage.containsKey(c.getUUID())) continue;
            double score = 2 * f.damage.getOrDefault(c.getUUID(), 0f) + Math.max(0, RANGE - d) * 0.5;   // damage first, then closeness
            if (c == current) { score *= STICK; currentScore = score; }
            if (score > bestScore) { bestScore = score; best = c; }
        }
        if (best == null || best == current) return;
        // only take over a fight with a player or knight (not one it's having with some other mob) when someone is a real threat
        if (fighting && currentScore < 0 && !(current instanceof Player) && f.damage.isEmpty()) return;
        if (fighting && level.getGameTime() - f.switched < SWITCH_COOLDOWN) return;
        boss.setTarget(best);
        if (boss.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, net.minecraft.world.entity.ai.memory.MemoryStatus.REGISTERED))
            boss.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, best);
        f.switched = level.getGameTime();
    }
}
