package com.aof.buddies.leafy;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;
import net.p3pp3rf1y.sophisticatedbackpacks.api.CapabilityBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;

import java.util.Set;
import java.util.UUID;

/**
 * Everything that touches Sophisticated Backpacks. Only loaded when that mod is installed.
 *
 * The traveler's backpack opens through Sophisticated Backpacks' own screen: we register an extra "inventory
 * handler" whose one slot is the backpack of the traveler named by the identifier (his UUID), and open a normal
 * item-backpack context on it. It lists no slots of its own, so the player's backpack features never see it.
 */
public final class LeafyBackpacks {
    public static final String HANDLER = "aof_buddies_leafy";

    private LeafyBackpacks() {}

    public static void register() {
        for (String f : new String[]{"serverProvider", "clientProvider"}) {
            try {
                var field = PlayerInventoryProvider.class.getDeclaredField(f);
                field.setAccessible(true);
                PlayerInventoryProvider prov = (PlayerInventoryProvider) field.get(null);
                if (prov == null) continue;
                prov.addPlayerInventoryHandler(HANDLER, p -> Set.of(), (p, id) -> 1, LeafyBackpacks::stackFor, false, false, false, false);
            } catch (ReflectiveOperationException e) {
                com.aof.buddies.BuddiesMod.LOG.error("Couldn't hook the Leafy Traveler into Sophisticated Backpacks", e);
            }
        }
    }

    private static ItemStack stackFor(Player p, String id, int slot) {
        LeafyTravelerEntity l = find(p, id);
        return l == null ? ItemStack.EMPTY : l.getBackpack();
    }

    private static LeafyTravelerEntity find(Player p, String id) {
        UUID uuid;
        try { uuid = UUID.fromString(id); } catch (IllegalArgumentException e) { return null; }
        for (LeafyTravelerEntity l : LeafyTravelerEntity.near(p.level(), p.getBoundingBox().inflate(24)))
            if (l.getUUID().equals(uuid)) return l;
        return null;
    }

    private static boolean tickFailed;

    /**
     * Runs the backpack's upgrades (jukebox, tanks, magnet, smelting and the rest) every tick, the same way
     * Sophisticated Backpacks does for a backpack in a player's inventory: tick on the server, clientTick on clients.
     */
    public static void tickUpgrades(LeafyTravelerEntity leafy) {
        if (tickFailed) return;
        ItemStack stack = leafy.getBackpack();
        if (stack.isEmpty()) return;
        boolean client = leafy.level().isClientSide;
        try {
            stack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance()).ifPresent(w ->
                    w.getUpgradeHandler().getWrappersThatImplement(net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade.class).forEach(u -> {
                        if (client) u.clientTick(leafy, leafy.level(), leafy.blockPosition());
                        else u.tick(leafy, leafy.level(), leafy.blockPosition());
                    }));
        } catch (RuntimeException e) {
            tickFailed = true;   // one bad upgrade shouldn't crash the world; log it once and stop ticking
            com.aof.buddies.BuddiesMod.LOG.error("A backpack upgrade failed while a Leafy Traveler carried it; upgrades on travelers are paused", e);
        }
    }

    public static boolean isBackpack(ItemStack s) { return s.getItem() instanceof BackpackItem; }

    public static void open(ServerPlayer sp, LeafyTravelerEntity leafy) {
        BackpackContext ctx = new BackpackContext.Item(HANDLER, leafy.getUUID().toString(), 0) {
            @Override public boolean canInteractWith(Player player) {
                Entity e = find(player, identifier);
                return e != null && e.isAlive() && player.distanceToSqr(e) < 8 * 8;
            }
        };
        NetworkHooks.openScreen(sp, new SimpleMenuProvider((w, inv, pl) -> new BackpackContainer(w, pl, ctx),
                leafy.getBackpack().getHoverName()), buf -> ctx.toBuffer(buf, sp));
    }

    static IItemHandler inventory(ItemStack backpack) {
        return backpack.getCapability(CapabilityBackpackWrapper.getCapabilityInstance()).map(w -> (IItemHandler) w.getInventoryHandler()).orElse(null);
    }

    /** Pours a backpack's contents (not its upgrades) into a target; returns how many stacks moved. */
    public static int pourInto(ItemStack backpack, IItemHandler target) {
        IItemHandler bp = inventory(backpack);
        if (bp == null) return 0;
        int moved = 0;
        for (int i = 0; i < bp.getSlots(); i++) {
            ItemStack s = bp.extractItem(i, Integer.MAX_VALUE, true);
            if (s.isEmpty()) continue;
            int fits = s.getCount() - ItemHandlerHelper.insertItemStacked(target, s, true).getCount();
            if (fits <= 0) continue;
            ItemHandlerHelper.insertItemStacked(target, bp.extractItem(i, fits, false), false);
            moved++;
        }
        return moved;
    }

    /** True if the chest already holds at least one kind of item that's in the backpack and has room for it. */
    static boolean hasMatching(ItemStack backpack, IItemHandler chest) {
        IItemHandler bp = inventory(backpack);
        if (bp == null) return false;
        for (int i = 0; i < bp.getSlots(); i++) {
            ItemStack s = bp.getStackInSlot(i);
            if (!s.isEmpty() && contains(chest, s) && ItemHandlerHelper.insertItemStacked(chest, s.copyWithCount(1), true).isEmpty()) return true;
        }
        return false;
    }

    /** Moves one backpack stack (or as much of it as fits) into a chest that already holds that item. */
    static boolean moveOneMatching(ItemStack backpack, IItemHandler chest) {
        IItemHandler bp = inventory(backpack);
        if (bp == null) return false;
        for (int i = 0; i < bp.getSlots(); i++) {
            ItemStack s = bp.getStackInSlot(i);
            if (s.isEmpty() || !contains(chest, s)) continue;
            ItemStack out = bp.extractItem(i, Math.min(s.getCount(), s.getMaxStackSize()), true);
            if (out.isEmpty()) continue;
            int fits = out.getCount() - ItemHandlerHelper.insertItemStacked(chest, out, true).getCount();
            if (fits <= 0) continue;
            ItemStack real = bp.extractItem(i, fits, false);
            ItemStack left = ItemHandlerHelper.insertItemStacked(chest, real, false);
            if (!left.isEmpty()) bp.insertItem(i, left, false);
            return true;
        }
        return false;
    }

    private static boolean contains(IItemHandler h, ItemStack s) {
        for (int i = 0; i < h.getSlots(); i++)
            if (ItemHandlerHelper.canItemStacksStack(h.getStackInSlot(i), s)) return true;
        return false;
    }
}
