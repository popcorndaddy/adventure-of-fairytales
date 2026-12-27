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
 * Owner, 26 Dec: a corner can be set in the air too, so you don't need a block to look at; it goes where you'd place a block
 * that far away (your reach), and the outline shows the spot before you click.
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

    /** The air spot a corner goes to when you aren't looking at a block: the block at the end of your reach. */
    public static BlockPos inTheAir(Player p) {
        double reach = p.getAttributeValue(net.minecraftforge.common.ForgeMod.BLOCK_REACH.get());
        return BlockPos.containing(p.getEyePosition().add(p.getLookAngle().scale(reach)));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (p.isSecondaryUseActive()) {
            clear(s); p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.cleared"), true);
            return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
        }
        if (level.isClientSide) return InteractionResultHolder.success(s);
        return set(s, p, inTheAir(p)) ? InteractionResultHolder.consume(s) : InteractionResultHolder.fail(s);
    }
    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer(); ItemStack s = c.getItemInHand(); if (p == null) return InteractionResult.PASS;
        if (p.isSecondaryUseActive()) { clear(s); p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.cleared"), true); return InteractionResult.sidedSuccess(c.getLevel().isClientSide); }
        if (c.getLevel().isClientSide) return InteractionResult.SUCCESS;
        return set(s, p, c.getClickedPos()) ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }
    /** Sets the next corner at {@code at}: the first, or the second if the first is set. */
    private static boolean set(ItemStack s, Player p, BlockPos at) {
        BlockPos a = corner(s, "A"), b = corner(s, "B");
        if (a == null || b != null) {
            clear(s); s.getOrCreateTag().putLong("A", at.asLong());
            p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.first", at.getX(), at.getY(), at.getZ()), true);
        } else {
            int most = ServerConfig.BLUEPRINT_LARGEST.get();
            if (BlueprintRules.box(new int[]{a.getX(), a.getY(), a.getZ()}, new int[]{at.getX(), at.getY(), at.getZ()}, most) == null) {
                p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.too_big", most).withStyle(ChatFormatting.RED), true);
                return false;
            }
            s.getOrCreateTag().putLong("B", at.asLong());
            int[] box = box(s);
            p.displayClientMessage(Component.translatable("item.aof_industry.blueprint_quill.second", box[3], box[4], box[5]), true);
        }
        return true;
    }
    @Override public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        int[] box = box(s);
        if (box != null) tip.add(Component.translatable("item.aof_industry.blueprint_quill.box", box[3], box[4], box[5]).withStyle(ChatFormatting.GRAY));
        else if (corner(s, "A") != null) tip.add(Component.translatable("item.aof_industry.blueprint_quill.one").withStyle(ChatFormatting.GRAY));
    }
}
