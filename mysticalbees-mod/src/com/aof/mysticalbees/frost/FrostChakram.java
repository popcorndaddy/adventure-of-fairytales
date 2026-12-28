package com.aof.mysticalbees.frost;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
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

/** Frost Chakram (owner, 26 Dec: "make chakrams the main weapon"): a bladed ice ring. Fast melee hits that add Chill;
 *  right-click throws it out 12 blocks through every mob in its path and back to the hand; crouch and right-click, for
 *  40 Frost, throws it to bounce between up to 4 mobs. */
public class FrostChakram extends Item implements SetWeapon {
    public FrostChakram() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.FROST; }
    @Override public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState s, Level l, net.minecraft.core.BlockPos p, Player pl) { return !pl.isCreative(); }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.CHAKRAM_DAMAGE, SetWeapons.CHAKRAM_SPEED);
        return b.build();
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (level instanceof ServerLevel sl && p instanceof ServerPlayer sp) {
            boolean ricochet = p.isShiftKeyDown();
            if (ricochet && !FrostRules.ricochetAllowed(Meters.frost(sp))) {
                sp.displayClientMessage(Component.translatable("message.mysticalbees.not_enough_frost_ricochet"), true);
                return InteractionResultHolder.fail(st);
            }
            ThrownChakram t = ThrownChakram.throwFrom(sl, sp, st, hand, ricochet);
            if (t == null) return InteractionResultHolder.fail(st);
            if (ricochet && t.ricocheting()) Meters.spendFrost(sp, FrostRules.RICOCHET_COST);
            sl.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 0.9f, 1.4f);
            if (!p.getAbilities().instabuild) p.setItemInHand(hand, ItemStack.EMPTY);
        }
        p.awardStat(Stats.ITEM_USED.get(this));
        p.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.frost_chakram").withStyle(ChatFormatting.AQUA));
    }
}
