package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.Instinct;
import com.aof.buddies.mind.Mind;
import com.aof.buddies.mind.Percept;
import com.aof.buddies.mind.Perception;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * What a creature notices, gathered from the world in one bounding-box query (not every tick: the mind asks for it
 * every 10 ticks near players and every 40 otherwise). The mind decides what it all means.
 */
public final class Perceiver {
    private Perceiver() {}

    public static final double RANGE = 16, BOSS_RANGE = 24;

    public static Perception look(Mob self, Mind mind) {
        var b = Perception.builder().at(self.blockPosition().asLong())
                .fact("health", self.getHealth() / Math.max(1, self.getMaxHealth()))
                .fact("light", self.level().getMaxLocalRawBrightness(self.blockPosition()))
                .fact("day", self.level().isDay() ? 1 : 0);
        int players = 0;
        AABB box = self.getBoundingBox().inflate(BOSS_RANGE, 8, BOSS_RANGE);
        String selfType = typeOf(self);
        boolean hunter = mind.species.has(Instinct.PREDATOR) || mind.species.has(Instinct.HUNTING);
        for (LivingEntity e : self.level().getEntitiesOfClass(LivingEntity.class, box, x -> x != self && x.isAlive())) {
            double d = Math.sqrt(self.distanceToSqr(e)) - e.getBbWidth() / 2;
            boolean boss = com.aof.buddies.world.BossThreat.isBoss(e);
            if (d > (boss ? BOSS_RANGE : RANGE)) continue;
            if (e instanceof Player p) {
                if (p.isSpectator()) continue;
                players++;
                if (p.isCreative() && !p.getUUID().equals(mind.owner())) continue;      // builders aren't part of the world
                Percept.Kind k = p.getUUID().equals(mind.owner()) ? Percept.Kind.OWNER : Percept.Kind.PLAYER;
                Percept pc = Percept.of(k, p.getUUID(), "player", d);
                b.see(p.isCrouching() ? pc.sneaking() : pc);
            } else if (typeOf(e).equals(selfType)) {
                b.see(withMind(Percept.of(Percept.Kind.KIN, e.getUUID(), selfType, d), e));
            } else if (boss) {
                b.see(Percept.of(Percept.Kind.BOSS, e.getUUID(), typeOf(e), d).withThreat(1));
            } else if (e instanceof Enemy && !(e instanceof TamableAnimal t && t.isTame())) {
                b.see(Percept.of(Percept.Kind.HOSTILE, e.getUUID(), typeOf(e), d).withThreat(threat(e)));
            } else if (hunter && e instanceof Animal && e.getBbHeight() < self.getBbHeight()) {
                b.see(Percept.of(Percept.Kind.PREY, e.getUUID(), typeOf(e), d));
            } else {
                b.see(withMind(Percept.of(Percept.Kind.CREATURE, e.getUUID(), typeOf(e), d), e));
            }
        }
        b.fact("players_near", players);
        interesting(self, mind, b);
        // food on the ground
        var diet = mind.species.diet;
        if (!"none".equals(diet.type())) {
            for (ItemEntity it : self.level().getEntitiesOfClass(ItemEntity.class, self.getBoundingBox().inflate(12, 3, 12))) {
                String id = String.valueOf(ForgeRegistries.ITEMS.getKey(it.getItem().getItem()));
                Percept.Kind k = diet.treats().contains(id) || diet.favorites().contains(id) ? Percept.Kind.TREAT
                        : diet.primary().contains(id) || diet.secondary().contains(id) ? Percept.Kind.FOOD : null;
                if (k != null) b.see(Percept.of(k, it.getUUID(), id, Math.sqrt(self.distanceToSqr(it))));
            }
        }
        return b.build();
    }

    /**
     * Things in the surroundings this species finds interesting (its habitat "enrichment": flowers, chests, berry
     * bushes...), sampled at a few random spots each look rather than scanned, and only ones it hasn't looked at yet.
     */
    /** What each creature has spotted lately (place -> kind, and when), kept ~10 s so its interest can hold. */
    private static final java.util.Map<Mob, java.util.Map<Long, long[]>> SPOTTED = new java.util.WeakHashMap<>();
    private static final java.util.Map<Mob, java.util.Map<Long, String>> SPOTTED_KIND = new java.util.WeakHashMap<>();
    static final long REMEMBER_SPOTTED = 200;

    static void interesting(Mob self, Mind mind, Perception.Builder b) {
        var wants = mind.species.habitat.enrichment();
        if (wants == null || wants.isEmpty()) return;
        var level = self.level();
        var r = self.getRandom();
        long now = level.getGameTime();
        var when = SPOTTED.computeIfAbsent(self, k -> new java.util.HashMap<>());
        var kinds = SPOTTED_KIND.computeIfAbsent(self, k -> new java.util.HashMap<>());
        for (int i = 0; i < 64; i++) {                       // quick glances around it each look (a block read each: cheap)
            var p = self.blockPosition().offset(r.nextInt(17) - 8, r.nextInt(5) - 2, r.nextInt(17) - 8);
            long at = p.asLong();
            if (when.containsKey(at) || mind.noticed(at) || !level.isLoaded(p)) continue;
            String kind = enrichmentAt(level, p, wants);
            if (kind != null) { when.put(at, new long[]{now}); kinds.put(at, kind); }
        }
        when.entrySet().removeIf(e -> now - e.getValue()[0] > REMEMBER_SPOTTED || mind.noticed(e.getKey()));
        kinds.keySet().retainAll(when.keySet());
        int shown = 0;
        for (var e : when.entrySet()) {
            if (shown++ >= 4) break;
            var p = net.minecraft.core.BlockPos.of(e.getKey());
            b.see(Percept.at(Percept.Kind.INTERESTING, kinds.get(e.getKey()), Math.sqrt(self.blockPosition().distSqr(p)), e.getKey()));
        }
    }

    private static String enrichmentAt(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos p, java.util.List<String> wants) {
        var st = level.getBlockState(p);
        if (st.isAir()) return null;
        for (String w : wants) {
            boolean hit = switch (w) {
                case "flowers" -> st.is(net.minecraft.tags.BlockTags.FLOWERS);
                case "chests" -> level.getBlockEntity(p) instanceof BaseContainerBlockEntity;
                case "berry_bushes" -> st.getBlock() instanceof net.minecraft.world.level.block.SweetBerryBushBlock;
                case "crops" -> st.is(net.minecraft.tags.BlockTags.CROPS);
                case "logs" -> st.is(net.minecraft.tags.BlockTags.LOGS);
                default -> w.contains(":") && String.valueOf(ForgeRegistries.BLOCKS.getKey(st.getBlock())).equals(w);
            };
            if (hit) return w;
        }
        return null;
    }

    /** Another creature with a mind: its rank among its kind and what it's doing, so others can follow a leader,
     *  join a hunt or shadow a hunter. A mob that targets something counts as attacking even without a mind. */
    static Percept withMind(Percept p, LivingEntity e) {
        if (!(e instanceof Mob mob)) return p;
        Mind other = MindHost.of(mob);
        if (other != null) return p.ranked(other.rank(), other.intent().action());
        return mob.getTarget() != null ? p.ranked(0, "attack") : p;
    }

    /** A rough danger level from how hard it hits (a zombie ~0.5, a vindicator ~0.75). */
    static double threat(LivingEntity e) {
        var atk = e.getAttribute(Attributes.ATTACK_DAMAGE);
        double dmg = atk == null ? 2 : atk.getValue();
        return Math.min(1, 0.25 + dmg / 12.0);
    }

    static String typeOf(LivingEntity e) { return String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(e.getType())); }

    /** True if a block entity counts as storage a creature might notice (kept simple; Leafy has its own survey). */
    public static boolean isStorage(net.minecraft.world.level.block.entity.BlockEntity be) { return be instanceof BaseContainerBlockEntity; }
}
