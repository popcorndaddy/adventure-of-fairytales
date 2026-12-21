package com.aof.industry.sorting;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;

/** A six-row chest screen of what's waiting to be sorted; the screen beside it lists what can't go anywhere yet. */
public class SortingStationMenu extends ChestMenu {
    public final BlockPos pos;
    public SortingStationMenu(int id, Inventory inv, Container c, BlockPos pos) { super(Registry.SORTING_STATION_MENU.get(), id, inv, c, 6); this.pos = pos; }
    public static SortingStationMenu client(int id, Inventory inv, FriendlyByteBuf buf) { return new SortingStationMenu(id, inv, new SimpleContainer(54), buf.readBlockPos()); }
}
