package com.aof.industry.crate;

import com.aof.industry.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.RangedWrapper;

/**
 * The crate screen's menu: 9 columns, up to 5 inbox rows visible at once (a scroll window over the whole inbox, so every
 * tier fits a vanilla-sized screen), the unsure row below, the player's inventory, and the upgrade side panel.
 * The scroll offset lives on the server (the client asks with menu buttons) and is synced back as a data slot.
 */
public class CrateMenu extends AbstractContainerMenu {
    public static final int VISIBLE_ROWS = 5, PANEL_X = 172, PANEL_SLOT_X = 180, PANEL_SLOT_Y = 24, PANEL_STEP = 24;
    public static final int BUTTON_UP = 0, BUTTON_DOWN = 1, BUTTON_SET = 100;   // 100 + row = jump to a row

    public final CrateTier tier;
    private final Container items;
    private final SimpleContainer upgrades;
    private final DataSlot scroll = DataSlot.standalone();
    public final int rows, invY;
    public boolean panelOpen;
    private final int inboxStart = 0, unsureStart, upgradeStart, playerStart;
    public boolean clientSide;

    public static CrateMenu client(int id, Inventory inv, FriendlyByteBuf buf) {
        CrateTier t = CrateTier.values()[buf.readByte()];
        CrateMenu m = new CrateMenu(id, inv, t, new SimpleContainer(t.size()), new SimpleContainer(4));
        m.clientSide = true;
        return m;
    }

    public CrateMenu(int id, Inventory inv, CrateTier tier, Container items, SimpleContainer upgrades) {
        super(Registry.SORTING_CRATE_MENU.get(), id);
        this.tier = tier; this.items = items; this.upgrades = upgrades;
        rows = Math.min(VISIBLE_ROWS, tier.inbox() / 9);
        addDataSlot(scroll);
        Container view = new View();
        for (int r = 0; r < rows; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(view, r * 9 + c, 8 + c * 18, 18 + r * 18));
        unsureStart = slots.size();
        int uy = 18 + rows * 18 + 4;
        for (int c = 0; c < 9; c++) addSlot(new Slot(items, tier.inbox() + c, 8 + c * 18, uy) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
        });
        upgradeStart = slots.size();
        for (int i = 0; i < tier.upgradeSlots(); i++) addSlot(new Slot(upgrades, i, PANEL_SLOT_X, PANEL_SLOT_Y + i * PANEL_STEP) {
            @Override public boolean mayPlace(ItemStack s) { return SortingCrateBlockEntity.isCrateUpgrade(s); }
            @Override public int getMaxStackSize() { return 1; }
            @Override public boolean isActive() { return panelOpen || !clientSide; }
        });
        playerStart = slots.size();
        invY = uy + 18 + 13;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, invY + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, invY + 58));
    }

    public int scroll() { return scroll.get(); }
    public int maxScroll() { return tier.inbox() / 9 - rows; }
    public int upgradeSlotCount() { return tier.upgradeSlots(); }
    public Slot upgradeSlot(int i) { return slots.get(upgradeStart + i); }
    public boolean isUnsureSlot(Slot s) { int i = slots.indexOf(s); return i >= unsureStart && i < upgradeStart; }

    @Override public boolean clickMenuButton(Player p, int id) {
        int to = id == BUTTON_UP ? scroll.get() - 1 : id == BUTTON_DOWN ? scroll.get() + 1 : id >= BUTTON_SET ? id - BUTTON_SET : scroll.get();
        scroll.set(Math.max(0, Math.min(maxScroll(), to)));
        return true;
    }

    @Override public boolean stillValid(Player p) { return items.stillValid(p); }

    /** Shift-click: player → whole inbox (not just the visible rows); crate → player; upgrades → panel first. */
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

    /**
     * The visible window over the inbox: on the server slot i shows inbox slot (scroll * 9 + i). On the client the server
     * sends what each visible slot shows, so the client copy is indexed by slot and the scroll only moves the scrollbar.
     */
    private final class View implements Container {
        private int at(int i) { return clientSide ? i : scroll.get() * 9 + i; }
        @Override public int getContainerSize() { return rows * 9; }
        @Override public boolean isEmpty() { return items.isEmpty(); }
        @Override public ItemStack getItem(int i) { return items.getItem(at(i)); }
        @Override public ItemStack removeItem(int i, int n) { return items.removeItem(at(i), n); }
        @Override public ItemStack removeItemNoUpdate(int i) { return items.removeItemNoUpdate(at(i)); }
        @Override public void setItem(int i, ItemStack s) { items.setItem(at(i), s); }
        @Override public void setChanged() { items.setChanged(); }
        @Override public boolean stillValid(Player p) { return items.stillValid(p); }
        @Override public boolean canPlaceItem(int i, ItemStack s) { return items.canPlaceItem(at(i), s); }
        @Override public void clearContent() {}
    }
}
