package com.aof.industry.crucible;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.MachineMenu;
import com.aof.industry.machine.Upgrade;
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

import static com.aof.industry.crucible.AlloyCrucibleBlockEntity.*;

/** The crucible's screen: three metals, fuel, the ingots, and the upgrade tab. */
public final class CrucibleMenu extends MachineMenu {
    public static final int IN_X = 31, IN_Y = 26, FUEL_X = 11, FUEL_Y = 44, OUT_X = 131, OUT_Y = 31;
    private final List<Slot> ins = new ArrayList<>();
    private final Slot fuel;

    public CrucibleMenu(int id, Inventory inv, FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(SIZE), new SimpleContainerData(3)); clientSide = true; }
    public CrucibleMenu(int id, Inventory inv, Container c, ContainerData data) {
        super(Registry.CRUCIBLE_MENU.get(), id, c, data);
        checkContainerSize(c, SIZE);
        for (int i = 0; i < 3; i++) ins.add(addSlot(new Slot(c, IN + i, IN_X + i * 18, IN_Y)));
        fuel = addSlot(new Slot(c, FUEL, FUEL_X, FUEL_Y) { @Override public boolean mayPlace(ItemStack s) { return c.canPlaceItem(FUEL, s); } });
        addSlot(new Slot(c, OUT, OUT_X, OUT_Y) { @Override public boolean mayPlace(ItemStack s) { return false; } });
        addUpgradeSlots(UPG, Upgrade.SPEED, Upgrade.EFFICIENCY, Upgrade.OUTPUT);
        addPlayerInventory(inv);
    }
    public int burn() { return data.get(0); }
    public int progress() { return data.get(1); }
    public boolean ready() { return data.get(2) == 1; }

    @Override protected List<Slot> shiftTargets(ItemStack s) {
        List<Slot> t = new ArrayList<>();
        for (UpgradeSlot u : upgradeSlots) if (u.mayPlace(s)) t.add(u);
        if (!t.isEmpty()) return t;
        if (MachineBlockEntity.burnTime(s) > 0) t.add(fuel);
        t.addAll(ins);
        return t;
    }
}
