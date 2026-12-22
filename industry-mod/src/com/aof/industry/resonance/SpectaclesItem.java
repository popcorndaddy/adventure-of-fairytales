package com.aof.industry.resonance;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Inspector's Spectacles (the owner's pick over a monocle, 22 Dec): round wire glasses worn in the head slot. While you wear
 * them you see the workshop's hidden workings: what your Assembler reaches (outlined through walls), which way belts and arms
 * carry, and a readout of the machine or Singing Stone you look at. The work is in Spectacles (server) and SpectaclesOverlay.
 */
public class SpectaclesItem extends Item implements Equipable {
    public SpectaclesItem(Properties p) { super(p.stacksTo(1)); }

    @Override public EquipmentSlot getEquipmentSlot() { return EquipmentSlot.HEAD; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_CHAIN; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) { return swapWithEquipmentSlot(this, level, p, hand); }

    public static boolean worn(@Nullable Player p) { return p != null && p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof SpectaclesItem; }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.aof_industry.inspectors_spectacles.tip").withStyle(net.minecraft.ChatFormatting.GRAY));
    }
}
