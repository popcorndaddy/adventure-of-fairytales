package com.aof.buddies.compat.iaf;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonEgg;
import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.EntityLightningDragon;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Gives Ice and Fire dragons their rare skins on the server (owner, 26 Dec 2026): about 1 wild dragon in 10, and a
 * skinned parent's egg hatches with that skin half the time. The skin lives in the dragon's saved data and is sent to
 * players who can see it. Only loaded when Ice and Fire is installed.
 */
public final class IafSkins {
    private IafSkins() {}

    public static void init() {
        IafSkinNet.init();
        MinecraftForge.EVENT_BUS.addListener(IafSkins::joined);
        MinecraftForge.EVENT_BUS.addListener(IafSkins::seen);
    }

    public static String folder(Entity e) {
        if (e instanceof com.aof.buddies.compat.iaf.dragon.NewDragon n) return n.textureFolder();
        return e instanceof EntityFireDragon ? "firedragon" : e instanceof EntityIceDragon ? "icedragon" : e instanceof EntityLightningDragon ? "lightningdragon" : null;
    }
    public static String skin(Entity e) { String s = e.getPersistentData().getString(DragonSkins.TAG); return s.isEmpty() ? null : s; }
    public static void setSkin(Entity e, String id) {
        if (id == null) e.getPersistentData().remove(DragonSkins.TAG); else e.getPersistentData().putString(DragonSkins.TAG, id);
        if (!e.level().isClientSide) IafSkinNet.sendTracking(e, id);
    }

    /** A dragon arrives in the world: if its skin was never decided, decide it now (from an egg it hatched from, or by chance if wild). */
    private static void joined(EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !(e.getEntity() instanceof EntityDragonBase d)) return;
        CompoundTag t = d.getPersistentData();
        if (t.getBoolean(DragonSkins.ROLLED)) return;
        t.putBoolean(DragonSkins.ROLLED, true);
        String folder = folder(d);
        if (folder == null || !IafConfig.on()) return;
        String fromEgg = Eggs.get(l).take(d.blockPosition());
        if (fromEgg != null) {
            if (l.random.nextDouble() < IafConfig.get(IafConfig.INHERIT)) setSkin(d, fromEgg);
            return;
        }
        if (d.getOwnerUUID() != null) return;                                            // tamed or hatched dragons keep their colour
        if (l.random.nextDouble() >= IafConfig.get(IafConfig.RARE)) return;
        List<DragonSkins.Skin> choices = DragonSkins.forFolder(folder);
        if (!choices.isEmpty()) setSkin(d, choices.get(l.random.nextInt(choices.size())).id());
    }

    private static void seen(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof EntityDragonBase d && e.getEntity() instanceof ServerPlayer p) {
            String s = skin(d);
            if (s != null) IafSkinNet.sendTo(p, d, s);
        }
    }

    // ---- eggs ----
    /** A new egg from breeding: it carries a skinned parent's skin (if both have one, either). */
    public static void eggLaid(EntityDragonEgg egg, Entity a, Entity b) {
        String sa = skin(a), sb = b == null ? null : skin(b);
        String s = sa != null && sb != null ? (egg.getRandom().nextBoolean() ? sa : sb) : sa != null ? sa : sb;
        if (s != null) egg.getPersistentData().putString(DragonSkins.TAG, s);
    }
    /** An egg about to hatch (or freeze into an egg block): remember its skin where it sits, for the dragon that comes out. */
    public static void eggWaiting(EntityDragonEgg egg) {
        String s = skin(egg);
        if (s != null && egg.level() instanceof ServerLevel l) Eggs.get(l).put(egg.blockPosition(), s);
    }

    /** Skins waiting in eggs, by where the egg sits (eggs frozen into blocks hatch later, from the block). */
    static final class Eggs extends SavedData {
        private final Map<Long, String> at = new HashMap<>();
        static Eggs get(ServerLevel l) { return l.getDataStorage().computeIfAbsent(Eggs::load, Eggs::new, "aof_dragon_egg_skins"); }
        static Eggs load(CompoundTag t) { Eggs e = new Eggs(); for (String k : t.getAllKeys()) e.at.put(Long.parseLong(k), t.getString(k)); return e; }
        @Override public CompoundTag save(CompoundTag t) { at.forEach((k, v) -> t.putString(Long.toString(k), v)); return t; }
        void put(BlockPos p, String s) { if (!s.equals(at.put(p.asLong(), s))) setDirty(); }
        String take(BlockPos p) {
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -2, -2), p.offset(2, 2, 2))) {
                String s = at.remove(q.asLong());
                if (s != null) { setDirty(); return s; }
            }
            return null;
        }
    }
}
