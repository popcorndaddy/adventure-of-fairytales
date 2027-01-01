package com.aof.industry.mail;

import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * The post: where everyone's Mailbox is, and the letters on their way. A letter goes to the Mailbox of whoever it's addressed to; someone
 * without one has it brought to them by Bramble (AOF: Buddies and Bosses), or is given it when Buddies isn't there.
 */
public final class PostOffice extends SavedData {
    private record Parcel(String to, ItemStack letter, long due) {}
    private record Box(UUID owner, GlobalPos at) {}
    private final Map<String, Box> boxes = new HashMap<>(); private final List<Parcel> post = new ArrayList<>();
    public static PostOffice of(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(PostOffice::load, PostOffice::new, "aof_industry_post"); }
    private static String key(String n) { return n.trim().toLowerCase(Locale.ROOT); }

    /** Someone's Mailbox; the last one they put up is the one their post goes to. */
    public void register(String name, UUID owner, GlobalPos at) { boxes.put(key(name), new Box(owner, at)); setDirty(); }
    public void forget(GlobalPos at) { if (boxes.values().removeIf(b -> b.at.equals(at))) setDirty(); }
    public boolean has(String name) { return boxes.containsKey(key(name)); }
    public void send(MinecraftServer s, ItemStack letter) { send(s, letter, ServerConfig.POST_SECONDS.get()); }
    public void send(MinecraftServer s, ItemStack letter, int seconds) { post.add(new Parcel(LetterItem.get(letter, "To"), letter.copyWithCount(1), s.overworld().getGameTime() + seconds * 20L)); setDirty(); }
    /** The letters that have got to this Mailbox. */
    List<ItemStack> arrived(MinecraftServer s, GlobalPos at, int room) {
        List<ItemStack> out = new ArrayList<>(); long now = s.overworld().getGameTime();
        for (var i = post.iterator(); i.hasNext() && out.size() < room; ) { Parcel p = i.next(); Box b = boxes.get(key(p.to)); if (p.due <= now && b != null && b.at.equals(at)) { out.add(p.letter); i.remove(); } }
        if (!out.isEmpty()) setDirty(); return out;
    }
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 40 != 11) return; MinecraftServer s = e.getServer(); PostOffice o = of(s); if (o.post.isEmpty()) return; long now = s.overworld().getGameTime();
        for (var i = o.post.iterator(); i.hasNext(); ) {
            Parcel p = i.next(); if (p.due > now || o.has(p.to)) continue; ServerPlayer who = s.getPlayerList().getPlayerByName(p.to.trim()); if (who == null) continue;
            i.remove(); o.setDirty(); Component from = Component.translatable("message.aof_industry.post.hand", LetterItem.get(p.letter, "From"));
            if (!Bramble.carry(who, p.letter, from)) { net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(who, p.letter); who.displayClientMessage(from, false); }
        }
    }
    /** Buddies' courier, when it's there. */
    private static final class Bramble {
        static boolean carry(ServerPlayer p, ItemStack letter, Component say) {
            if (!net.minecraftforge.fml.ModList.get().isLoaded("aof_buddies")) return false;
            try {
                Class<?> errands = Class.forName("com.aof.buddies.courier.Errands"), errand = Class.forName("com.aof.buddies.courier.Errands$Errand"); Object e = errand.getConstructor().newInstance();
                errand.getMethod("give", ItemStack.class).invoke(e, letter); errand.getMethod("say", Component.class).invoke(e, say); errands.getMethod("queue", ServerPlayer.class, errand).invoke(null, p, e); return true;
            } catch (ReflectiveOperationException | LinkageError x) { com.mojang.logging.LogUtils.getLogger().warn("AOF Industry: couldn't hand a letter to Bramble, giving it straight to {}", p.getGameProfile().getName(), x); return false; }
        }
    }
    @Override public CompoundTag save(CompoundTag t) {
        ListTag b = new ListTag(), l = new ListTag();
        boxes.forEach((n, x) -> { CompoundTag c = new CompoundTag(); c.putString("Name", n); c.putUUID("Owner", x.owner); GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, x.at).result().ifPresent(v -> c.put("At", v)); b.add(c); });
        for (Parcel p : post) { CompoundTag c = new CompoundTag(); c.putString("To", p.to); c.put("Letter", p.letter.save(new CompoundTag())); c.putLong("Due", p.due); l.add(c); }
        t.put("Boxes", b); t.put("Post", l); return t;
    }
    private static PostOffice load(CompoundTag t) {
        PostOffice o = new PostOffice();
        for (var x : t.getList("Boxes", 10)) { CompoundTag c = (CompoundTag) x; GlobalPos.CODEC.parse(NbtOps.INSTANCE, c.get("At")).result().ifPresent(g -> o.boxes.put(c.getString("Name"), new Box(c.getUUID("Owner"), g))); }
        for (var x : t.getList("Post", 10)) { CompoundTag c = (CompoundTag) x; o.post.add(new Parcel(c.getString("To"), ItemStack.of(c.getCompound("Letter")), c.getLong("Due"))); }
        return o;
    }
}
