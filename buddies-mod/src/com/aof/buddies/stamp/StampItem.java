package com.aof.buddies.stamp;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.util.List;

/**
 * The Stamp: inked (stamp + ink in a crafting grid) it holds 64 marks. Use it on any container to put a mark where you
 * click; Leafy leaves stamped containers alone. Sneak-use removes the mark. NBT: Ink{Colour, Glow, Left}.
 */
public class StampItem extends Item {
    public static final int CHARGES = 64;
    public StampItem(Properties p) { super(p.stacksTo(1)); }

    public static CompoundTag ink(ItemStack s) { return s.getTagElement("Ink"); }
    public static int left(ItemStack s) { CompoundTag t = ink(s); return t == null ? 0 : t.getInt("Left"); }
    public static void setInk(ItemStack s, DyeColor c, boolean glow, int left) {
        CompoundTag t = s.getOrCreateTagElement("Ink");
        t.putString("Colour", c.getName()); t.putBoolean("Glow", glow); t.putInt("Left", left);
    }
    public static DyeColor colour(ItemStack s) { CompoundTag t = ink(s); return t == null ? null : DyeColor.byName(t.getString("Colour"), null); }

    public static boolean isContainer(Level level, BlockPos p) {
        var be = level.getBlockEntity(p);
        return be != null && be.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent();
    }

    /** The grid cell (0-15 each way) a hit lands on, per {@link Mark}'s face axes. */
    public static int[] grid(BlockPos p, Direction face, Vec3 hit) {
        double x = hit.x - p.getX(), y = hit.y - p.getY(), z = hit.z - p.getZ();
        double a, b;
        switch (face.getAxis()) {
            case X -> { a = z; b = 1 - y; }
            case Z -> { a = x; b = 1 - y; }
            default -> { a = x; b = z; }
        }
        return new int[]{(int) Math.floor(Math.min(0.999, Math.max(0, a)) * 16), (int) Math.floor(Math.min(0.999, Math.max(0, b)) * 16)};
    }

    /** Puts (or moves) the mark and uses one ink. Returns false (changing nothing) when the stamp is dry. Same code as /leafy stamp. */
    public static boolean apply(ServerLevel level, BlockPos p, Direction face, int a, int b, ItemStack stamp) {
        int left = left(stamp);
        DyeColor c = colour(stamp);
        if (left <= 0 || c == null) return false;
        StampStore.get(level).put(level, p, new Mark(face, Mark.clamp(a), Mark.clamp(b), c, ink(stamp).getBoolean("Glow")));
        ink(stamp).putInt("Left", left - 1);
        return true;
    }

    /** Runs before the container's own right-click (which would open it). */
    @Override public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) { return useOn(ctx); }

    @Override public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos p = ctx.getClickedPos();
        if (!isContainer(level, p)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        ServerLevel sl = (ServerLevel) level;
        Player pl = ctx.getPlayer();
        String msg;
        if (pl != null && pl.isSecondaryUseActive()) {
            boolean had = StampStore.get(sl).at(p) != null;
            if (had) StampStore.get(sl).put(sl, p, null);
            msg = had ? "message.aof_buddies.stamp.removed" : null;
            level.playSound(null, p, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.8f, 1.2f);
        } else {
            int[] g = grid(p, ctx.getClickedFace(), ctx.getClickLocation());
            boolean ok = apply(sl, p, ctx.getClickedFace(), g[0], g[1], ctx.getItemInHand());
            msg = ok ? null : "message.aof_buddies.stamp.dry";
            level.playSound(null, p, ok ? SoundEvents.SLIME_BLOCK_PLACE : SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.7f, ok ? 1.4f : 1.0f);
        }
        if (pl != null && msg != null) pl.displayClientMessage(Component.translatable(msg), true);
        return InteractionResult.CONSUME;
    }

    @Override public boolean isBarVisible(ItemStack s) { return ink(s) != null; }
    @Override public int getBarWidth(ItemStack s) { return Math.round(13f * left(s) / CHARGES); }
    @Override public int getBarColor(ItemStack s) {
        DyeColor c = colour(s);
        if (c == null) return 0x888888;
        float[] f = c.getTextureDiffuseColors();
        return (int) (f[0] * 255) << 16 | (int) (f[1] * 255) << 8 | (int) (f[2] * 255);
    }

    @Override public void appendHoverText(ItemStack s, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.aof_buddies.stamp").withStyle(ChatFormatting.GRAY));
        DyeColor c = colour(s);
        if (c == null || left(s) <= 0) t.add(Component.translatable("tooltip.aof_buddies.stamp.dry").withStyle(ChatFormatting.DARK_GRAY));
        else t.add(Component.translatable(ink(s).getBoolean("Glow") ? "tooltip.aof_buddies.stamp.inked_glow" : "tooltip.aof_buddies.stamp.inked",
                Component.translatable("color.minecraft." + c.getName()), left(s)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
