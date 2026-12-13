package com.aof.buddies.book;

import com.aof.buddies.mind.FieldGuideWriter.Knowledge;
import com.aof.buddies.mind.SpeciesProfile;
import com.aof.buddies.mind.mc.MindSpecies;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * How the book fills in. Once a second per player, one box query: a creature in plain sight is glimpsed, one you keep
 * your eyes on for twenty seconds in all (it needn't be at once) is studied, and one you own is befriended.
 */
public final class KnowledgeTracker {
    static final double SEE_RANGE = 24, STUDY_RANGE = 16;
    static final int STUDY_TICKS = 400;
    static final double LOOK_DOT = 0.93;            // within about 20 degrees of where you're looking

    private final Map<UUID, Map<String, Integer>> watched = new HashMap<>();

    static SpeciesProfile species(Mob mob) {
        return MindSpecies.REGISTRY.forEntity(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()))).orElse(null);
    }

    static boolean owns(ServerPlayer p, Mob mob) {
        return mob instanceof TamableAnimal t && p.getUUID().equals(t.getOwnerUUID());
    }

    @SubscribeEvent
    public void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.isSpectator() || p.tickCount % 20 != 0) return;
        Vec3 eye = p.getEyePosition();
        Vec3 look = p.getViewVector(1f);
        Set<String> eyesOn = new HashSet<>();
        for (Mob mob : p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(SEE_RANGE), Mob::isAlive)) {
            SpeciesProfile sp = species(mob);
            if (sp == null) continue;
            if (owns(p, mob)) { CreatureKnowledge.raise(p, sp, Knowledge.BEFRIENDED); continue; }
            if (mob.isInvisible() || !p.hasLineOfSight(mob)) continue;
            CreatureKnowledge.raise(p, sp, Knowledge.GLIMPSED);
            if (CreatureKnowledge.get(p, sp.id).ordinal() >= Knowledge.STUDIED.ordinal()) continue;
            Vec3 to = mob.getBoundingBox().getCenter().subtract(eye);
            double d = to.length();
            if (d > 0.01 && d <= STUDY_RANGE && to.scale(1 / d).dot(look) > LOOK_DOT) eyesOn.add(sp.id);
        }
        if (eyesOn.isEmpty()) return;
        Map<String, Integer> mine = watched.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        for (String id : eyesOn) {
            if (mine.merge(id, 20, Integer::sum) < STUDY_TICKS) continue;
            mine.remove(id);
            MindSpecies.REGISTRY.get(id).ifPresent(sp -> CreatureKnowledge.raise(p, sp, Knowledge.STUDIED));
        }
    }

    @SubscribeEvent
    public void tamed(AnimalTameEvent e) {
        if (e.getTamer() instanceof ServerPlayer p) {
            Mob mob = e.getAnimal();
            SpeciesProfile sp = species(mob);
            if (sp != null) CreatureKnowledge.raise(p, sp, Knowledge.BEFRIENDED);
        }
    }

    @SubscribeEvent
    public void died(LivingDeathEvent e) {
        if (e.getEntity().level().isClientSide || !(e.getEntity() instanceof TamableAnimal t) || species(t) == null) return;
        if (t.getOwner() instanceof ServerPlayer p) CreatureKnowledge.markLost(p, t.getUUID());
    }

    @SubscribeEvent
    public void left(PlayerEvent.PlayerLoggedOutEvent e) {
        watched.remove(e.getEntity().getUUID());
    }
}
