package com.aof.industry.resonance;

import com.aof.industry.ServerConfig;
import com.aof.industry.power.PowerReading;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * A Resonance Phial carries Resonance (1,000 by default): fill it by right-clicking a Cell or the Attuner. The Rune Table and
 * sigils spend it from Ch 11. With Iron's Spells installed, drinking a full Phial gives back a third of your mana (owner's OK,
 * 22 Dec), with a short wait before the next.
 */
public class ResonancePhialItem extends Item {
    public static final String TAG = "Resonance";
    /** Set by the Iron's Spells compat: restore this share of the player's mana; false when it did nothing (already full). */
    public static BiPredicate<Player, Double> restoreMana = (p, share) -> false;
    public static boolean manaLink;   // true once the compat is in place

    public ResonancePhialItem(Properties p) { super(p.stacksTo(1)); }

    public static long capacity() { return ServerConfig.PHIAL_CAPACITY.get(); }
    public static long charge(ItemStack s) { return s.hasTag() ? s.getTag().getLong(TAG) : 0; }
    public static void setCharge(ItemStack s, long v) { if (v <= 0) { if (s.hasTag()) s.getTag().remove(TAG); } else s.getOrCreateTag().putLong(TAG, v); }

    /** Something a Phial fills from: a Cell stack or the Attuner. */
    public interface Source { long take(long amount, boolean simulate); }

    /** Tops the Phial up from source and says how full it is. */
    public static void fillFrom(ItemStack phial, Source source, Player who) {
        long room = capacity() - charge(phial);
        long got = room <= 0 ? 0 : source.take(room, false);
        if (got > 0) {
            setCharge(phial, charge(phial) + got);
            who.level().playSound(null, who.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.6f, 1.4f);
        }
        who.displayClientMessage(Component.translatable("item.aof_industry.resonance_phial.holds", PowerReading.number(charge(phial)),
                PowerReading.number(capacity())), true);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (!manaLink || charge(s) < capacity()) return InteractionResultHolder.pass(s);
        if (!level.isClientSide) {
            if (!restoreMana.test(p, ServerConfig.PHIAL_MANA_SHARE.get())) {
                p.displayClientMessage(Component.translatable("item.aof_industry.resonance_phial.mana_full"), true);
                return InteractionResultHolder.fail(s);
            }
            setCharge(s, 0);
            p.getCooldowns().addCooldown(this, ServerConfig.PHIAL_COOLDOWN.get());
            level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 1.2f);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override public boolean isBarVisible(ItemStack s) { return charge(s) > 0 && charge(s) < capacity(); }
    @Override public int getBarWidth(ItemStack s) { return Math.round(13f * charge(s) / Math.max(1, capacity())); }
    @Override public int getBarColor(ItemStack s) { return 0x9FE6F2; }

    @Override public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.aof_industry.resonance_phial.holds", PowerReading.number(charge(s)), PowerReading.number(capacity()))
                .withStyle(net.minecraft.ChatFormatting.GRAY));
        if (manaLink) tip.add(Component.translatable("item.aof_industry.resonance_phial.mana").withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
    }
}
