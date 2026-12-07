package com.aof.buddies.courier;

import com.aof.buddies.BuddiesMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Bramble's errands besides the story pages: quest reports for Realm RPG's villagers, and thank-you letters from
 * villages. Each player has a queue; the head of it is sent with a courier when it's due and nobody is already on
 * the way. On the hand-off the errand's items and message are given.
 */
public final class Errands {
    public static final String PREFIX = "errand:";
    private static final Map<UUID, Deque<Errand>> QUEUES = new HashMap<>();
    private static final Map<Integer, Errand> BY_ID = new HashMap<>();
    private static int nextId = 1;

    /** Something Bramble carries. {@code onHandoff} runs when it changes hands (after the items are given). */
    public static final class Errand {
        final int id = nextId++;
        long dueTick, retryTick;
        final List<ItemStack> items = new ArrayList<>();
        int xp;
        Component message;
        Runnable onHandoff;
        public Errand due(long t) { this.dueTick = t; return this; }
        public Errand give(ItemStack s) { if (!s.isEmpty()) items.add(s); return this; }
        public Errand xp(int n) { this.xp += n; return this; }
        public Errand say(Component c) { this.message = c; return this; }
        public Errand then(Runnable r) { this.onHandoff = r; return this; }
    }

    public static void queue(ServerPlayer p, Errand e) {
        QUEUES.computeIfAbsent(p.getUUID(), u -> new ArrayDeque<>()).add(e);
        BY_ID.put(e.id, e);
    }

    public static boolean hasQueued(Player p) {
        Deque<Errand> q = QUEUES.get(p.getUUID());
        return q != null && !q.isEmpty();
    }

    /** Send the next due errand now if Bramble is free. Returns true if he was sent. */
    static boolean sendNext(ServerPlayer p, boolean ignoreRetry) {
        Deque<Errand> q = QUEUES.get(p.getUUID());
        if (q == null || q.isEmpty()) return false;
        long now = p.server.overworld().getGameTime();
        Errand e = q.peek();
        if (e.dueTick > now || (!ignoreRetry && e.retryTick > now)) return false;
        if (Couriers.onTheWay(p) || p.isSpectator() || p.isSleeping()) return false;
        e.retryTick = now + 20 * 25;              // if he's scared off, try again in a while
        return Couriers.dispatch(p, PREFIX + e.id);
    }

    static void handedOver(Player p, String letter) {
        int id;
        try { id = Integer.parseInt(letter.substring(PREFIX.length())); } catch (NumberFormatException ex) { return; }
        Errand e = BY_ID.remove(id);
        if (e == null) return;
        Deque<Errand> q = QUEUES.get(p.getUUID());
        if (q != null) q.remove(e);
        deliver(p, e);
    }

    private static void deliver(Player p, Errand e) {
        for (ItemStack s : e.items) {
            ItemStack c = s.copy();
            if (!p.getInventory().add(c) && !c.isEmpty()) p.drop(c, false);
        }
        if (e.xp > 0 && p.level() instanceof net.minecraft.server.level.ServerLevel sl)
            ExperienceOrb.award(sl, p.position(), e.xp);
        if (e.message != null) p.displayClientMessage(e.message, false);
        if (!e.items.isEmpty()) p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4f, 1.4f);
        if (e.onHandoff != null) e.onHandoff.run();
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 20 != 7) return;
        QuestRelay.tick(server);
        for (ServerPlayer p : server.getPlayerList().getPlayers()) sendNext(p, false);
    }

    /** Leaving with errands still waiting: hand everything over directly, so nothing is lost. */
    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent ev) {
        Deque<Errand> q = QUEUES.remove(ev.getEntity().getUUID());
        if (q == null) return;
        for (Errand e : q) {
            BY_ID.remove(e.id);
            if (e.onHandoff == null || !e.items.isEmpty() || e.xp > 0) deliver(ev.getEntity(), e);
        }
        QuestRelay.cancel(ev.getEntity().getUUID());
    }

    public static Component bramble(String text) {
        return Component.literal("Bramble: ").withStyle(ChatFormatting.GOLD).append(Component.literal(text).withStyle(ChatFormatting.GRAY));
    }

    public Errands() {}
}
