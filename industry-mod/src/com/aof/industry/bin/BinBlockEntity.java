package com.aof.industry.bin;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import java.util.HashMap;
import java.util.Map;

/** What's in a Bin. Other mods, pipes and the Rune Core see one slot a drawer. */
public final class BinBlockEntity extends BlockEntity implements IItemHandler {
    public static final int SLIDE = 12;
    public final Drawer[] drawers;
    private boolean voids;
    private int openLeft; private long lastPut; private Item lastItem;
    /** Client only: when the drawer now out started to move. */
    public long openedAt;
    private LazyOptional<IItemHandler> handler = LazyOptional.of(() -> this);

    public BinBlockEntity(BlockPos p, BlockState s) {
        super(Registry.BIN_BE.get(), p, s); drawers = new Drawer[((BinBlock) s.getBlock()).drawers];
        for (int i = 0; i < drawers.length; i++) drawers[i] = new Drawer();
    }
    private BinBlock block() { return (BinBlock) getBlockState().getBlock(); }
    public Trim trim() { return getBlockState().getValue(BinBlock.TRIM); }
    public boolean voids() { return voids; }

    // ---- room ----
    private int stacks(Trim t) { return ServerConfig.BIN_STACKS.get(drawers.length == 1 ? 0 : drawers.length == 2 ? 1 : 2).get() * t.times() * (block().packed ? 9 : 1); }
    /** How many of {@code s} one drawer holds. */
    public int capacity(ItemStack s) { return capacity(s, trim()); }
    private int capacity(ItemStack s, Trim t) { return (int) Math.min(Integer.MAX_VALUE, (long) stacks(t) * s.getMaxStackSize()); }
    public boolean takes(ItemStack s) { return !s.isEmpty() && (!block().packed || packs(level, s)) && !(s.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock() instanceof BinBlock); }

    private static final Map<Item, Boolean> PACKS = new HashMap<>(); private static Object from;
    /** Whether four or nine of this craft into one block that crafts back into the same number. */
    public static boolean packs(Level level, ItemStack s) {
        if (level == null || s.hasTag()) return false;
        if (from != level.getRecipeManager()) { PACKS.clear(); from = level.getRecipeManager(); }
        return PACKS.computeIfAbsent(s.getItem(), i -> {
            ItemStack one = new ItemStack(i); var all = level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING);
            for (CraftingRecipe r : all) {
                int n = 0; boolean same = true;
                for (Ingredient g : r.getIngredients()) { if (g.isEmpty() || !g.test(one)) { same = false; break; } n++; }
                if (!same || n != 4 && n != 9) continue;
                ItemStack block = r.getResultItem(level.registryAccess());
                if (block.getCount() != 1) continue;
                for (CraftingRecipe b : all) { var in = b.getIngredients(); ItemStack out = b.getResultItem(level.registryAccess()); if (in.size() == 1 && in.get(0).test(block) && out.is(i) && out.getCount() == n) return true; }
            }
            return false;
        });
    }

    /** Puts some of {@code s} in, in the drawer that has it or else a free one ({@code only} limits it to one drawer, or -1). Returns what's left. */
    public ItemStack put(ItemStack s, int only, boolean simulate) {
        if (!takes(s)) return s;
        Drawer to = null;
        for (int i = 0; i < drawers.length; i++) if (drawers[i].is(s)) to = drawers[i];          // an item keeps to its own drawer
        if (to == null) for (int i = 0; i < drawers.length && to == null; i++) if ((only < 0 || only == i) && drawers[i].free()) to = drawers[i];
        if (to == null) return s;
        int n = Math.min(s.getCount(), Math.max(0, capacity(s) - (to.is(s) ? to.count : 0)));
        if (!simulate && n > 0) { if (!to.is(s)) { to.kind = s.copyWithCount(1); to.count = 0; } to.count += n; changed(); }
        return voids || n == s.getCount() ? ItemStack.EMPTY : s.copyWithCount(s.getCount() - n);
    }

    // ---- by hand ----
    void putByHand(Player p, int d) {
        ItemStack held = p.getMainHandItem(); long now = level.getGameTime();
        boolean again = now - lastPut < 10 && lastItem != null; int before = total();
        if (!held.isEmpty()) {
            ItemStack left = put(held, d, false); lastItem = left.getCount() < held.getCount() ? held.getItem() : null;
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, left);
        } else if (drawers[d].is(drawers[d].kind)) lastItem = drawers[d].kind.getItem();
        if (again) for (int i = 0; i < 36; i++) {                                  // the second click: everything you carry of it
            ItemStack s = p.getInventory().getItem(i);
            for (Drawer x : drawers) if (x.is(s)) { p.getInventory().setItem(i, put(s, -1, false)); break; }
        }
        lastPut = now;
        if (total() != before) { slide(d); level.playSound(null, worldPosition, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.35f, 1.5f); }
    }
    void takeByHand(Player p, int d) {
        Drawer x = drawers[d]; if (x.count <= 0) return;
        int n = Math.min(x.count, p.isShiftKeyDown() ? 1 : x.kind.getMaxStackSize()); ItemStack s = x.kind.copyWithCount(n);
        x.take(n); changed(); slide(d); p.getInventory().placeItemBackInInventory(s);
        level.playSound(null, worldPosition, SoundEvents.BARREL_CLOSE, SoundSource.BLOCKS, 0.35f, 1.6f);
    }
    /** Whether one of its drawers is for this item. */
    public boolean holds(ItemStack s) { for (Drawer d : drawers) if (d.is(s)) return true; return false; }
    private int total() { int n = 0; for (Drawer d : drawers) n += d.count; return n; }
    /** The wrench: keep this drawer for its item, even when it's empty. */
    public Boolean lock(int d) {
        Drawer x = drawers[d]; if (x.kind.isEmpty()) return null;
        x.locked = !x.locked; if (!x.locked && x.count <= 0) x.kind = ItemStack.EMPTY; changed(); return x.locked;
    }

    // ---- upgrades ----
    /** Fits an upgrade; returns the one it replaces, or null when this one is already on. */
    ItemStack fit(BinUpgradeItem u, ItemStack held) {
        if (u.trim == Trim.NONE) { if (voids) return null; voids = true; changed(); return ItemStack.EMPTY; }
        Trim was = trim(); if (was.ordinal() >= u.trim.ordinal()) return null;
        level.setBlock(worldPosition, getBlockState().setValue(BinBlock.TRIM, u.trim), 3); changed();
        return upgrade(was);
    }
    private static ItemStack upgrade(Trim t) { return t == Trim.NONE ? ItemStack.EMPTY : new ItemStack(Registry.CAPACITY_UPGRADES.get(t.ordinal() - 1).get()); }
    /** Null when what's inside wouldn't fit without it. */
    ItemStack takeUpgrade() {
        if (voids) { voids = false; changed(); return new ItemStack(Registry.VOID_UPGRADE.get()); }
        Trim was = trim(); if (was == Trim.NONE) return ItemStack.EMPTY;
        for (Drawer d : drawers) if (d.count > 0 && d.count > capacity(d.kind, Trim.NONE)) return null;
        level.setBlock(worldPosition, getBlockState().setValue(BinBlock.TRIM, Trim.NONE), 3); changed(); return upgrade(was);
    }

    // ---- the drawer slides out a little when it's used ----
    private void slide(int d) { openLeft = SLIDE; BlockState s = getBlockState(); if (s.getValue(BinBlock.OPEN) != d + 1) level.setBlock(worldPosition, s.setValue(BinBlock.OPEN, d + 1), 3); }
    static void tick(Level l, BlockPos p, BlockState s, BinBlockEntity be) {
        if (l.isClientSide) { if (be.openedAt == 0) be.openedAt = l.getGameTime(); return; }
        if (--be.openLeft <= 0) l.setBlock(p, s.setValue(BinBlock.OPEN, 0), 3);
    }
    @SuppressWarnings("deprecation")
    @Override public void setBlockState(BlockState s) { if (level != null && level.isClientSide) openedAt = s.getValue(BinBlock.OPEN) == 0 ? 0 : level.getGameTime(); super.setBlockState(s); }

    int signal() { double most = 0; int any = 0; for (Drawer d : drawers) if (d.count > 0) { most += (double) d.count / capacity(d.kind); any = 1; } return (int) Math.floor(most / drawers.length * 14) + any; }
    private void changed() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }

    // ---- pipes, hoppers and other mods: one slot a drawer, and one more that takes new things ----
    @Override public int getSlots() { return drawers.length; }
    @Override public ItemStack getStackInSlot(int i) { Drawer d = drawers[i]; return d.count <= 0 ? ItemStack.EMPTY : d.kind.copyWithCount(d.count); }
    @Override public ItemStack insertItem(int i, ItemStack s, boolean simulate) {
        Drawer d = drawers[i];
        if (!d.is(s)) { if (!d.free()) return s; for (Drawer o : drawers) if (o != d && o.is(s)) return s; }
        return put(s, i, simulate);
    }
    @Override public ItemStack extractItem(int i, int n, boolean simulate) {
        Drawer d = drawers[i]; int k = Math.min(Math.min(n, d.count), d.kind.isEmpty() ? 0 : d.kind.getMaxStackSize()); if (k <= 0) return ItemStack.EMPTY;
        ItemStack out = d.kind.copyWithCount(k); if (!simulate) { d.take(k); changed(); } return out;
    }
    @Override public int getSlotLimit(int i) { Drawer d = drawers[i]; return d.kind.isEmpty() ? stacks(trim()) * 64 : capacity(d.kind); }
    @Override public boolean isItemValid(int i, ItemStack s) { return takes(s) && (drawers[i].is(s) || drawers[i].free()); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) { return c == ForgeCapabilities.ITEM_HANDLER && !remove ? handler.cast() : super.getCapability(c, side); }
    @Override public void invalidateCaps() { super.invalidateCaps(); handler.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); handler = LazyOptional.of(() -> this); }

    // ---- saving ----
    boolean plain() { if (voids || trim() != Trim.NONE) return false; for (Drawer d : drawers) if (!d.kind.isEmpty()) return false; return true; }
    CompoundTag write(CompoundTag t) {
        ListTag l = new ListTag(); for (Drawer d : drawers) l.add(d.save()); t.put("Drawers", l);
        if (voids) t.putBoolean("Void", true); t.putByte("Trim", (byte) trim().ordinal()); return t;
    }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); write(t); }
    @Override public void load(CompoundTag t) { super.load(t); ListTag l = t.getList("Drawers", Tag.TAG_COMPOUND); for (int i = 0; i < drawers.length; i++) drawers[i].load(i < l.size() ? l.getCompound(i) : new CompoundTag()); voids = t.getBoolean("Void"); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
