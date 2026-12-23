package com.aof.industry.machine;

import com.aof.industry.Registry;
import com.aof.industry.heat.EmberBoilerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The screen of the Hearth Smelter and the Ember Generator (walkthrough, 23 Dec: only these two machines have one). The smelter: a row
 * of inputs over a row of results (one pair a lane), the fuel slot (hidden while a generator or rotation powers it) and the Auto-output
 * switch. The generator: its fuel slot and how many machines it heats. Both have an upgrade tab on the right that opens and closes from a
 * small icon, holding the upgrade slots.
 */
public class MachineMenu extends AbstractContainerMenu {
    public static final int SMELTER = 0, GENERATOR = 1, DATA = 11;
    /** Data: 0 fire left (per mille), 1 flags (1 auto-output, 2 powered by a generator or rotation, 4 burning), 2-8 lane progress (per
     *  mille), 9 machines heated, 10 lanes. */
    public static final int FIRE = 0, FLAGS = 1, LANE = 2, HEATED = 9, LANES = 10;
    public final BlockPos pos;
    public final int kind, lanes;
    public final ContainerData data;
    private final Container box;
    private final int machineSlots;
    /** Client only: whether the upgrade tab is open (its slots hide while it's shut). */
    public boolean tabOpen;
    private final boolean client;

    public MachineMenu(int id, Inventory inv, MachineBlockEntity be) {
        this(id, inv, be.getBlockPos(), be instanceof EmberBoilerBlockEntity ? GENERATOR : SMELTER,
                be instanceof HearthSmelterBlockEntity s ? s.lanes() : 0, be, data(be), false);
    }
    public static MachineMenu client(int id, Inventory inv, FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos(); int kind = buf.readByte(), lanes = buf.readByte();
        return new MachineMenu(id, inv, pos, kind, lanes, new SimpleContainer(kind == GENERATOR ? EmberBoilerBlockEntity.SIZE : HearthSmelterBlockEntity.SIZE), new SimpleContainerData(DATA), true);
    }
    /** What the client needs before the menu opens. */
    public static void write(MachineBlockEntity be, FriendlyByteBuf buf) {
        buf.writeBlockPos(be.getBlockPos()); buf.writeByte(be instanceof EmberBoilerBlockEntity ? GENERATOR : SMELTER);
        buf.writeByte(be instanceof HearthSmelterBlockEntity s ? s.lanes() : 0);
    }

    private MachineMenu(int id, Inventory inv, BlockPos pos, int kind, int lanes, Container box, ContainerData data, boolean client) {
        super(Registry.MACHINE_MENU.get(), id);
        this.pos = pos; this.kind = kind; this.lanes = lanes; this.box = box; this.data = data; this.client = client;
        if (kind == SMELTER) {
            int x0 = laneX(lanes);
            for (int l = 0; l < lanes; l++) addSlot(new Part(box, HearthSmelterBlockEntity.IN + l, x0 + l * 18, 18, Part.INPUT));
            for (int l = 0; l < lanes; l++) addSlot(new Part(box, HearthSmelterBlockEntity.OUT + l, x0 + l * 18, 56, Part.OUTPUT));
            addSlot(new Part(box, HearthSmelterBlockEntity.FUEL, 8, 56, Part.FUEL));
            addSlot(new Part(box, HearthSmelterBlockEntity.UPG, 186, 28, Part.UPGRADE));
            addSlot(new Part(box, HearthSmelterBlockEntity.UPG + 1, 186, 48, Part.UPGRADE));
        } else {
            addSlot(new Part(box, EmberBoilerBlockEntity.FUEL, 80, 53, Part.FUEL));
            addSlot(new Part(box, EmberBoilerBlockEntity.UPG, 186, 28, Part.UPGRADE));
        }
        machineSlots = slots.size();
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 8 + c * 18, 84 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
        addDataSlots(data);
    }
    /** Where the first lane sits: the lanes are centred in the space right of the fuel slot. */
    public static int laneX(int lanes) { return 34 + (136 - lanes * 18) / 2; }

    /** A slot of the machine: results can't be put in; the fuel slot hides while something else powers it; upgrades hide with the tab. */
    final class Part extends Slot {
        static final int INPUT = 0, OUTPUT = 1, FUEL = 2, UPGRADE = 3;
        final int role;
        Part(Container c, int i, int x, int y, int role) { super(c, i, x, y); this.role = role; }
        @Override public boolean mayPlace(ItemStack s) { return role != OUTPUT && (client || container.canPlaceItem(getContainerSlot(), s)); }
        @Override public boolean isActive() {
            if (!client) return true;
            if (role == UPGRADE) return tabOpen;
            if (role == FUEL && kind == SMELTER) return !powered();
            return true;
        }
        @Override public int getMaxStackSize() { return role == UPGRADE ? 4 : super.getMaxStackSize(); }
    }

    private static ContainerData data(MachineBlockEntity be) {
        return new ContainerData() {
            @Override public int get(int i) {
                return switch (i) {
                    case FIRE -> be.burnPermille();
                    case FLAGS -> (be.autoOutput() ? 1 : 0) | (be.isDrivenElsewhere() ? 2 : 0) | (be.isBurning() ? 4 : 0);
                    case HEATED -> be instanceof EmberBoilerBlockEntity g ? g.heatedCount() : 0;
                    case LANES -> be instanceof HearthSmelterBlockEntity s ? s.lanes() : 0;
                    default -> i >= LANE && i < LANE + 7 && be instanceof HearthSmelterBlockEntity s ? s.lanePermille(i - LANE) : 0;
                };
            }
            @Override public void set(int i, int v) {}
            @Override public int getCount() { return DATA; }
        };
    }
    public boolean flag(int bit) { return (data.get(FLAGS) & bit) != 0; }
    public boolean powered() { return flag(2); }

    /** Button 0: the Auto-output switch. */
    @Override public boolean clickMenuButton(Player p, int id) {
        if (id == 0 && p.level().getBlockEntity(pos) instanceof MachineBlockEntity m) { m.setAutoOutput(!m.autoOutput()); return true; }
        return false;
    }

    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), was = st.copy();
        if (i < machineSlots) { if (!moveItemStackTo(st, machineSlots, slots.size(), true)) return ItemStack.EMPTY; }
        else {
            boolean moved = false;
            for (int k = 0; k < machineSlots && !st.isEmpty(); k++) {       // upgrades, then fuel, then the inputs that take it
                Slot to = slots.get(k);
                if (to instanceof Part part && part.role != Part.OUTPUT && to.mayPlace(st)) moved |= moveItemStackTo(st, k, k + 1, false);
            }
            if (!moved) return ItemStack.EMPTY;
        }
        if (st.isEmpty()) s.set(ItemStack.EMPTY); else s.setChanged();
        return was;
    }
    @Override public boolean stillValid(Player p) { return box.stillValid(p); }
}
