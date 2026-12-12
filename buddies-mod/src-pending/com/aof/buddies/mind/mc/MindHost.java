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

        @Override public boolean canUse() { return of(mob) != null; }
        @Override public boolean canContinueToUse() { return true; }
        @Override public boolean requiresUpdateEveryTick() { return true; }

        @Override
        public void tick() {
            Mind m = of(mob);
            if (m == null) return;
            long now = mob.level().getGameTime();
            if (m.wantsPerception(now)) m.perceive(Perceiver.look(mob, m), now);
            Intent i = m.tick(now);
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
                case "stay", "rest", "watch", "peek", "look_around", "idle" -> {
                    if (!i.is("look_around")) nav.stop();
                    if (target != null) mob.getLookControl().setLookAt(target, 20, 20);
                }
                default -> { }      // species verbs the body didn't take: do nothing rather than guess
            }
        }
    }
}
