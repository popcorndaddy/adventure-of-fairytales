package com.aof.industry.pouch;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

/** The Parts Pouches a player carries, for the anvil and the Assembler to take parts from (owner, 29 Dec). */
public final class Pouches {
    private Pouches() {}
    /** Plain parts (no tags of their own) in every pouch carried. */
    public static Map<Item, Long> stock(Player p) {
        Map<Item, Long> m = new HashMap<>();
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof PartsPouchItem) {
            var h = PouchMenu.open(s);
            for (int i = 0; i < h.getSlots(); i++) { ItemStack x = h.getStackInSlot(i); if (!x.isEmpty() && !x.hasTag()) m.merge(x.getItem(), (long) x.getCount(), Long::sum); }
        }
        return m;
    }
    /** Takes up to {@code n} of the first part that fits. */
    public static ItemStack take(Player p, Predicate<ItemStack> what, int n) {
        ItemStack out = ItemStack.EMPTY;
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof PartsPouchItem) {
            var h = PouchMenu.open(s);
            for (int i = 0; i < h.getSlots() && out.getCount() < n; i++) {
                ItemStack x = h.getStackInSlot(i);
                if (x.isEmpty() || (out.isEmpty() ? !what.test(x) : !ItemStack.isSameItemSameTags(out, x))) continue;
                ItemStack got = h.extractItem(i, n - out.getCount(), false);
                if (out.isEmpty()) out = got; else out.grow(got.getCount());
            }
        }
        return out;
    }
}
