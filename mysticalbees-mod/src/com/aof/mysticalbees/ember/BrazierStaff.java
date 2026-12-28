package com.aof.mysticalbees.ember;

import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Brazier Staff: right-click throws a slow ember that bursts into a patch of fire. Costs no Heat; every mob it sets alight
 *  gives Heat. In the main hand it counts as an Iron's Spells fire staff. */
public class BrazierStaff extends Item implements SetWeapon {
    public BrazierStaff() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.EMBER; }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.STAFF_DAMAGE, SetWeapons.STAFF_SPEED);
        SetWeapons.staff(b, SetRules.SetId.EMBER);
        return b.build();
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            BrazierEmber.throwFrom(sl, p);
            level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.7f, 0.8f);
        }
        p.getCooldowns().addCooldown(this, EmberRules.STAFF_COOLDOWN_TICKS);
        p.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(com.aof.mysticalbees.client.StaffRenderer.brazier());
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.brazier_staff").withStyle(ChatFormatting.GOLD));
    }
    @Override public boolean isFoil(ItemStack s) { return false; }
}
