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

import static com.aof.industry.machine.HearthSmelterBlockEntity.*;

/**
 * Two layouts on one menu: the plain furnace layout while the smelter has one lane, and five columns once Parallel
 * upgrades add lanes (or a side lane still holds items after upgrades come out, so nothing is ever stranded).
 */
public final class SmelterMenu extends MachineMenu {
    public static final int A_IN_X = 56, A_IN_Y = 17, A_FUEL_Y = 53, A_OUT_X = 116, A_OUT_Y = 35;
    public static final int B_X = 37, B_STEP = 22, B_IN_Y = 15, B_OUT_Y = 53, B_FUEL_X = 10, B_FUEL_Y = 35;
    private final List<Slot> laneInB = new ArrayList<>(), laneOutB = new ArrayList<>();
    private Slot inA, outA, fuelA, fuelB;

    public SmelterMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, new SimpleContainer(SIZE), new SimpleContainerData(2 + MAX_LANES));
        clientSide = true;
    }

    public SmelterMenu(int id, Inventory inv, Container c, ContainerData data) {
        super(Registry.SMELTER_MENU.get(), id, c, data);
        checkContainerSize(c, SIZE);
        inA = addSlot(new Slot(c, IN, A_IN_X, A_IN_Y) { @Override public boolean isActive() { return !columns(); } });
        fuelA = addSlot(new Slot(c, FUEL, A_IN_X, A_FUEL_Y) {
            @Override public boolean isActive() { return !columns(); }
            @Override public boolean mayPlace(ItemStack s) { return c.canPlaceItem(FUEL, s); } });
        outA = addSlot(new Slot(c, OUT, A_OUT_X, A_OUT_Y) {
            @Override public boolean isActive() { return !columns(); }
            @Override public boolean mayPlace(ItemStack s) { return false; } });
        for (int l = 0; l < MAX_LANES; l++) {
            final int lane = l;
            laneInB.add(addSlot(new Slot(c, IN + l, B_X + l * B_STEP, B_IN_Y) { @Override public boolean isActive() { return columns() && laneShown(lane); } }));
            laneOutB.add(addSlot(new Slot(c, OUT + l, B_X + l * B_STEP, B_OUT_Y) {
                @Override public boolean isActive() { return columns() && laneShown(lane); }
                @Override public boolean mayPlace(ItemStack s) { return false; } }));
        }
        fuelB = addSlot(new Slot(c, FUEL, B_FUEL_X, B_FUEL_Y) {
            @Override public boolean isActive() { return columns(); }
            @Override public boolean mayPlace(ItemStack s) { return c.canPlaceItem(FUEL, s); } });
        addUpgradeSlots(UPG, Upgrade.SPEED, Upgrade.PARALLEL, Upgrade.EFFICIENCY, Upgrade.OUTPUT);
        addPlayerInventory(inv);
        net.minecraft.world.level.Level lvl = inv.player.level();
        smeltable = st -> lvl.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, new SimpleContainer(st), lvl).isPresent();
    }

    public int lanes() { return Math.max(1, data.get(1)); }
    public int burn() { return data.get(0); }
    public int progress(int lane) { return data.get(2 + lane); }
    public boolean laneShown(int lane) { return lane < lanes() || !machine.getItem(IN + lane).isEmpty() || !machine.getItem(OUT + lane).isEmpty(); }
    /** The five-column layout: several lanes, or a side lane still holding something. */
    public boolean columns() {
        if (lanes() > 1) return true;
        for (int l = 1; l < MAX_LANES; l++) if (!machine.getItem(IN + l).isEmpty() || !machine.getItem(OUT + l).isEmpty()) return true;
        return false;
    }

    /** Like a vanilla furnace: upgrades to the panel, smeltables to the lanes, otherwise fuel to the fire-box. */
    @Override protected List<Slot> shiftTargets(ItemStack s) {
        List<Slot> t = new ArrayList<>();
        for (UpgradeSlot u : upgradeSlots) if (u.mayPlace(s)) t.add(u);
        if (!t.isEmpty()) return t;
        if (smeltable != null && smeltable.test(s)) {
            if (columns()) for (int l = 0; l < lanes(); l++) t.add(laneInB.get(l)); else t.add(inA);
        } else if (machine.canPlaceItem(FUEL, s)) t.add(columns() ? fuelB : fuelA);
        return t;
    }

    /** Set by the block entity side (server) and by the screen (client) so both route shift-clicks the same way. */
    public java.util.function.Predicate<ItemStack> smeltable;
}
