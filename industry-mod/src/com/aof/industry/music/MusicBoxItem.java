package com.aof.industry.music;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * A music box you carry. It plays the cylinder inside it while it's in your hand or hotbar; people near you hear it when you hold it. Hold a
 * cylinder over it in the inventory and right-click to put it in, right-click it with nothing to take it out; in the hand, right-click stops
 * and starts it, and sneaking takes the cylinder out. What plays is worked out by each client (client/MusicBoxPlayer).
 */
public class MusicBoxItem extends Item {
    public MusicBoxItem(Properties p) { super(p); }
    public static ItemStack cylinder(ItemStack box) { CompoundTag t = box.getTag(); return t == null || !t.contains("Cylinder") ? ItemStack.EMPTY : ItemStack.of(t.getCompound("Cylinder")); }
    /** The song it's playing, or null: empty, or stopped. */
    public static MusicCylinderItem playing(ItemStack box) { return box.getItem() instanceof MusicBoxItem && cylinder(box).getItem() instanceof MusicCylinderItem c && !box.getTag().getBoolean("Stopped") ? c : null; }
    public static void put(ItemStack box, ItemStack c) { CompoundTag t = box.getOrCreateTag(); t.remove("Stopped"); if (c.isEmpty()) { t.remove("Cylinder"); if (t.isEmpty()) box.setTag(null); } else t.put("Cylinder", c.copyWithCount(1).save(new CompoundTag())); }

    /** The cursor's cylinder onto the box. */
    @Override public boolean overrideOtherStackedOnMe(ItemStack box, ItemStack held, Slot slot, ClickAction how, Player p, SlotAccess cursor) {
        if (how != ClickAction.SECONDARY || !slot.allowModification(p)) return false;
        ItemStack in = cylinder(box);
        if (held.isEmpty()) { if (in.isEmpty()) return false; put(box, ItemStack.EMPTY); cursor.set(in); p.playSound(SoundEvents.ITEM_FRAME_REMOVE_ITEM, .6f, 1.4f); return true; }
        if (!(held.getItem() instanceof MusicCylinderItem) || held.getCount() != 1) return false;
        put(box, held); cursor.set(in); p.playSound(SoundEvents.ITEM_FRAME_ADD_ITEM, .6f, 1.4f); return true;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack box = p.getItemInHand(h), in = cylinder(box); if (in.isEmpty()) return InteractionResultHolder.pass(box);
        if (!l.isClientSide) {
            if (p.isSecondaryUseActive()) { put(box, ItemStack.EMPTY); net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(p, in); }
            else { boolean stop = !box.getTag().getBoolean("Stopped"); if (stop) box.getTag().putBoolean("Stopped", true); else box.getTag().remove("Stopped"); p.displayClientMessage(Component.translatable("item.aof_industry.music_box." + (stop ? "stopped" : "playing"), Component.translatable("music.aof_industry." + ((MusicCylinderItem) in.getItem()).song)), true); }
        }
        return InteractionResultHolder.sidedSuccess(box, l.isClientSide);
    }
    /** Starting and stopping it isn't picking up something else. */
    @Override public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean moved) { return moved || !a.is(b.getItem()); }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        ItemStack in = cylinder(s); tip.add(in.getItem() instanceof MusicCylinderItem c ? Component.translatable("music.aof_industry." + c.song).withStyle(ChatFormatting.GRAY) : Component.translatable("item.aof_industry.music_box.empty").withStyle(ChatFormatting.GRAY));
    }
}
