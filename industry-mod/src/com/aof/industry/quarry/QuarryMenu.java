package com.aof.industry.quarry;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

/**
 * The Quarry Controller's screen. Two pages: the main page (width, length, depth and offset, typed or stepped; which way it digs;
 * Bedrock; the pickaxe; Ignore list; Show area; Start or Stop; status) with the four upgrade slots on a tab that folds out from the
 * right edge, like the machines' (walkthrough, 23 Dec); and the Ignore list page (after Mekanism's Digital Miner). The buttons go
 * through vanilla's menu button click; ignore list entries through Net.QuarryIgnore.
 */
public class QuarryMenu extends AbstractContainerMenu {
    public static final int TOOLS = 5;
    public final BlockPos pos;
    public final ContainerData data;
    /** Client only: which page shows, and whether the upgrade tab is open. */
    public boolean filterPage, tabOpen;
    private final boolean client;

    public QuarryMenu(int id, Inventory inv, QuarryControllerBlockEntity be) {
        this(id, inv, be.getBlockPos(), be.tools, be.data, false);
    }
    public static QuarryMenu client(int id, Inventory inv, FriendlyByteBuf buf) {
        return new QuarryMenu(id, inv, buf.readBlockPos(), new ItemStackHandler(TOOLS), new SimpleContainerData(10), true);
    }
    private QuarryMenu(int id, Inventory inv, BlockPos pos, IItemHandler tools, ContainerData data, boolean client) {
        super(Registry.QUARRY_MENU.get(), id);
        this.pos = pos; this.data = data; this.client = client;
        addSlot(new Part(tools, 0, 8, 80, false));
        for (int i = 0; i < 4; i++) addSlot(new Part(tools, 1 + i, 180 + (i % 2) * 18, 30 + (i / 2) * 18, true));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 159 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 217));
        addDataSlots(data);
    }
    /** The pickaxe slot shows on the main page; the upgrade slots only while their tab is open. */
    final class Part extends SlotItemHandler {
        final boolean upgrade;
        Part(IItemHandler h, int i, int x, int y, boolean upgrade) { super(h, i, x, y); this.upgrade = upgrade; }
        @Override public boolean isActive() { return !client || !filterPage && (!upgrade || tabOpen); }
    }
    public int value(int i) { return data.get(i); }
    public boolean flag(int bit) { return (data.get(3) & bit) != 0; }

    @Override public boolean clickMenuButton(Player p, int id) {
        if (p.level().getBlockEntity(pos) instanceof QuarryControllerBlockEntity e) { e.press(id, p); return true; }
        return false;
    }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), was = st.copy();
        if (i < TOOLS) { if (!moveItemStackTo(st, TOOLS, slots.size(), true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(st, 0, TOOLS, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) s.set(ItemStack.EMPTY); else s.setChanged();
        return was;
    }
    @Override public boolean stillValid(Player p) { return p.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64 && p.level().getBlockEntity(pos) instanceof QuarryControllerBlockEntity; }
}
