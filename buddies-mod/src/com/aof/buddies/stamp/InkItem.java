package com.aof.buddies.stamp;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A jar of ink in one dye colour (ink sac + dye); glow ink (+ glow ink sac) makes marks that shine in the dark. */
public class InkItem extends Item {
    public InkItem(Properties p) { super(p); }

    public static DyeColor colour(ItemStack s) { return s.getTag() == null ? null : DyeColor.byName(s.getTag().getString("Colour"), null); }
    public static boolean glow(ItemStack s) { return s.getTag() != null && s.getTag().getBoolean("Glow"); }
    public static ItemStack of(DyeColor c, boolean glow) {
        ItemStack s = new ItemStack(Stamps.INK.get());
        s.getOrCreateTag().putString("Colour", c.getName());
        if (glow) s.getOrCreateTag().putBoolean("Glow", true);
        return s;
    }

    @Override public Component getName(ItemStack s) {
        DyeColor c = colour(s);
        if (c == null) return super.getName(s);
        return Component.translatable(glow(s) ? "item.aof_buddies.ink.glow" : "item.aof_buddies.ink.coloured", Component.translatable("color.minecraft." + c.getName()));
    }
    @Override public boolean isFoil(ItemStack s) { return glow(s); }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.aof_buddies.ink").withStyle(ChatFormatting.GRAY));
    }
}
