package com.aof.mysticalbees.ember;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetEnchants;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.blakebr0.mysticalagriculture.item.tool.EssenceAxeItem;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Map;

/** Ember Greataxe (owner, 26 Dec): a giant double-sided axe whose every hit sets the target alight. Hold right-click to
 *  wind up (at least half a second), then let go to spin all the way round, burning everything within 3.5 blocks, for
 *  30 Heat. It is still an axe, so it strips logs and breaks wood like one. The body animation is AxeMotion. */
public class EmberAxe extends EssenceAxeItem implements SetWeapon {
    static final Map<net.minecraft.world.item.enchantment.Enchantment, Integer> ENCHANTS = Map.of(
            net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 5, net.minecraft.world.item.enchantment.Enchantments.MOB_LOOTING, 3);
    static final int USE_TICKS = 72000;

    public EmberAxe() { super(SetWeapons.TOOL, SetArmor.TIER, SetArmor.SLOTS); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.EMBER; }
    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> m = super.getAttributeModifiers(slot, stack);
        return slot == EquipmentSlot.MAINHAND ? SetWeapons.rebase(m, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.AXE_DAMAGE, SetWeapons.AXE_SPEED) : m;
    }

    @Override public int getUseDuration(ItemStack st) { return USE_TICKS; }
    @Override public UseAnim getUseAnimation(ItemStack st) { return UseAnim.NONE; }   // the body animation is our own

    /** Right-click in the air starts the wind-up. Mystical Agriculture's augments still get their right-click first. */
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        InteractionResultHolder<ItemStack> augments = super.use(level, p, hand);
        if (augments.getResult().consumesAction()) return augments;
        ItemStack st = p.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(st);
        if (!EmberRules.spinAllowed(Meters.heat(p))) {
            if (p instanceof ServerPlayer sp) {
                sp.displayClientMessage(Component.translatable("message.mysticalbees.not_enough_heat"), true);
                level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.4f, 1.4f);
            }
            return InteractionResultHolder.fail(st);
        }
        p.startUsingItem(hand);
        if (!level.isClientSide) level.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.35f, 0.6f);
        return InteractionResultHolder.consume(st);
    }

    /** Let go: a long enough wind-up swings; a short one is cancelled and costs nothing. */
    @Override public void releaseUsing(ItemStack st, Level level, net.minecraft.world.entity.LivingEntity e, int left) {
        if (!(e instanceof ServerPlayer sp) || USE_TICKS - left < AxeMotion.MIN_HOLD) return;
        if (!Meters.spendHeat(sp, EmberRules.SPIN_COST)) return;
        EmberAbilities.startSpin(sp);
        sp.getCooldowns().addCooldown(this, EmberRules.SPIN_COOLDOWN_TICKS);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(com.aof.mysticalbees.client.AxeRenderer.ext());
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.ember_axe").withStyle(ChatFormatting.GOLD));
        super.appendHoverText(st, l, t, f);
    }
    @Override public Rarity getRarity(ItemStack st) { return Rarity.EPIC; }
    @Override public boolean isDamageable(ItemStack st) { return false; }
    @Override public void inventoryTick(ItemStack st, Level l, net.minecraft.world.entity.Entity e, int slot, boolean sel) { SetEnchants.tick(st, l, e, ENCHANTS); super.inventoryTick(st, l, e, slot, sel); }
    @Override public void onCraftedBy(ItemStack st, Level l, Player p) { SetEnchants.apply(st, ENCHANTS); super.onCraftedBy(st, l, p); }
    @Override public ItemStack getDefaultInstance() { return SetEnchants.apply(super.getDefaultInstance(), ENCHANTS); }
}
