package com.aof.industry.crate;

import com.aof.industry.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/**
 * The crate screen's menu, Sophisticated Backpacks style: every inbox slot is a real slot (9 wide, or 12 wide for the
 * two big tiers), the unsure row below, the player's inventory, and the upgrade tab on the left. The screen grows to fit
 * and only scrolls when the window is too small; it moves the slots itself (layout), the server never needs to know.
 * Buttons: Sort (by the crate's mode, never touching the unsure row), the mode, Take out and Put in (Shift: all).
 */
public class CrateMenu extends AbstractContainerMenu {
    public static final int SORT = 0, MODE = 1, TAKE = 2, TAKE_ALL = 3, PUT = 4, PUT_ALL = 5;
    /** Layout, in screen pixels from the main panel's top-left. The upgrade tab hangs off the left edge. */
    public static final int GRID_X = 7, GRID_Y = 33, TAB_W = 58, TAB_SLOT_X = 19 - (TAB_W - 4), TAB_SLOT_Y = 39;

    public final CrateTier tier;
    public final int cols, totalRows;
    private final Container items;
    private final SortingCrateBlockEntity crate;      // null on the client
    private final DataSlot mode = DataSlot.standalone();
    private final int unsureStart, upgradeStart, playerStart;
    private final DataSlot depot = DataSlot.standalone();

    // ---- searching every touching crate at once (redesign v2, Ch 5) ----
    /** One kind of item across the depot: a single one of it, how many there are, and in how many crates. */
    public record Found(ItemStack item, int count, int crates) {}
    public static final int FOUND_STACK = 0, FOUND_HALF = 1, FOUND_TO_INVENTORY = 2, FOUND_PUT = 3;
    private boolean watching;
    private int tick;
    private List<Found> sent;

    /** Crates touching this one that share its room, itself included (1 when it stands alone). */
    public int depotSize() { return depot.get(); }

    private List<SortingCrateBlockEntity> crates() {
        List<SortingCrateBlockEntity> out = new ArrayList<>(); java.util.Set<Object> channels = new java.util.HashSet<>();
        if (crate != null && crate.getLevel() != null) for (SortingCrateBlockEntity c : Depot.network(crate.getLevel(), crate.getBlockPos()))
            if (c.channel() == null || channels.add(c.channel())) out.add(c);            // crates on one channel hold the same items
        return out;
    }
    /** Everything in the depot's inboxes, by kind. The unsure rows are Leafy's and stay out of it. */
    public List<Found> findAll() {
        Map<Key, Integer> count = new java.util.LinkedHashMap<>(), in = new HashMap<>(); Map<Key, ItemStack> one = new HashMap<>();
        for (SortingCrateBlockEntity c : crates()) {
            java.util.Set<Key> here = new java.util.HashSet<>(); var inbox = c.ownInbox();
            for (int i = 0; i < inbox.getSlots(); i++) {
                ItemStack s = inbox.getStackInSlot(i);
                if (s.isEmpty()) continue;
                Key k = new Key(s.getItem(), s.getTag());
                count.merge(k, s.getCount(), Integer::sum); one.putIfAbsent(k, s.copyWithCount(1));
                if (here.add(k)) in.merge(k, 1, Integer::sum);
            }
        }
        List<Found> out = new ArrayList<>();
        count.forEach((k, n) -> out.add(new Found(one.get(k), n, in.get(k))));
        return out;
    }
    public void watchDepot(boolean on) { watching = on; sent = null; tick = 0; }

    @Override public void broadcastChanges() {
        if (crate != null && tick++ % 10 == 0) {
            depot.set(crates().size());
            if (watching && viewer instanceof net.minecraft.server.level.ServerPlayer p) {
                List<Found> now = findAll();
                if (!same(now, sent)) { sent = now; com.aof.industry.Net.to(p, new com.aof.industry.Net.Items(containerId, now)); }
            }
        }
        super.broadcastChanges();
    }
    private static boolean same(List<Found> a, List<Found> b) {
        if (b == null || a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++)
            if (a.get(i).count != b.get(i).count || a.get(i).crates != b.get(i).crates || !ItemStack.isSameItemSameTags(a.get(i).item, b.get(i).item)) return false;
        return true;
    }

    /** A click on a found item: a stack or half of one onto the cursor, a stack into the inventory, or what's on the cursor
     *  into the crates. */
    public void takeFound(Player p, ItemStack kind, int how) {
        if (crate == null) return;
        ItemStack held = getCarried();
        if (how == FOUND_PUT) {
            for (SortingCrateBlockEntity c : crates()) if (!held.isEmpty()) held = ItemHandlerHelper.insertItemStacked(c.ownInbox(), held, false);
            setCarried(held);
        } else if (!kind.isEmpty() && (how == FOUND_TO_INVENTORY || held.isEmpty())) {
            int total = 0; for (Found f : findAll()) if (ItemStack.isSameItemSameTags(f.item, kind)) total = f.count;
            int want = Math.min(total, kind.getMaxStackSize()); if (how == FOUND_HALF) want = (want + 1) / 2;
            ItemStack got = pull(kind, want);
            if (how == FOUND_TO_INVENTORY) {
                p.getInventory().add(got);                                             // leaves what didn't fit in got
                for (SortingCrateBlockEntity c : crates()) if (!got.isEmpty()) got = ItemHandlerHelper.insertItemStacked(c.ownInbox(), got, false);
                if (!got.isEmpty()) p.drop(got, false);
            } else setCarried(got);
        }
        tick = 0;
        broadcastChanges();
    }
    private ItemStack pull(ItemStack kind, int n) {
        ItemStack out = ItemStack.EMPTY;
        for (SortingCrateBlockEntity c : crates()) {
            var inbox = c.ownInbox();
            for (int i = 0; i < inbox.getSlots() && n > 0; i++) {
                if (!ItemStack.isSameItemSameTags(inbox.getStackInSlot(i), kind)) continue;
                ItemStack got = inbox.extractItem(i, n, false);
                n -= got.getCount();
                if (out.isEmpty()) out = got; else out.grow(got.getCount());
            }
        }
        return out;
    }
    private final Player viewer;

    public static CrateMenu client(int id, Inventory inv, FriendlyByteBuf buf) {
        CrateTier t = CrateTier.values()[buf.readByte()];
        return new CrateMenu(id, inv, t, new SimpleContainer(t.size()), new SimpleContainer(4), null);
    }

    public static int cols(CrateTier t) { return t.inbox() <= 72 ? 9 : 12; }
    public static int width(int cols) { return GRID_X + cols * 18 + 7; }

    public CrateMenu(int id, Inventory inv, CrateTier tier, Container items, SimpleContainer upgrades, SortingCrateBlockEntity crate) {
        super(Registry.SORTING_CRATE_MENU.get(), id);
        this.tier = tier; this.items = items; this.crate = crate; this.viewer = inv.player;
        depot.set(1);
        addDataSlot(depot);
        cols = cols(tier);
        totalRows = (tier.inbox() + cols - 1) / cols;
        if (crate != null) addDataSlot(new DataSlot() {
            @Override public int get() { return crate.sortMode(); }
            @Override public void set(int v) { crate.setSortMode(v); }
        }); else addDataSlot(mode);
        for (int i = 0; i < tier.inbox(); i++) addSlot(new Slot(items, i, 0, 0));
        unsureStart = slots.size();
        for (int c = 0; c < 9; c++) addSlot(new Slot(items, tier.inbox() + c, 0, 0) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
        });
        upgradeStart = slots.size();
        for (int i = 0; i < tier.upgradeSlots(); i++) addSlot(new Slot(upgrades, i, TAB_SLOT_X + 1, TAB_SLOT_Y + 1 + i * 18) {
            @Override public boolean mayPlace(ItemStack s) { return SortingCrateBlockEntity.isCrateUpgrade(s); }
            @Override public int getMaxStackSize() { return 1; }
        });
        playerStart = slots.size();
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 0, 0));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 0, 0));
        layout(totalRows, 0);
        if (crate != null && !inv.player.isSpectator()) crate.startOpen();
    }

    @Override public void removed(Player p) {
        super.removed(p);
        if (crate != null && !p.isSpectator()) crate.stopOpen();
    }

    public CrateSort.Mode mode() { return CrateSort.Mode.values()[Math.floorMod(crate != null ? crate.sortMode() : mode.get(), 4)]; }
    public int upgradeSlotCount() { return tier.upgradeSlots(); }
    public Slot upgradeSlot(int i) { return slots.get(upgradeStart + i); }
    public Slot inboxSlot(int i) { return slots.get(i); }
    public boolean isInboxSlot(Slot s) { return s.index < unsureStart; }
    public boolean isUnsureSlot(Slot s) { return s.index >= unsureStart && s.index < upgradeStart; }

    /** Where the unsure row's frames start (y), the inventory label (y) and the panel height, for {@code rows} shown. */
    public static int unsureY(int rows) { return GRID_Y + rows * 18 + 4; }
    public static int labelY(int rows) { return unsureY(rows) + 18 + 5; }
    public static int height(int rows) { return labelY(rows) + 15 + 76 + 7; }

    /**
     * Places every slot for {@code rows} visible inbox rows scrolled down by {@code scroll} rows. Inbox slots outside
     * the window go far off screen, where they can't be seen, hovered or clicked.
     */
    public void layout(int rows, int scroll) { layout(rows, scroll, false); }
    /** @param finding the search is showing other crates' items in the grid, so this crate's own slots step aside */
    public void layout(int rows, int scroll, boolean finding) {
        int w = width(cols), mid = (w - 162) / 2;
        for (int i = 0; i < tier.inbox(); i++) {
            int r = i / cols - scroll;
            if (!finding && r >= 0 && r < rows) move(slots.get(i), GRID_X + 1 + (i % cols) * 18, GRID_Y + 1 + r * 18);
            else move(slots.get(i), -10000, -10000);
        }
        for (int c = 0; c < 9; c++) move(slots.get(unsureStart + c), mid + 1 + c * 18, unsureY(rows) + 1);
        int iy = labelY(rows) + 15;
        for (int k = 0; k < 36; k++) {
            int r = k / 9, c = k % 9;
            move(slots.get(playerStart + k), mid + 1 + c * 18, r < 3 ? iy + 1 + r * 18 : iy + 59);
        }
    }

    private static java.lang.reflect.Field FX, FY;
    /** Slot.x and Slot.y are final in 1.20.1; the screen moves them as it resizes (SRG names f_40220_, f_40221_). */
    private static void move(Slot s, int x, int y) {
        try {
            if (FX == null) {
                FX = net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(Slot.class, "f_40220_");
                FY = net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(Slot.class, "f_40221_");
            }
            FX.setInt(s, x); FY.setInt(s, y);
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("can't place crate slots", e);
        }
    }

    @Override public boolean stillValid(Player p) { return items.stillValid(p); }

    @Override public boolean clickMenuButton(Player p, int id) {
        if (crate == null) return true;
        switch (id) {
            case SORT -> sort();
            case MODE -> crate.setSortMode(crate.sortMode() + 1);
            case TAKE, TAKE_ALL -> takeOut(p, id == TAKE_ALL);
            case PUT, PUT_ALL -> putIn(p, id == PUT_ALL);
            default -> { return false; }
        }
        broadcastChanges();
        return true;
    }

    /** Equal only for stacks that may merge: same item, same data. */
    private record Key(Item item, CompoundTag tag) {}

    private void sort() {
        int n = tier.inbox();
        List<CrateSort.Entry> in = new ArrayList<>(n);
        Map<Object, ItemStack> proto = new HashMap<>();
        for (int i = 0; i < n; i++) {
            ItemStack s = items.getItem(i);
            if (s.isEmpty()) { in.add(null); continue; }
            Object key = s.getMaxStackSize() <= 1 ? s : new Key(s.getItem(), s.getTag());   // unstackables stay themselves
            proto.putIfAbsent(key, s);
            var id = ForgeRegistries.ITEMS.getKey(s.getItem());
            String tag = s.getTags().map(t -> t.location().toString()).sorted().findFirst().orElse("");
            in.add(new CrateSort.Entry(String.valueOf(id), id == null ? "" : id.getNamespace(), tag, s.getCount(), s.getMaxStackSize(), key));
        }
        List<CrateSort.Entry> out = CrateSort.sort(in, mode());
        for (int i = 0; i < n; i++) {
            CrateSort.Entry e = out.get(i);
            items.setItem(i, e == null ? ItemStack.EMPTY : proto.get(e.key()).copyWithCount(e.count()));
        }
        items.setChanged();
    }

    /** Take out: inbox stacks into the player's inventory; only items the player already carries, unless {@code all}. */
    private void takeOut(Player p, boolean all) {
        Inventory inv = p.getInventory();
        for (int i = 0; i < tier.inbox(); i++) {
            ItemStack s = items.getItem(i);
            if (s.isEmpty() || (!all && !carries(inv, s))) continue;
            ItemStack rest = s.copy();
            inv.add(rest);
            if (rest.getCount() != s.getCount()) items.setItem(i, rest.isEmpty() ? ItemStack.EMPTY : rest);
        }
        items.setChanged();
    }

    /** Put in: the player's main inventory (never the hotbar) into the inbox; only items the crate has, unless {@code all}. */
    private void putIn(Player p, boolean all) {
        Inventory inv = p.getInventory();
        var inbox = new RangedWrapper(new InvWrapper(items), 0, tier.inbox());
        for (int k = 9; k < 36; k++) {
            ItemStack s = inv.getItem(k);
            if (s.isEmpty() || (!all && !holds(s))) continue;
            ItemStack left = ItemHandlerHelper.insertItemStacked(inbox, s.copy(), false);
            if (left.getCount() != s.getCount()) inv.setItem(k, left);
        }
        items.setChanged();
    }

    private static boolean carries(Inventory inv, ItemStack s) {
        for (int k = 0; k < 36; k++) if (ItemStack.isSameItemSameTags(inv.getItem(k), s)) return true;
        return false;
    }
    private boolean holds(ItemStack s) {
        for (int i = 0; i < tier.inbox(); i++) if (ItemStack.isSameItemSameTags(items.getItem(i), s)) return true;
        return false;
    }

    /** Shift-click: player → upgrade tab (upgrades) or the inbox; crate → player. */
    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot from = slots.get(index);
        if (!from.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = from.getItem(), before = stack.copy();
        if (index < playerStart) {
            if (!moveItemStackTo(stack, playerStart, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (SortingCrateBlockEntity.isCrateUpgrade(stack) && tier.upgradeSlots() > 0) moveItemStackTo(stack, upgradeStart, playerStart, false);
            if (!stack.isEmpty()) {
                ItemStack left = ItemHandlerHelper.insertItemStacked(new RangedWrapper(new InvWrapper(items), 0, tier.inbox()), stack.copy(), false);
                stack.setCount(left.getCount());
            }
            if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) from.setByPlayer(ItemStack.EMPTY); else from.setChanged();
        return before;
    }
}
