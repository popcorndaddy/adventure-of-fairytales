package com.aof.industry.crate;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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

import java.util.List;
import java.util.UUID;

/**
 * Moonsilver Tuning Fork: each prong takes a dye colour (fork + dye in a crafting grid; water clears both). Use it on a
 * Moonsilver crate to put the crate on that colour pair's channel; sneak-use takes the crate off its channel.
 */
public class TuningForkItem extends Item {
    public TuningForkItem(Properties p) { super(p.stacksTo(1)); }

    public static DyeColor prong(ItemStack fork, String which) {
        CompoundTag t = fork.getTag();
        return t != null && t.contains(which) ? DyeColor.byName(t.getString(which), null) : null;
    }
    public static void setProng(ItemStack fork, String which, DyeColor c) {
        if (c == null) { if (fork.getTag() != null) fork.getTag().remove(which); } else fork.getOrCreateTag().putString(which, c.getName());
    }

    /** What the fork and /aofi tune both call. Returns a message key describing the outcome. */
    public static String tune(SortingCrateBlockEntity crate, UUID owner, DyeColor a, DyeColor b) {
        if (crate.tier() != CrateTier.MOONSILVER) return "message.aof_industry.fork.not_moonsilver";
        if (a == null || b == null) return "message.aof_industry.fork.undyed";
        String dim = crate.getLevel().dimension().location().toString();
        if (!crate.tune(new ChannelStore.Key(owner, dim, a, b))) return "message.aof_industry.fork.not_empty";
        return "message.aof_industry.fork.tuned";
    }

    /** Runs before the crate's own right-click (which would open its screen). */
    @Override public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext c) { return useOn(c); }

    @Override public InteractionResult useOn(UseOnContext c) {
        Level level = c.getLevel();
        if (!(level.getBlockEntity(c.getClickedPos()) instanceof SortingCrateBlockEntity crate)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        Player p = c.getPlayer();
        String msg;
        if (p != null && p.isSecondaryUseActive()) {
            msg = crate.channel() == null ? "message.aof_industry.fork.not_tuned" : crate.tune(null) ? "message.aof_industry.fork.untuned" : "message.aof_industry.fork.not_empty";
        } else {
            msg = tune(crate, p == null ? null : p.getUUID(), prong(c.getItemInHand(), "ProngA"), prong(c.getItemInHand(), "ProngB"));
        }
        boolean ok = msg.endsWith("tuned");
        level.playSound(null, c.getClickedPos(), ok ? com.aof.industry.Registry.FORK_TUNE.get() : SoundEvents.AMETHYST_BLOCK_HIT, SoundSource.BLOCKS, 1f, ok ? 1f : 0.8f);
        if (p != null) p.displayClientMessage(Component.translatable(msg, colour(prong(c.getItemInHand(), "ProngA")), colour(prong(c.getItemInHand(), "ProngB"))), true);
        return InteractionResult.CONSUME;
    }

    static Component colour(DyeColor d) { return d == null ? Component.translatable("tooltip.aof_industry.fork.undyed") : Component.translatable("color.minecraft." + d.getName()); }

    @Override public void appendHoverText(ItemStack s, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.aof_industry.fork.channel", colour(prong(s, "ProngA")), colour(prong(s, "ProngB"))).withStyle(ChatFormatting.GRAY));
        t.add(Component.translatable("tooltip.aof_industry.fork.use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
