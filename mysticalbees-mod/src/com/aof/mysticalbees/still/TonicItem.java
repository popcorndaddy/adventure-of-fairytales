package com.aof.mysticalbees.still;

import com.aof.mysticalbees.still.TonicRules.Tonic;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/** A tonic from the Nectar Still, drunk like a potion, or the splash form, thrown like one. Which tonic is in its NBT. */
public class TonicItem extends Item {
    public static final String TAG = "Tonic";
    public final boolean splash;

    public TonicItem(boolean splash) {
        super(new Item.Properties().stacksTo(TonicRules.STACK_CAP));
        this.splash = splash;
    }

    public static Tonic tonic(ItemStack stack) {
        return stack.hasTag() ? Tonic.byId(stack.getTag().getString(TAG)) : null;
    }

    public static ItemStack of(Tonic t, boolean splash) {
        ItemStack s = new ItemStack(splash ? Still.SPLASH_TONIC.get() : Still.TONIC.get());
        s.getOrCreateTag().putString(TAG, t.id);
        return s;
    }

    @Override public Component getName(ItemStack stack) {
        Tonic t = tonic(stack);
        return Component.translatable("item.mysticalbees." + (splash ? "splash_tonic." : "tonic.") + (t == null ? "empty" : t.id));
    }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        Tonic t = tonic(stack);
        if (t == null) return;
        // laid out like a vanilla potion: each effect in blue with its level and time; world tonics say what they do
        var effects = TonicEffects.effects(t, t.seconds * 20);
        for (var e : effects) {
            net.minecraft.network.chat.MutableComponent line = Component.translatable(e.getDescriptionId());
            if (e.getAmplifier() > 0) line = Component.translatable("potion.withAmplifier", line, Component.translatable("potion.potency." + e.getAmplifier()));
            line = Component.translatable("potion.withDuration", line, net.minecraft.world.effect.MobEffectUtil.formatDuration(e, splash ? 0.75F : 1.0F));
            tip.add(line.withStyle(ChatFormatting.BLUE));
        }
        if (effects.isEmpty()) tip.add(Component.translatable("tooltip.mysticalbees.tonic." + t.id).withStyle(t.world ? ChatFormatting.GRAY : ChatFormatting.BLUE));
        String extra = "tooltip.mysticalbees.tonic." + t.id + ".extra";   // what its own effect does, in plain words
        if (net.minecraft.locale.Language.getInstance().has(extra)) tip.add(Component.translatable(extra).withStyle(ChatFormatting.GRAY));
    }

    @Override public UseAnim getUseAnimation(ItemStack stack) { return splash ? UseAnim.NONE : UseAnim.DRINK; }
    @Override public int getUseDuration(ItemStack stack) { return splash ? 0 : 32; }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        Tonic t = tonic(stack);
        if (t == null) return InteractionResultHolder.pass(stack);
        if (!splash) return t.world ? InteractionResultHolder.pass(stack) : ItemUtils.startUsingInstantly(level, p, hand);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        if (!level.isClientSide) {
            ThrownTonic thrown = new ThrownTonic(level, p);
            thrown.setItem(stack);
            thrown.shootFromRotation(p, p.getXRot(), p.getYRot(), -20.0F, 0.5F, 1.0F);
            level.addFreshEntity(thrown);
        }
        p.awardStat(Stats.ITEM_USED.get(this));
        if (!p.getAbilities().instabuild) stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        Tonic t = tonic(stack);
        if (!level.isClientSide && t != null) TonicEffects.drink(t, who, t.seconds * 20);
        if (who instanceof ServerPlayer sp) sp.awardStat(Stats.ITEM_USED.get(this));
        if (who instanceof Player p && p.getAbilities().instabuild) return stack;
        stack.shrink(1);
        if (stack.isEmpty()) return new ItemStack(Items.GLASS_BOTTLE);
        if (who instanceof Player p && !p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
        return stack;
    }
}
