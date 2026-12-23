package com.aof.industry.tank;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;
import java.util.List;

/** A tank in your hand says what it holds (it keeps it when broken) and whether it carries a Wisdom Sigil. */
public class TankItem extends BlockItem {
    public TankItem(Block b, Properties p) { super(b, p); }
    @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
        var be = s.getTagElement("BlockEntityTag");
        int cap; try { cap = TankBlockEntity.capacity(getBlock().defaultBlockState()); } catch (IllegalStateException e) { cap = 0; }   // the config loads with the world
        FluidStack fl = be != null && be.contains("TankFluid") ? FluidStack.loadFluidStackFromNBT(be.getCompound("TankFluid")) : FluidStack.EMPTY;
        if (fl.isEmpty()) tip.add(Component.translatable("tooltip.aof_industry.tank.empty", cap / 1000).withStyle(ChatFormatting.GRAY));
        else tip.add(Component.translatable("tooltip.aof_industry.tank.holds", fl.getDisplayName(), String.format("%,d", fl.getAmount()), String.format("%,d", cap)).withStyle(ChatFormatting.GRAY));
        if (TankBlockEntity.isExperience(fl)) tip.add(Component.translatable("tooltip.aof_industry.tank.levels", TankRules.levelsIn(fl.getAmount() / TankRules.MB_PER_POINT)).withStyle(ChatFormatting.GREEN));
        if (be != null && be.getBoolean("Wisdom")) tip.add(Component.translatable("tooltip.aof_industry.tank.wisdom").withStyle(ChatFormatting.DARK_GREEN));
    }
}
