package com.aof.industry.gear;

import com.aof.industry.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

/** Packing the Tool Belt: its 6 places over your inventory. The belt itself can't be moved while it's open. */
public final class ToolBeltMenu extends AbstractContainerMenu {
    private final ItemStack belt; private final int locked;
    public ToolBeltMenu(int id, Inventory inv, FriendlyByteBuf b) { this(id, inv, b.readEnum(InteractionHand.class)); }
    public ToolBeltMenu(int id, Inventory inv, InteractionHand hand) {
        super(Registry.TOOL_BELT_MENU.get(), id);
        belt = inv.player.getItemInHand(hand); locked = hand == InteractionHand.MAIN_HAND ? inv.selected : -1;
        var h = ToolBeltItem.open(belt);
        for (int i = 0; i < ToolBeltItem.SLOTS; i++) addSlot(new SlotItemHandler(h, i, 35 + i * 18, 18));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 49 + r * 18));
        for (int c = 0; c < 9; c++) { final int at = c; addSlot(new Slot(inv, c, 8 + c * 18, 107) { @Override public boolean mayPickup(Player p) { return at != locked; } @Override public boolean mayPlace(ItemStack s) { return at != locked; } }); }
    }
    @Override public void clicked(int slot, int button, ClickType t, Player p) { if (t == ClickType.SWAP && button == locked) return; super.clicked(slot, button, t, p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem() || !s.mayPickup(p)) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), was = st.copy();
        if (i < ToolBeltItem.SLOTS ? !moveItemStackTo(st, ToolBeltItem.SLOTS, slots.size(), true) : !ToolBeltItem.allows(st) || !moveItemStackTo(st, 0, ToolBeltItem.SLOTS, false)) return ItemStack.EMPTY;
        if (st.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
        return was;
    }
    @Override public boolean stillValid(Player p) { return p.getMainHandItem() == belt || p.getOffhandItem() == belt; }
}
