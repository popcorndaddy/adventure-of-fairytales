package com.aof.industry.runecore;

import com.aof.industry.Net;
import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.ArrayList;
import java.util.List;

/**
 * The Rune Core's screen, server side (mock-up approved 22 Dec, tools/industry_art/core/screen.py): the Storage tab, like AE2's
 * terminal, in three sizes (small; medium with a 3x3 crafting grid; tall). The store's contents go to the client as a list of kinds
 * with counts ({@link Net.CoreView}); clicks on the grid come back as {@link Net.CoreClick}. The size is the player's own choice,
 * kept with the player; changing it reopens the screen with the new layout. The Craft tab arrives with Chapter 13.
 */
public class CoreMenu extends AbstractContainerMenu {
    public static final String SIZE_KEY = "aof_core_size";
    public static final int SMALL = 0, MEDIUM = 1, TALL = 2;
    public static final int[] ROWS = {5, 7, 10};
    public static final int W = 195;
    public static final int TAKE = 0, TAKE_HALF = 1, TAKE_TO_INVENTORY = 2, PUT = 3, PUT_ONE = 4;

    public final BlockPos pos; public final int size;
    private final RuneCoreBlockEntity core;            // server only
    @javax.annotation.Nullable public RuneCoreBlockEntity core() { return core; }
    private final Player player;
    private final CraftingContainer grid; private final ResultContainer result = new ResultContainer();
    public final int invStart, invEnd;
    /** On the client: the kinds the server last sent (item with count 1, and the full count). */
    public List<CoreStore.Kind> kinds = new ArrayList<>();
    public long[] totals = new long[4];
    private int lastHash, age;

    public static int gridY(int size) { return 18; }
    public static int belowGrid(int size) { return 18 + ROWS[size] * 18 + 4; }
    public static int invY(int size) { return belowGrid(size) + (size == MEDIUM ? 92 : 12); }
    public static int height(int size) { return ROWS[size] * 18 + (size == MEDIUM ? 196 : 116); }

    public CoreMenu(int id, Inventory inv, RuneCoreBlockEntity core, int size) { this(id, inv, core.getBlockPos(), core, size); }
    public static CoreMenu client(int id, Inventory inv, FriendlyByteBuf b) { return new CoreMenu(id, inv, b.readBlockPos(), null, b.readByte()); }
    private CoreMenu(int id, Inventory inv, BlockPos pos, RuneCoreBlockEntity core, int size) {
        super(Registry.CORE_MENU.get(), id);
        this.pos = pos; this.core = core; this.player = inv.player; this.size = Math.max(0, Math.min(2, size));
        this.grid = new TransientCraftingContainer(this, 3, 3);
        if (this.size == MEDIUM) {
            int cy = belowGrid(this.size) + 12;
            addSlot(new ResultSlot(inv.player, grid, result, 0, 30 + 3 * 18 + 8 + 26 + 5, cy + 22 - 8 + 5));
            for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) addSlot(new Slot(grid, c + r * 3, 30 + c * 18 + 1, cy + r * 18 + 1));
        }
        invStart = slots.size();
        int iy = invY(this.size);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18 + 1, iy + r * 18 + 1));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18 + 1, iy + 58 + 1));
        invEnd = slots.size();
    }

    @Override public void slotsChanged(Container c) {
        if (c != grid || player.level().isClientSide) return;
        ItemStack out = player.level().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, player.level())
                .map(r -> r.assemble(grid, player.level().registryAccess())).orElse(ItemStack.EMPTY);
        result.setItem(0, out);
        if (player instanceof ServerPlayer sp) sp.connection.send(new net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket(containerId, incrementStateId(), 0, out));
    }

    /** Shift-click: from your inventory into the Core; from the crafting result, craft as many as fit into your inventory. */
    @Override public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index); if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack s = slot.getItem(), was = s.copy();
        if (index >= invStart) {
            if (core == null) return ItemStack.EMPTY;
            ItemStack rest = core.store().insert(s, false);
            slot.set(rest); slot.setChanged(); dirty();
            return ItemStack.EMPTY;                                         // one move only, so the client doesn't loop
        }
        if (size == MEDIUM && index == 0) {                                 // the crafting result
            if (!moveItemStackTo(s, invStart, invEnd, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(s, was);
        } else if (!moveItemStackTo(s, invStart, invEnd, false)) return ItemStack.EMPTY;
        if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY); else slot.setChanged();
        if (s.getCount() == was.getCount()) return ItemStack.EMPTY;
        slot.onTake(p, s);
        return was;
    }
    @Override public boolean canTakeItemForPickAll(ItemStack s, Slot slot) { return slot.container != result && super.canTakeItemForPickAll(s, slot); }

    @Override public boolean stillValid(Player p) {
        if (core != null && ScryingOrbItem.viewing(p, pos)) return !core.isRemoved() && core.awake();   // Ch 15: looking through a Scrying Orb
        return p.level().getBlockEntity(pos) instanceof RuneCoreBlockEntity c && c.awake() && p.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) < 64;
    }
    /** The crafting grid's leftovers go back into the Core, or your inventory if it's full. */
    @Override public void removed(Player p) {
        super.removed(p);
        if (p.level().isClientSide) return;
        for (int i = 0; i < grid.getContainerSize(); i++) {
            ItemStack s = grid.removeItemNoUpdate(i); if (s.isEmpty()) continue;
            if (core != null && core.awake()) s = core.store().insert(s, false);
            if (!s.isEmpty()) p.getInventory().placeItemBackInInventory(s);
        }
    }

    // ---- the grid of what's stored ----
    private void dirty() { lastHash = 0; }
    @Override public void broadcastChanges() {
        super.broadcastChanges();
        if (core == null || !(player instanceof ServerPlayer sp) || (++age % 10 != 0 && lastHash != 0)) return;
        CoreStore st = core.storeNow(); List<CoreStore.Kind> ks = st.kinds(); long[] t = st.gemTotals();
        List<Craft> cs = crafts(sp);
        int h = java.util.Arrays.hashCode(t) * 31 + cs.size();
        for (var k : ks) h = h * 31 + (int) (k.count() ^ (k.count() >>> 32)) * 17 + k.key().getItem().hashCode();
        for (var c : cs) h = h * 31 + c.recipe().hashCode();
        if (h == lastHash) return;
        lastHash = h; Net.to(sp, new Net.CoreView(containerId, ks, t, cs));
    }
    /** What the Craft tab can make, shown as "Craft" tiles in the tall size: your saved Assembler recipes, when an Assembler is in
     *  range (Ch 13; the owner's approved screen, 22 Dec). */
    public record Craft(ItemStack result, net.minecraft.resources.ResourceLocation recipe) {}
    public List<Craft> crafts = new ArrayList<>();                                     // on the client
    private List<Craft> crafts(ServerPlayer sp) {
        List<Craft> out = new ArrayList<>();
        if (size != TALL || core.assemblers().isEmpty() || sp.getServer() == null) return out;
        var rm = sp.level().getRecipeManager();
        for (var id : com.aof.industry.assembler.AssemblerRecords.of(sp.getServer()).saved(sp.getUUID()))
            rm.byKey(id).ifPresent(r -> { ItemStack res = r.getResultItem(sp.level().registryAccess()); if (!res.isEmpty()) out.add(new Craft(res.copy(), id)); });
        return out;
    }
    /** A click on the grid, from the client: take some of a kind, or put the carried stack (or one of it) away. */
    public void click(ItemStack key, int action) {
        if (core == null || !core.awake()) return;
        CoreStore store = core.store(); ItemStack carried = getCarried();
        switch (action) {
            case TAKE, TAKE_HALF -> {
                if (!carried.isEmpty()) { setCarried(store.insert(carried, false)); break; }
                int n = action == TAKE ? key.getMaxStackSize() : Math.max(1, key.getMaxStackSize() / 2);
                long have = 0; for (var k : store.kinds()) if (ItemStack.isSameItemSameTags(k.key(), key)) have = k.count();
                if (action == TAKE_HALF) n = (int) Math.max(1, Math.min(n, (have + 1) / 2));
                setCarried(store.extract(key, n, false));
            }
            case TAKE_TO_INVENTORY -> {
                ItemStack got = store.extract(key, key.getMaxStackSize(), true);
                if (got.isEmpty()) break;
                ItemStack copy = got.copy();
                if (!player.getInventory().add(copy)) { /* nothing fit */ }
                int moved = got.getCount() - copy.getCount();
                if (moved > 0) store.extract(key, moved, false);
            }
            case PUT -> setCarried(store.insert(carried, false));
            case PUT_ONE -> {
                if (carried.isEmpty()) break;
                ItemStack rest = store.insert(carried.copyWithCount(1), false);
                if (rest.isEmpty()) carried.shrink(1);
                setCarried(carried);
            }
            default -> {}
        }
        dirty(); broadcastChanges();
    }
    /** The player picked another size: remember it and reopen. */
    public void resize(ServerPlayer p, int newSize) {
        p.getPersistentData().putInt(SIZE_KEY, Math.max(0, Math.min(2, newSize)));
        if (core != null) core.open(p);
    }
}
