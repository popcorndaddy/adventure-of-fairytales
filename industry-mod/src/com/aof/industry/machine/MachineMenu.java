package com.aof.industry.machine;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Shared menu parts: the player's inventory, the upgrade side panel, and shift-click routing. */
public abstract class MachineMenu extends AbstractContainerMenu {
    /** Upgrade slots sit in the Upgrades tab on the screen's left edge, as on the crate screen. */
    public static final int PANEL_SLOT_X = com.aof.industry.crate.CrateMenu.TAB_SLOT_X + 1, PANEL_SLOT_Y = com.aof.industry.crate.CrateMenu.TAB_SLOT_Y + 1, PANEL_STEP = 18;
    protected final Container machine;
    protected final ContainerData data, power;
    protected int playerStart;
    protected final List<UpgradeSlot> upgradeSlots = new ArrayList<>();

    protected MachineMenu(MenuType<?> type, int id, Container machine, ContainerData data) {
        super(type, id);
        this.machine = machine;
        this.data = data;
        addDataSlots(data);
        power = machine instanceof com.aof.industry.power.PowerReading.Source s ? com.aof.industry.power.PowerReading.send(s) : new net.minecraft.world.inventory.SimpleContainerData(com.aof.industry.power.PowerReading.SIZE);
        addDataSlots(power);
    }

    /** What the fuel panel shows. */
    public com.aof.industry.power.PowerReading power() { return com.aof.industry.power.PowerReading.read(power); }

    protected void addUpgradeSlots(int firstSlot, Upgrade... kinds) {
        for (int i = 0; i < kinds.length; i++) {
            UpgradeSlot s = new UpgradeSlot(this, machine, firstSlot + i, PANEL_SLOT_X, PANEL_SLOT_Y + i * PANEL_STEP, kinds[i]);
            upgradeSlots.add(s);
            addSlot(s);
        }
    }
    public List<UpgradeSlot> upgradeSlots() { return upgradeSlots; }

    protected void addPlayerInventory(Inventory inv) {
        playerStart = slots.size();
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
    }

    @Override public boolean stillValid(Player p) { return machine.stillValid(p); }

    /** Machine slots that a shift-clicked stack may go to, in order of preference (only active, fitting ones). */
    protected abstract List<Slot> shiftTargets(ItemStack stack);

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot from = slots.get(index);
        if (!from.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = from.getItem(), before = stack.copy();
        if (index < playerStart) {
            if (!moveItemStackTo(stack, playerStart, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            boolean moved = false;
            for (Slot t : shiftTargets(stack)) {
                int i = slots.indexOf(t);
                if (moveItemStackTo(stack, i, i + 1, false)) moved = true;
                if (stack.isEmpty()) break;
            }
            if (!moved) {
                int hot = playerStart + 27;
                if (index < hot ? !moveItemStackTo(stack, hot, slots.size(), false) : !moveItemStackTo(stack, playerStart, hot, false)) return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) from.setByPlayer(ItemStack.EMPTY); else from.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        from.onTake(player, stack);
        return before;
    }

    /** An upgrade slot in the side panel: one kind, up to its cap. */
    public static final class UpgradeSlot extends Slot {
        public final Upgrade kind;
        UpgradeSlot(MachineMenu menu, Container c, int i, int x, int y, Upgrade kind) { super(c, i, x, y); this.kind = kind; }
        @Override public boolean mayPlace(ItemStack s) { return kind.is(s); }
        @Override public int getMaxStackSize() { return kind.max; }
        @Override public int getMaxStackSize(ItemStack s) { return kind.max; }
    }

    /** Set on the client copy only. */
    protected boolean clientSide;
    public boolean isClientSide() { return clientSide; }
}
