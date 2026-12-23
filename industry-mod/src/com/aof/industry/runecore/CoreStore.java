package com.aof.industry.runecore;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the Core holds and reaches, as one store (owner, 22 Dec: "it is ALL your inventory in one single location ... just like
 * AE2 except without storage drives"): the gems on its four pylons, and the containers in range that haven't emptied into it yet.
 * Putting away goes first into a chest in range whose Item Filter names it (walkthrough, 23 Dec: the Core sorts into labelled chests),
 * then the gems; if they're full, into a container in range that already holds that kind (never one labelled for other things).
 * Taking out takes from the containers first (they're emptying into the Core anyway), then the gems.
 */
public final class CoreStore {
    public record Kind(ItemStack key, long count) {}
    private final List<CorePylonBlockEntity> pylons; private final List<IItemHandler> joined;
    /** The Item Filter on each joined container, or null (same order as joined). */
    private final List<com.aof.industry.filter.ItemFilter> labels;
    public CoreStore(List<CorePylonBlockEntity> pylons, List<IItemHandler> joined) { this(pylons, joined, null); }
    public CoreStore(List<CorePylonBlockEntity> pylons, List<IItemHandler> joined, List<com.aof.industry.filter.ItemFilter> labels) {
        this.pylons = pylons; this.joined = joined; this.labels = labels;
    }
    private com.aof.industry.filter.ItemFilter label(int i) { return labels == null || i >= labels.size() ? null : labels.get(i); }

    private List<CoreRules.Ledger<ItemStack>> ledgers(List<CorePylonBlockEntity> withGems) {
        List<CoreRules.Ledger<ItemStack>> out = new ArrayList<>();
        for (CorePylonBlockEntity p : pylons) if (p.gem().getItem() instanceof GemItem) { out.add(GemItem.ledger(p.gem())); withGems.add(p); }
        return out;
    }
    private static void save(List<CorePylonBlockEntity> ps, List<CoreRules.Ledger<ItemStack>> ls) {
        for (int i = 0; i < ps.size(); i++) { GemItem.save(ps.get(i).gem(), ls.get(i)); ps.get(i).gemChanged(); }
    }

    /** How many the gems can take of this stack. */
    public long gemRoom(ItemStack s) {
        List<CorePylonBlockEntity> ps = new ArrayList<>(); var ls = ledgers(ps);
        return CoreRules.insertAll(ls, s.copyWithCount(1), s.getCount(), true);
    }
    /** Puts a stack away; returns what didn't fit anywhere. */
    public ItemStack insert(ItemStack s, boolean simulate) {
        if (s.isEmpty()) return s;
        if (!simulate) kinds = null;
        for (int k = 0; k < joined.size() && !s.isEmpty(); k++) {                 // a chest labelled for it comes first
            var f = label(k);
            if (f != null && f.names(s)) s = net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(joined.get(k), s, simulate);
        }
        if (s.isEmpty()) return s;
        List<CorePylonBlockEntity> ps = new ArrayList<>(); var ls = ledgers(ps);
        long in = CoreRules.insertAll(ls, s.copyWithCount(1), s.getCount(), simulate);
        if (!simulate && in > 0) save(ps, ls);
        ItemStack rest = s.copyWithCount((int) (s.getCount() - in));
        for (int k = 0; k < joined.size() && !rest.isEmpty(); k++) {
            var f = label(k); if (f != null && !f.allows(rest)) continue;
            IItemHandler h = joined.get(k);
            for (int i = 0; i < h.getSlots() && !rest.isEmpty(); i++) if (ItemStack.isSameItemSameTags(h.getStackInSlot(i), rest)) rest = h.insertItem(i, rest, simulate);
        }
        return rest;
    }
    /** Takes up to {@code n} of the kind {@code key}; returns what came out. */
    public ItemStack extract(ItemStack key, int n, boolean simulate) {
        if (key.isEmpty() || n <= 0) return ItemStack.EMPTY;
        int got = 0;
        for (IItemHandler h : joined) for (int i = 0; i < h.getSlots() && got < n; i++)
            if (ItemStack.isSameItemSameTags(h.getStackInSlot(i), key)) got += h.extractItem(i, n - got, simulate).getCount();
        if (got < n) {
            List<CorePylonBlockEntity> ps = new ArrayList<>(); var ls = ledgers(ps);
            long out = CoreRules.extractAll(ls, key.copyWithCount(1), n - got, simulate);
            if (!simulate && out > 0) save(ps, ls);
            got += (int) out;
        }
        if (!simulate && got > 0) kinds = null;
        return got == 0 ? ItemStack.EMPTY : key.copyWithCount(got);
    }
    /** Every kind, with its full count, gems and containers together (for the screen and for pipes). */
    private List<Kind> kinds;                                    // worked out once until something goes in or out
    public List<Kind> kinds() {
        if (kinds == null) kinds = count();
        return kinds;
    }
    private List<Kind> count() {
        List<ItemStack> keys = new ArrayList<>(); List<Long> counts = new ArrayList<>();
        java.util.function.BiConsumer<ItemStack, Long> add = (k, c) -> {
            for (int i = 0; i < keys.size(); i++) if (ItemStack.isSameItemSameTags(keys.get(i), k)) { counts.set(i, counts.get(i) + c); return; }
            keys.add(k.copyWithCount(1)); counts.add(c);
        };
        for (CorePylonBlockEntity p : pylons) if (p.gem().getItem() instanceof GemItem) for (var e : GemItem.ledger(p.gem()).entries()) add.accept(e.key(), e.count());
        for (IItemHandler h : joined) for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); if (!s.isEmpty()) add.accept(s, (long) s.getCount()); }
        List<Kind> out = new ArrayList<>(); for (int i = 0; i < keys.size(); i++) out.add(new Kind(keys.get(i), counts.get(i)));
        return out;
    }
    /** The gems' own totals: what they hold, what they can hold, kinds used and kinds available. */
    public long[] gemTotals() {
        long held = 0, cap = 0, kinds = 0, maxKinds = 0;
        for (CorePylonBlockEntity p : pylons) if (p.gem().getItem() instanceof GemItem g) {
            held += GemItem.total(p.gem()); cap += g.capacity(); kinds += GemItem.kinds(p.gem()); maxKinds += CoreRules.KINDS;
        }
        return new long[]{held, cap, kinds, maxKinds};
    }

    /** The store as a Forge item handler, for hoppers, pipes and other mods: one slot per kind plus an empty one to put new kinds in. */
    public IItemHandler handler() {
        List<Kind> ks = kinds();
        return new IItemHandler() {
            @Override public int getSlots() { return ks.size() + 1; }
            @Override public ItemStack getStackInSlot(int i) {
                if (i >= ks.size()) return ItemStack.EMPTY;
                Kind k = ks.get(i); return k.key().copyWithCount((int) Math.min(k.count(), k.key().getMaxStackSize()));
            }
            @Override public ItemStack insertItem(int i, ItemStack s, boolean sim) { return insert(s, sim); }
            @Override public ItemStack extractItem(int i, int n, boolean sim) {
                if (i >= ks.size()) return ItemStack.EMPTY;
                ItemStack key = ks.get(i).key(); return extract(key, Math.min(n, key.getMaxStackSize()), sim);
            }
            @Override public int getSlotLimit(int i) { return 64; }
            @Override public boolean isItemValid(int i, ItemStack s) { return true; }
        };
    }
}
