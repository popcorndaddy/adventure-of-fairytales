package com.aof.industry.heat;

import com.aof.industry.Registry;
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

/** The boiler's screen: one fuel slot under a flame, how many machines it's heating, and an Efficiency slot. */
public final class BoilerMenu extends MachineMenu {
    public static final int FUEL_X = 80, FUEL_Y = 53;

    public BoilerMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, new SimpleContainer(EmberBoilerBlockEntity.SIZE), new SimpleContainerData(3));
        clientSide = true;
    }

    public BoilerMenu(int id, Inventory inv, Container c, ContainerData data) {
        super(Registry.BOILER_MENU.get(), id, c, data);
        checkContainerSize(c, EmberBoilerBlockEntity.SIZE);
        addSlot(new Slot(c, EmberBoilerBlockEntity.FUEL, FUEL_X, FUEL_Y) { @Override public boolean mayPlace(ItemStack s) { return c.canPlaceItem(EmberBoilerBlockEntity.FUEL, s); } });
        addUpgradeSlots(EmberBoilerBlockEntity.UPG, Upgrade.EFFICIENCY);
        addPlayerInventory(inv);
    }

    public int burn() { return data.get(0); }
    public int heating() { return data.get(1); }
    public int machines() { return data.get(2); }

    @Override protected List<Slot> shiftTargets(ItemStack s) {
        List<Slot> t = new ArrayList<>();
        for (Slot u : upgradeSlots) if (u.mayPlace(s)) t.add(u);
        if (slots.get(0).mayPlace(s)) t.add(slots.get(0));
        return t;
    }
}
