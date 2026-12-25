package com.aof.industry.runecore;

import com.aof.industry.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A pylon gem (Ch 12): set on one of the Core's four pylons, it adds its grade's room (and 63 kinds) to what the Rune Core can hold.
 * It holds nothing itself (owner, 25 Dec: "the gems themselves should not hold the items, the core does"). Better grades come from
 * the Rune Table.
 */
public class GemItem extends Item {
    public final CoreRules.Grade grade;
    public GemItem(CoreRules.Grade grade, Properties p) { super(p.stacksTo(1)); this.grade = grade; }

    public long capacity() {
        return switch (grade) {
            case ROUGH -> ServerConfig.GEM_ROUGH.get(); case CUT -> ServerConfig.GEM_CUT.get();
            case POLISHED -> ServerConfig.GEM_POLISHED.get(); case RADIANT -> ServerConfig.GEM_RADIANT.get();
        };
    }

    @Override public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.aof_industry.gem.adds", String.format("%,d", capacity()), CoreRules.KINDS).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.aof_industry.gem.tip").withStyle(ChatFormatting.DARK_GRAY));
    }
    @Override public boolean isFoil(ItemStack s) { return grade == CoreRules.Grade.RADIANT; }
}
