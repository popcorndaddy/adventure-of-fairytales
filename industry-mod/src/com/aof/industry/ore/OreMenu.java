package com.aof.industry.ore;

import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.MachineMenu;
import com.aof.industry.machine.Upgrade;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static com.aof.industry.ore.OreMachineBlockEntity.*;

/** The screen the Crusher (one result) and the Sifter (two) share, laid out like a furnace. */
public final class OreMenu extends MachineMenu {
    public static final int IN_X = 49, IN_Y = 17, FUEL_X = 49, FUEL_Y = 53, OUT_X = 109, OUT_Y = 35;
    public final int outs;
    private final Slot in, fuel;

    public static OreMenu client(MenuType<?> type, int id, Inventory inv, int outs) {
        OreMenu m = new OreMenu(type, id, inv, new SimpleContainer(size(outs)), new SimpleContainerData(2), outs);
        m.clientSide = true;
        return m;
    }
    public OreMenu(MenuType<?> type, int id, Inventory inv, Container c, ContainerData data, int outs) {
        super(type, id, c, data);
        this.outs = outs;
        checkContainerSize(c, size(outs));
        in = addSlot(new Slot(c, IN, IN_X, IN_Y));
        fuel = addSlot(new Slot(c, FUEL, FUEL_X, FUEL_Y) { @Override public boolean mayPlace(ItemStack s) { return MachineBlockEntity.burnTime(s) > 0; } });
        for (int i = 0; i < outs; i++) addSlot(new Slot(c, OUT + i, outX(i), OUT_Y) { @Override public boolean mayPlace(ItemStack s) { return false; } });
        addUpgradeSlots(upg(outs), Upgrade.SPEED, Upgrade.EFFICIENCY, Upgrade.OUTPUT);
        addPlayerInventory(inv);
    }
    /** Two results sit closer together, clear of the fuel gauge. */
    public int outX(int i) { return outs == 1 ? OUT_X : 103 + i * 27; }
    public int burn() { return data.get(0); }
    public int progress() { return data.get(1); }

    @Override protected List<Slot> shiftTargets(ItemStack s) {
        List<Slot> t = new ArrayList<>();
        for (UpgradeSlot u : upgradeSlots) if (u.mayPlace(s)) t.add(u);
        if (!t.isEmpty()) return t;
        if (MachineBlockEntity.burnTime(s) > 0) t.add(fuel);
        else if (!(machine instanceof OreMachineBlockEntity be) || be.goesWithInputs(s)) t.add(in);
        return t;
    }
}
