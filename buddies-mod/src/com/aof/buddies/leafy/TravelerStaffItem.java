package com.aof.buddies.leafy;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Right-click one of your Leafy Travelers to switch him between Follow, Stay and Organize. */
public class TravelerStaffItem extends Item {
    public TravelerStaffItem(Properties p) { super(p.stacksTo(1)); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof LeafyTravelerEntity leafy) || !leafy.isTame() || !leafy.isOwnedBy(player)) return InteractionResult.PASS;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        LeafyTravelerEntity.Mode next = LeafyTravelerEntity.Mode.values()[(leafy.getMode().ordinal() + 1) % 3];
        leafy.setMode(next);
        leafy.playSound(SoundEvents.AZALEA_LEAVES_STEP, 1f, 1.3f);
        player.displayClientMessage(Component.translatable("message.aof_buddies.leafy.mode." + next.name().toLowerCase())
                .withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.aof_buddies.traveler_staff").withStyle(ChatFormatting.GRAY));
    }
}
