package com.aof.industry.engine;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineMenu;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The Ember Engine's screen (owner, 20 Dec): one slot, for any fuel. */
public final class EngineMenu extends MachineMenu {
    public static final int FUEL_X = 80, FUEL_Y = 40;

    public EngineMenu(int id, Inventory inv, FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(1), new SimpleContainerData(1)); clientSide = true; }
    public EngineMenu(int id, Inventory inv, Container c, ContainerData data) {
        super(Registry.ENGINE_MENU.get(), id, c, data);
        addSlot(new Slot(c, 0, FUEL_X, FUEL_Y) { @Override public boolean mayPlace(ItemStack s) { return EmberEngineBlockEntity.isFuel(s); } });
        addPlayerInventory(inv);
    }
    /** How much of the piece burning now is left, out of 1000. */
    public int burn() { return data.get(0); }
    @Override protected List<Slot> shiftTargets(ItemStack s) { return slots.get(0).mayPlace(s) ? List.of(slots.get(0)) : List.of(); }
}
