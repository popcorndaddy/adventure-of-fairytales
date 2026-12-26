package com.aof.mysticalbees.sets;

import com.aof.mysticalbees.net.MBNetwork;
import com.aof.mysticalbees.net.MeterSync;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;

/** Charge, Souls, Heat, Frost and Bloom on the player: kept through logout and dimension changes, cleared on death, synced to the owner. */
public final class Meters {
    private static final String KEY = "mysticalbees_meters";

    private static CompoundTag tag(Player p) { return p.getPersistentData().getCompound(KEY); }
    private static void put(ServerPlayer p, String k, int v) {
        CompoundTag t = tag(p); t.putInt(k, v); p.getPersistentData().put(KEY, t); sync(p);
    }

    public static int charge(Player p) { return tag(p).getInt("charge"); }
    public static int souls(Player p) { return tag(p).getInt("souls"); }
    public static int heat(Player p) { return tag(p).getInt("heat"); }
    public static int frost(Player p) { return tag(p).getInt("frost"); }
    public static int bloom(Player p) { return tag(p).getInt("bloom"); }

    public static void addCharge(ServerPlayer p, int gain) {
        int now = charge(p), next = MeterRules.add(now, gain, MeterRules.CHARGE_MAX);
        if (next != now) put(p, "charge", next);
    }
    public static boolean spendCharge(ServerPlayer p, int cost) {
        int now = charge(p);
        if (!MeterRules.canSpend(now, cost)) return false;
        put(p, "charge", now - cost); return true;
    }
    public static void addSouls(ServerPlayer p, int gain) {
        int now = souls(p), next = MeterRules.add(now, gain, MeterRules.SOULS_MAX);
        if (next != now) put(p, "souls", next);
    }
    public static boolean spendSouls(ServerPlayer p, int cost) {
        int now = souls(p);
        if (!MeterRules.canSpend(now, cost)) return false;
        put(p, "souls", now - cost); return true;
    }

    public static void addHeat(ServerPlayer p, int gain) {
        int now = heat(p), next = com.aof.mysticalbees.ember.EmberRules.add(now, gain);
        if (next != now) put(p, "heat", next);
    }
    public static void setHeat(ServerPlayer p, int v) {
        int next = com.aof.mysticalbees.ember.EmberRules.add(0, v);
        if (next != heat(p)) put(p, "heat", next);
    }
    public static boolean spendHeat(ServerPlayer p, int cost) {
        int now = heat(p);
        if (!MeterRules.canSpend(now, cost)) return false;
        put(p, "heat", now - cost); return true;
    }

    public static void addFrost(ServerPlayer p, int gain) {
        int now = frost(p), next = com.aof.mysticalbees.frost.FrostRules.add(now, gain);
        if (next != now) put(p, "frost", next);
    }
    public static void setFrost(ServerPlayer p, int v) {
        int next = com.aof.mysticalbees.frost.FrostRules.add(0, v);
        if (next != frost(p)) put(p, "frost", next);
    }
    public static boolean spendFrost(ServerPlayer p, int cost) {
        int now = frost(p);
        if (!MeterRules.canSpend(now, cost)) return false;
        put(p, "frost", now - cost); return true;
    }

    public static void addBloom(ServerPlayer p, int gain) {
        int now = bloom(p), next = com.aof.mysticalbees.verdant.VerdantRules.add(now, gain);
        if (next != now) put(p, "bloom", next);
    }
    public static void setBloom(ServerPlayer p, int v) {
        int next = com.aof.mysticalbees.verdant.VerdantRules.add(0, v);
        if (next != bloom(p)) put(p, "bloom", next);
    }
    public static boolean spendBloom(ServerPlayer p, int cost) {
        int now = bloom(p);
        if (!MeterRules.canSpend(now, cost)) return false;
        put(p, "bloom", now - cost); return true;
    }

    public static void sync(ServerPlayer p) {
        if (MBNetwork.CHANNEL != null) MBNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new MeterSync(charge(p), souls(p), heat(p), frost(p), bloom(p)));
    }

    /** Leaving the End makes a new player object without a death: carry the meters over. A death starts them at zero. */
    @SubscribeEvent public static void onClone(PlayerEvent.Clone e) {
        if (e.isWasDeath()) return;
        e.getOriginal().reviveCaps();
        e.getEntity().getPersistentData().put(KEY, tag(e.getOriginal()).copy());
        e.getOriginal().invalidateCaps();
    }
    @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer sp) sync(sp); }
    @SubscribeEvent public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer sp) sync(sp); }
    @SubscribeEvent public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer sp) sync(sp); }

    private Meters() {}
}
