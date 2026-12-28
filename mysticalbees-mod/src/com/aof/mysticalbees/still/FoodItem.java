package com.aof.mysticalbees.still;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** A plain food with a line on what it does, for our dishes that come in no bowl or bottle. */
public class FoodItem extends Item {
    public FoodItem(Properties p) { super(p); }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) { tip(stack, tip); }

    /** The dish's own line, in grey, when the language has one (tooltip.mysticalbees.<name>). */
    static void tip(ItemStack stack, List<Component> tip) {
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return;
        String key = "tooltip." + id.getNamespace() + "." + id.getPath();
        if (net.minecraft.locale.Language.getInstance().has(key)) tip.add(Component.translatable(key).withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
