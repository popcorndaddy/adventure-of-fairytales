package com.aof.industry.machine;

import com.aof.industry.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static com.aof.industry.machine.MechanicalPressBlockEntity.*;

/** The press screen: three inputs, the die, fuel, one output, and Speed, Efficiency and Auto-output in the panel. */
public final class PressMenu extends MachineMenu {
    public static final int IN_X = 31, IN_Y = 21, DIE_X = 49, DIE_Y = 39, FUEL_X = 11, FUEL_Y = 39, OUT_X = 131, OUT_Y = 31;
    private final List<Slot> ins = new ArrayList<>();
    private final Slot die, fuel;

    public PressMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, new SimpleContainer(SIZE), new SimpleContainerData(2));
        clientSide = true;
    }

    public PressMenu(int id, Inventory inv, Container c, ContainerData data) {
        super(Registry.PRESS_MENU.get(), id, c, data);
        checkContainerSize(c, SIZE);
        for (int i = 0; i < 3; i++) ins.add(addSlot(new Slot(c, IN + i, IN_X + i * 18, IN_Y)));
        die = addSlot(new Slot(c, DIE, DIE_X, DIE_Y) {
            @Override public boolean mayPlace(ItemStack s) { return s.is(DIES); }
            @Override public int getMaxStackSize() { return 1; } });
        fuel = addSlot(new Slot(c, FUEL, FUEL_X, FUEL_Y) { @Override public boolean mayPlace(ItemStack s) { return c.canPlaceItem(FUEL, s); } });
        addSlot(new Slot(c, OUT, OUT_X, OUT_Y) { @Override public boolean mayPlace(ItemStack s) { return false; } });
        addUpgradeSlots(6, Upgrade.SPEED, Upgrade.EFFICIENCY, Upgrade.OUTPUT);
        addPlayerInventory(inv);
    }

    public int burn() { return data.get(0); }
    public int progress() { return data.get(1); }

    /** Upgrades to the panel, dies to the die slot; fuel to the fire-box unless ember dust is waiting for it. */
    @Override protected List<Slot> shiftTargets(ItemStack s) {
        List<Slot> t = new ArrayList<>();
        for (UpgradeSlot u : upgradeSlots) if (u.mayPlace(s)) t.add(u);
        if (!t.isEmpty()) return t;
        if (s.is(DIES)) { t.add(die); return t; }
        boolean dustWaiting = false;
        for (Slot in : ins) if (in.getItem().is(Registry.EMBER_DUST.get())) dustWaiting = true;
        boolean fuelFirst = MachineBlockEntity.burnTime(s) > 0 && !dustWaiting;
        if (fuelFirst) t.add(fuel);
        t.addAll(ins);
        if (!fuelFirst && MachineBlockEntity.burnTime(s) > 0) t.add(fuel);
        return t;
    }
}
