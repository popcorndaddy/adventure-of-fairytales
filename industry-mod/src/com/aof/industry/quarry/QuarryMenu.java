package com.aof.industry.quarry;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * The Quarry Controller's screen (mock-up tools/industry_art/quarry/screen.py, approved 23 Dec). Two pages: the main page (size,
 * pickaxe, upgrades, Filter, Show area, Start or Stop, status) and the Filter page (tick common blocks to throw away; nine slots for
 * anything else, which hold a copy and take nothing from you). The buttons go through vanilla's menu button click.
 */
public class QuarryMenu extends AbstractContainerMenu {
    public static final int TOOLS = 5, GHOSTS = 9;
    public final BlockPos pos;
    public final ContainerData data;
    /** Client only: which page shows (the slots of the other page are hidden). */
    public boolean filterPage;
    private final boolean client;

    public QuarryMenu(int id, Inventory inv, QuarryControllerBlockEntity be) {
        this(id, inv, be.getBlockPos(), be.tools, be.ghosts, be.data, false);
    }
    public static QuarryMenu client(int id, Inventory inv, FriendlyByteBuf buf) {
        return new QuarryMenu(id, inv, buf.readBlockPos(), new ItemStackHandler(TOOLS), new ItemStackHandler(GHOSTS), new SimpleContainerData(9), true);
    }
    private QuarryMenu(int id, Inventory inv, BlockPos pos, IItemHandler tools, IItemHandler ghosts, ContainerData data, boolean client) {
        super(Registry.QUARRY_MENU.get(), id);
        this.pos = pos; this.data = data; this.client = client;
        addSlot(new Page(tools, 0, 8, 66, false));
        for (int i = 0; i < 4; i++) addSlot(new Page(tools, 1 + i, 40 + i * 18, 66, false));
        for (int i = 0; i < GHOSTS; i++) addSlot(new Page(ghosts, i, 8 + i * 18, 121, true));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 159 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 217));
        addDataSlots(data);
    }
    /** A slot that only shows on its page. */
    final class Page extends SlotItemHandler {
        final boolean filter;
        Page(IItemHandler h, int i, int x, int y, boolean filter) { super(h, i, x, y); this.filter = filter; }
        @Override public boolean isActive() { return !client || filterPage == filter; }
        @Override public boolean mayPlace(ItemStack s) { return !filter && super.mayPlace(s); }
        @Override public boolean mayPickup(Player p) { return !filter; }
    }
    public int value(int i) { return data.get(i); }
    public boolean flag(int bit) { return (data.get(3) & bit) != 0; }

    @Override public boolean clickMenuButton(Player p, int id) {
        if (p.level().getBlockEntity(pos) instanceof QuarryControllerBlockEntity e) { e.press(id, p); return true; }
        return false;
    }
    /** The Filter's slots: click with something to set a copy of it there; click with an empty hand to clear it. */
    @Override public void clicked(int slot, int button, ClickType type, Player p) {
        if (slot >= TOOLS && slot < TOOLS + GHOSTS) {
            Slot s = slots.get(slot);
            if (s instanceof SlotItemHandler h && h.getItemHandler() instanceof ItemStackHandler ih)
                ih.setStackInSlot(h.getSlotIndex(), QuarryControllerBlockEntity.ghost(getCarried()));
            return;
        }
        super.clicked(slot, button, type, p);
    }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem() || (i >= TOOLS && i < TOOLS + GHOSTS)) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), was = st.copy();
        int inv = TOOLS + GHOSTS;
        if (i < TOOLS) { if (!moveItemStackTo(st, inv, slots.size(), true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(st, 0, TOOLS, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) s.set(ItemStack.EMPTY); else s.setChanged();
        return was;
    }
    @Override public boolean stillValid(Player p) { return p.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64 && p.level().getBlockEntity(pos) instanceof QuarryControllerBlockEntity; }
}
