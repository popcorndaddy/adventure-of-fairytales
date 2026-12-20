package com.aof.buddies.compat.dragons;

import com.aof.buddies.team.Teams;
import net.magister.liberanimalium.chassis.FaunaBase;
import net.magister.liberanimalium.fauna.core.FaunaMind;
import net.magister.liberanimalium.fauna.know.SocialBook;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

/**
 * Tamed Book of Dragons dragons (owner, 19 Dec 22:45): "they should be obedient and friendly to anyone on your team,
 * fully from the jump."
 * <ul>
 *   <li>Obedience: once a second the dragon's obedience is pinned to full through the engine's own
 *       {@code FaunaMind.forceComply}, so fear, hunger, anger and tiredness no longer make it ignore orders. The
 *       Rattlestaff's separate "too scared" refusal is removed in {@code DragonCommandMixin}.</li>
 *   <li>Team: once a second the dragon is calmed toward every teammate nearby (fear and anger eased past zero,
 *       familiarity up), and {@code FaunaFriendlyMixin} adds teammates and the team's pets to the engine's own
 *       friend check. Two safety nets here block target changes and damage against them.</li>
 * </ul>
 * Only registered when Book of Dragons' engine is installed. Wild dragons are never touched.
 */
public final class DragonTeamwork {
    private static final double TEAM_RANGE = 96;          // teammates the dragon could plausibly be dealing with
    private static final float CALM = 2f;                 // eases fear and anger well past zero, into comfort

    /** The dragon's owner, or null if it's wild. */
    static UUID owner(FaunaBase dragon) {
        return dragon.isTame() ? dragon.getOwnerUUID() : null;
    }

    /** Is this entity on the dragon's team: a teammate, or a pet or dragon a teammate owns? */
    public static boolean friendly(FaunaBase dragon, Entity target) {
        UUID owner = owner(dragon);
        if (owner == null || target == null || target == dragon) return false;
        if (target instanceof Player p) return Teams.same(owner, p.getUUID());
        if (target instanceof OwnableEntity pet && pet.getOwnerUUID() != null) {
            if (target instanceof FaunaBase other && !other.isTame()) return false;
            return Teams.same(owner, pet.getOwnerUUID());
        }
        return false;
    }

    /** May this player command the dragon with a Rattlestaff? */
    public static boolean teamCommands(FaunaBase dragon, Player player) {
        UUID owner = owner(dragon);
        return owner != null && player != null && Teams.same(owner, player.getUUID());
    }

    @SubscribeEvent
    public void tick(LivingEvent.LivingTickEvent e) {
        if (!(e.getEntity() instanceof FaunaBase dragon) || !(dragon.level() instanceof ServerLevel level)) return;
        if ((dragon.tickCount + dragon.getId()) % 20 != 0) return;
        UUID owner = owner(dragon);
        if (owner == null) return;
        FaunaMind mind = dragon.faunaMind();
        if (mind == null) return;
        if (DragonConfig.alwaysObey()) mind.forceComply(1f);
        if (!DragonConfig.teamFriendly()) return;
        SocialBook social = mind.knowledge().social();
        social.soothe(owner, CALM);
        for (ServerPlayer p : level.players()) {
            if (p.getUUID().equals(owner) || p.distanceToSqr(dragon) > TEAM_RANGE * TEAM_RANGE) continue;
            if (!Teams.same(owner, p.getUUID())) continue;
            social.soothe(p.getUUID(), CALM);
            social.habituate(p.getUUID());
        }
        for (Entity near : level.getEntities(dragon, dragon.getBoundingBox().inflate(32), n -> n instanceof OwnableEntity)) {
            if (friendly(dragon, near)) social.soothe(near.getUUID(), CALM);
        }
    }

    /** Safety net 1: never pick a teammate or the team's pets as a target. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void target(LivingChangeTargetEvent e) {
        if (!DragonConfig.protectTeam() || !(e.getEntity() instanceof FaunaBase dragon)) return;
        LivingEntity next = e.getNewTarget();
        if (next != null && friendly(dragon, next)) e.setCanceled(true);
    }

    /** Safety net 2: no damage from a tamed dragon (bites, tail, fire, projectiles) to its team or their pets. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void attack(LivingAttackEvent e) {
        if (!DragonConfig.protectTeam()) return;
        Entity source = e.getSource().getEntity();
        if (source instanceof FaunaBase dragon && friendly(dragon, e.getEntity())) e.setCanceled(true);
    }
}
