package com.aof.industry.compat;

import net.minecraft.world.level.block.entity.BlockEntity;

import java.lang.reflect.Method;
import java.util.UUID;

/** Ender Storage's chests: every chest with the same colours is the same box, and a locked one belongs to one player. */
public final class EnderChests {
    private EnderChests() {}
    private static Method frequency; private static java.lang.reflect.Field owner; private static boolean tried;
    private static Object code(BlockEntity be) {
        if (!be.getClass().getName().equals("codechicken.enderstorage.tile.TileEnderChest")) return null;
        try {
            if (!tried) { tried = true; frequency = be.getClass().getMethod("getFrequency"); owner = frequency.getReturnType().getField("owner"); }
            return frequency == null ? null : frequency.invoke(be);
        } catch (ReflectiveOperationException e) { com.mojang.logging.LogUtils.getLogger().warn("AOF Industry: couldn't read Ender Storage's colours", e); return null; }
    }
    /** The colours on an ender chest (its owner's with them), or null for anything else. */
    public static String colours(BlockEntity be) { Object c = code(be); return c == null ? null : c + "/" + owner(be); }
    /** Who a locked ender chest belongs to; null for a public one and for anything else. */
    public static UUID owner(BlockEntity be) { Object c = code(be); try { return c == null ? null : (UUID) owner.get(c); } catch (ReflectiveOperationException e) { return null; } }

    /** Who put up a Rune Core or Bin Controller, so it can open that player's own locked chests. */
    public static void placed(net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof net.minecraft.world.entity.player.Player p)) return; BlockEntity be = e.getLevel().getBlockEntity(e.getPos());
        if (be instanceof com.aof.industry.runecore.RuneCoreBlockEntity || be instanceof com.aof.industry.bin.BinControllerBlockEntity) { be.getPersistentData().putUUID("aof_owner", p.getUUID()); be.setChanged(); }
    }
    /** Whether a Core or controller may use this container: not someone else's locked ender chest, nor a second chest of colours it already has. */
    public static boolean usable(BlockEntity box, BlockEntity by, java.util.Set<String> had) {
        String c = box == null ? null : colours(box); if (c == null) return true; UUID o = owner(box);
        if (o != null && !(by.getPersistentData().hasUUID("aof_owner") && by.getPersistentData().getUUID("aof_owner").equals(o))) return false;
        return had.add(c);
    }
}
