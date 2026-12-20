package com.aof.industry.pouch;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** The Parts Pouch (Chapter 1): 9 slots that only take parts (the aof_industry:parts tag). Right-click to open it. */
public class PartsPouchItem extends Item {
    public PartsPouchItem(Properties p) { super(p.stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (p instanceof ServerPlayer sp) {
            net.minecraftforge.network.NetworkHooks.openScreen(sp,
                    new SimpleMenuProvider((id, inv, pl) -> new PouchMenu(id, inv, hand), stack.getHoverName()),
                    buf -> buf.writeEnum(hand));
            level.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.6f, 1.2f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        int n = PouchMenu.count(s);
        tip.add(Component.translatable("tooltip.aof_industry.pouch").withStyle(net.minecraft.ChatFormatting.GRAY));
        if (n > 0) tip.add(Component.translatable("tooltip.aof_industry.pouch.holds", n).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }
}
