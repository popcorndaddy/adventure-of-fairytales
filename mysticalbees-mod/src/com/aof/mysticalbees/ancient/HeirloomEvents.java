package com.aof.mysticalbees.ancient;

import com.aof.mysticalbees.garden.GardenData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Heirloom Seeds (phase 6, owner 23 Dec): planted Thriving, Thriving lasts twice as long, bees still keep it up. */
public final class HeirloomEvents {
    @SubscribeEvent
    public static void planted(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getEntity() instanceof Player p) || !(e.getLevel() instanceof ServerLevel level)) return;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = p.getItemInHand(hand);
            if (held.getItem() instanceof BlockItem bi && bi.getBlock() == e.getPlacedBlock().getBlock() && Ancient.heirloom(held)) {
                GardenData.get(level).plantHeirloom(e.getPos(), level.getGameTime());
                level.sendParticles(com.aof.mysticalbees.MysticalBees.THRIVE_GLINT.get(), e.getPos().getX() + 0.5, e.getPos().getY() + 0.4,
                        e.getPos().getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.0);
                return;
            }
        }
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        if (!Ancient.heirloom(e.getItemStack())) return;
        e.getToolTip().add(1, Component.translatable("tooltip.mysticalbees.heirloom").withStyle(ChatFormatting.GOLD));
        e.getToolTip().add(2, Component.translatable("tooltip.mysticalbees.heirloom.what").withStyle(ChatFormatting.GRAY));
    }

    private HeirloomEvents() {}
}
