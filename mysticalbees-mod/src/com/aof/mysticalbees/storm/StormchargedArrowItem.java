package com.aof.mysticalbees.storm;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A normal arrow that carries a storm tag; it only chains when fired from the Stormforged Longbow. */
public class StormchargedArrowItem extends ArrowItem {
    public static final String TAG = "mysticalbees_storm";

    public StormchargedArrowItem(Properties p) { super(p); }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter) {
        AbstractArrow a = super.createArrow(level, stack, shooter);
        a.getPersistentData().putBoolean(TAG, true);
        return a;
    }

    /** Always used up, even with Infinity. */
    @Override
    public boolean isInfinite(ItemStack stack, ItemStack bow, Player player) { return false; }

    @Override
    public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.stormcharged_arrow").withStyle(ChatFormatting.GRAY));
    }
}
