package com.aof.industry.blueprint;

import com.aof.industry.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Blueprint Quill (spec, piece 2): right-click a block for the first corner and another for the second; the box shows as an
 * outline. Then right-click a Blueprint Table holding a Blank Blueprint to draw what's inside. Sneak-right-click clears it.
 */
public class BlueprintQuillItem extends Item {
    public BlueprintQuillItem(Properties p) { super(p); }

    @Nullable public static BlockPos corner(ItemStack s, String which) {
        CompoundTag t = s.getTag(); return t != null && t.contains(which) ? BlockPos.of(t.getLong(which)) : null;
    }
    /** {x0, y0, z0, sx, sy, sz}, or null without both corners or when it's too big. */
    @Nullable public static int[] box(ItemStack s) {
        BlockPos a = corner(s, "A"), b = corner(s, "B"); if (a == null || b == null) return null;
        return BlueprintRules.box(new int[]{a.getX(), a.getY(), a.getZ()}, new int[]{b.getX(), b.getY(), b.getZ()}, ServerConfig.BLUEPRINT_LARGEST.get());
    }
    public static void clear(ItemStack s) { CompoundTag t = s.getTag(); if (t != null) { t.remove("A"); t.remove("B"); } }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (!p.isSecondaryUseActive()) return InteractionResultHolder.pass(s);
        clear(s); p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.cleared"), true);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer(); ItemStack s = c.getItemInHand(); if (p == null) return InteractionResult.PASS;
        if (p.isSecondaryUseActive()) { clear(s); p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.cleared"), true); return InteractionResult.sidedSuccess(c.getLevel().isClientSide); }
        BlockPos at = c.getClickedPos();
        BlockPos a = corner(s, "A"), b = corner(s, "B");
        if (a == null || b != null) {
            clear(s); s.getOrCreateTag().putLong("A", at.asLong());
            p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.first", at.getX(), at.getY(), at.getZ()), true);
        } else {
            int most = ServerConfig.BLUEPRINT_LARGEST.get();
            if (BlueprintRules.box(new int[]{a.getX(), a.getY(), a.getZ()}, new int[]{at.getX(), at.getY(), at.getZ()}, most) == null) {
                p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.too_big", most).withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            s.getOrCreateTag().putLong("B", at.asLong());
            int[] box = box(s);
            p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.second", box[3], box[4], box[5]), true);
        }
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }
    @Override public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        int[] box = box(s);
        if (box != null) tip.add(Component.translatable("item.aof_industry.blueprint_quill.box", box[3], box[4], box[5]).withStyle(ChatFormatting.GRAY));
        else if (corner(s, "A") != null) tip.add(Component.translatable("item.aof_industry.blueprint_quill.one").withStyle(ChatFormatting.GRAY));
    }
}
