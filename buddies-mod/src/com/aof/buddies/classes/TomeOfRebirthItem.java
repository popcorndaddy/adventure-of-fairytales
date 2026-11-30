package com.aof.buddies.classes;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Read it to choose a new path. It's used up only when you actually pick a different class. */
public class TomeOfRebirthItem extends Item {
    public TomeOfRebirthItem() { super(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        if (p instanceof ServerPlayer sp) ClassNetwork.to(sp, new ClassNetwork.Open(false, true));
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand), level.isClientSide);
    }

    @Override public boolean isFoil(ItemStack s) { return true; }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> tips, TooltipFlag f) {
        tips.add(Component.literal("Read to choose a new path.").withStyle(ChatFormatting.GRAY));
        tips.add(Component.literal("Used up only when you pick a different class.").withStyle(ChatFormatting.DARK_GRAY));
    }
}
