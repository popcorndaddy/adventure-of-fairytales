package com.aof.industry.cut;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Blocks and items the full pass cut (owner, 29 Dec). Their ids stay so an old world still loads; what's left of one hands back
 * what it was made from: in the world when it's broken or after a while, in an inventory as soon as a player holds it.
 */
public class CutBlock extends Block {
    private final Supplier<List<ItemStack>> parts;
    public CutBlock(Supplier<List<ItemStack>> parts, Properties p) { super(p.randomTicks().noOcclusion()); this.parts = parts; }
    @Override public void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { l.destroyBlock(p, true); }
    @SuppressWarnings("deprecation")
    @Override public List<ItemStack> getDrops(BlockState s, LootParams.Builder b) { return copies(parts); }
    static List<ItemStack> copies(Supplier<List<ItemStack>> parts) { List<ItemStack> out = new ArrayList<>(); for (ItemStack s : parts.get()) out.add(s.copy()); return out; }

    private static void swap(ItemStack s, Level l, Entity e, Supplier<List<ItemStack>> parts, int makes) {
        if (l.isClientSide || !(e instanceof Player p) || s.isEmpty()) return;
        int n = s.getCount(); s.setCount(0);
        for (ItemStack part : copies(parts)) {
            int all = (int) Math.ceil(part.getCount() * n / (double) makes);
            while (all > 0) { int k = Math.min(all, part.getMaxStackSize()); p.getInventory().placeItemBackInInventory(part.copyWithCount(k)); all -= k; }
        }
    }
    public static class Held extends BlockItem {
        private final Supplier<List<ItemStack>> parts; private final int makes;
        public Held(Block b, Supplier<List<ItemStack>> parts, int makes) { super(b, new Item.Properties()); this.parts = parts; this.makes = makes; }
        @Override public void inventoryTick(ItemStack s, Level l, Entity e, int slot, boolean held) { swap(s, l, e, parts, makes); }
    }
    public static class HeldItem extends Item {
        private final Supplier<List<ItemStack>> parts;
        public HeldItem(Supplier<List<ItemStack>> parts) { super(new Properties()); this.parts = parts; }
        @Override public void inventoryTick(ItemStack s, Level l, Entity e, int slot, boolean held) { swap(s, l, e, parts, 1); }
    }
}
