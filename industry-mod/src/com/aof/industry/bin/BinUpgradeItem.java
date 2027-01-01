package com.aof.industry.bin;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A Capacity Upgrade ({@code trim}) or, with no trim, the Void Upgrade. Right-click a Bin with it. */
public class BinUpgradeItem extends Item {
    public final Trim trim;
    public BinUpgradeItem(Trim trim, Properties p) { super(p); this.trim = trim; }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        tip.add((trim == Trim.NONE ? Component.translatable("tooltip.aof_industry.void_upgrade") : Component.translatable("tooltip.aof_industry.capacity_upgrade", com.aof.industry.ServerConfig.SPEC.isLoaded() ? trim.times() : 1 << trim.ordinal())).withStyle(ChatFormatting.GRAY));
    }
}
