package com.aof.buddies.book;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Open it to read your notes. The server writes the pages (it knows what you've met), the client draws them. */
public class BookOfCreaturesItem extends Item {
    public BookOfCreaturesItem() { super(new Item.Properties().stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        if (p instanceof ServerPlayer sp) BookNetwork.open(sp);
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> tips, TooltipFlag f) {
        tips.add(Component.translatable("tooltip.aof_buddies.book_of_creatures").withStyle(ChatFormatting.GRAY));
    }
}
