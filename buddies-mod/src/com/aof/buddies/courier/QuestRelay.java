package com.aof.buddies.courier;

import com.aof.buddies.BuddiesMod;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Bramble runs a finished Realm RPG quest back to the villager who gave it. The quest mod keeps each player's quest
 * in a capability (who gave it, where they stand, whether it's done). When Bramble comes back, the villager's chunk
 * is loaded for a moment and the villager is "talked to" exactly as if the player were standing there; whatever the
 * villager hands out (dropped at their feet by the quest mod) is caught and given to the player instead.
 */
public final class QuestRelay {
    private static final int AWAY_TICKS = 20 * 30;
    private static final Map<UUID, Trip> TRIPS = new HashMap<>();

    private static final class Trip {
        final UUID player; final String npcUuid, npcName; final double x, z; final long back;
        boolean loaded;
        Trip(UUID player, String npcUuid, String npcName, double x, double z, long back) {
            this.player = player; this.npcUuid = npcUuid; this.npcName = npcName; this.x = x; this.z = z; this.back = back;
        }
        int cx() { return ((int) Math.floor(x)) >> 4; }
        int cz() { return ((int) Math.floor(z)) >> 4; }
    }

    // ---------------------------------------------------------------- reading the quest mod

    private static Capability<?> cap;
    private static boolean looked;

    private static Object vars(ServerPlayer p) {
        if (!looked) {
            looked = true;
            if (ModList.get().isLoaded("realmrpg_quests")) {
                try {
                    Class<?> c = Class.forName("net.mcreator.realmrpgquests.network.RealmrpgQuestsModVariables");
                    cap = (Capability<?>) c.getField("PLAYER_VARIABLES_CAPABILITY").get(null);
                } catch (Throwable t) { BuddiesMod.LOG.warn("Realm RPG Quests found but its quest data couldn't be read: {}", t.toString()); }
            }
        }
        if (cap == null) return null;
        return p.getCapability(cap, null).orElse(null);
    }

    private static Object field(Object o, String name) {
        try { Field f = o.getClass().getField(name); return f.get(o); } catch (Throwable t) { return null; }
    }

    /** True if this player has a Realm RPG quest that's finished and waiting to be handed in. */
    public static boolean ready(ServerPlayer p) {
        Object v = vars(p);
        return v != null && Boolean.TRUE.equals(field(v, "hasActiveQuest")) && Boolean.TRUE.equals(field(v, "questScoreEnough"))
                && field(v, "questNpcUUID") instanceof String s && !s.isEmpty();
    }

    public static boolean away(UUID player) { return TRIPS.containsKey(player); }

    private static double completed(ServerPlayer p) {
        Object v = vars(p);
        Object d = v == null ? null : field(v, "questsCompleted");
        return d instanceof Double x ? x : -1;
    }

    // ---------------------------------------------------------------- the errand

    /** The hand-off in front of the player: he takes the report and runs. */
    static Errands.Errand pickup(ServerPlayer p) {
        Object v = vars(p);
        String npc = (String) field(v, "questNpcUUID");
        String name = field(v, "questNpcName") instanceof String n && !n.isEmpty() ? n : "the villager";
        double x = (Double) field(v, "npcX"), z = (Double) field(v, "npcZ");
        return new Errands.Errand()
                .say(Errands.bramble("I'll take that to " + name + ". Back in a bit!"))
                .then(() -> {
                    long now = p.server.overworld().getGameTime();
                    TRIPS.put(p.getUUID(), new Trip(p.getUUID(), npc, name, x, z, now + AWAY_TICKS));
                    BuddiesMod.LOG.info("Bramble is taking {}'s quest to {} at {}, {}", p.getGameProfile().getName(), name, (int) x, (int) z);
                });
    }

    static void tick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        Iterator<Trip> it = TRIPS.values().iterator();
        while (it.hasNext()) {
            Trip t = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(t.player);
            if (p == null) { it.remove(); continue; }
            if (!t.loaded && now >= t.back) {
                // wake the villager's corner of the world a little before Bramble gets back
                server.overworld().setChunkForced(t.cx(), t.cz(), true);
                t.loaded = true;
                Errands.queue(p, new Errands.Errand().due(now + 40).then(() -> turnIn(p, t)));
            }
        }
    }

    static void cancel(UUID player) {
        Trip t = TRIPS.remove(player);
        if (t != null && t.loaded) {
            var s = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (s != null) s.overworld().setChunkForced(t.cx(), t.cz(), false);
        }
    }

    // ---------------------------------------------------------------- talking to the villager from afar

    private static ServerLevel catchLevel;
    private static Vec3 catchAt;
    private static List<ItemStack> caughtItems;
    private static int caughtXp;

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent e) {
        if (catchLevel == null || e.getLevel() != catchLevel) return;
        Entity en = e.getEntity();
        if (en.position().distanceToSqr(catchAt) > 16 * 16) return;
        if (en instanceof ItemEntity ie) { caughtItems.add(ie.getItem().copy()); e.setCanceled(true); }
        else if (en instanceof ExperienceOrb orb) { caughtXp += orb.getValue(); e.setCanceled(true); }
    }

    private static void turnIn(ServerPlayer p, Trip t) {
        TRIPS.remove(t.player);
        ServerLevel level = p.server.overworld();
        try {
            Entity npc = null;
            try { npc = level.getEntity(UUID.fromString(t.npcUuid)); } catch (IllegalArgumentException ignored) {}
            if (npc == null) {
                for (Entity e : level.getEntities((Entity) null, new AABB(t.x - 48, level.getMinBuildHeight(), t.z - 48, t.x + 48, level.getMaxBuildHeight(), t.z + 48),
                        e -> e.getStringUUID().equals(t.npcUuid))) { npc = e; break; }
            }
            if (!(npc instanceof Mob mob) || !npc.isAlive()) {
                p.displayClientMessage(Errands.bramble("I looked everywhere, but I couldn't find " + t.npcName + ". You'll have to hand it in yourself."), false);
                return;
            }
            double before = completed(p);
            catchLevel = level; catchAt = npc.position(); caughtItems = new ArrayList<>(); caughtXp = 0;
            try { mob.interact(p, InteractionHand.MAIN_HAND); }
            finally { catchLevel = null; }
            boolean done = completed(p) > before || !ready(p) && completed(p) >= before && caughtItems.size() + caughtXp > 0;
            for (ItemStack s : caughtItems) if (!p.getInventory().add(s) && !s.isEmpty()) p.drop(s, false);
            if (caughtXp > 0) ExperienceOrb.award(level, p.position(), caughtXp);
            if (done) p.displayClientMessage(Errands.bramble(t.npcName + " says thank you. Here's what they sent back."), false);
            else p.displayClientMessage(Errands.bramble(t.npcName + " says it isn't finished yet."), false);
            BuddiesMod.LOG.info("Bramble turned in {}'s quest to {}: {} ({} items, {} xp)", p.getGameProfile().getName(), t.npcName, done ? "done" : "not done", caughtItems.size(), caughtXp);
        } catch (Throwable ex) {
            BuddiesMod.LOG.error("Bramble couldn't turn in a quest for {}", p.getGameProfile().getName(), ex);
            p.displayClientMessage(Component.literal("Something went wrong turning in your quest; hand it in yourself this time."), false);
        } finally {
            level.setChunkForced(t.cx(), t.cz(), false);
        }
    }

    public QuestRelay() {}
}
