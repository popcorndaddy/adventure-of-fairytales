package com.aof.mysticalbees.storm;

import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/** Tempest Spear: thrown like a trident, always comes back, flies faster in rain and calls lightning where it lands at full Charge. */
public class TempestSpear extends Item implements SetWeapon {
    public TempestSpear() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.STORM; }
    @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.SPEAR; }
    @Override public int getUseDuration(ItemStack s) { return 72000; }
    @Override public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState s, Level l, net.minecraft.core.BlockPos p, Player pl) { return !pl.isCreative(); }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.SPEAR_DAMAGE, SetWeapons.SPEAR_SPEED);
        return b.build();
    }

    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand hand) {
        p.startUsingItem(hand);
        return InteractionResultHolder.consume(p.getItemInHand(hand));
    }

    @Override public void releaseUsing(ItemStack st, Level level, LivingEntity who, int left) {
        if (!(who instanceof Player p) || getUseDuration(st) - left < 10) return;
        if (!level.isClientSide) {
            ThrownTempestSpear t = new ThrownTempestSpear(level, p, st);
            t.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, StormRules.spearSpeed(level.isRainingAt(p.blockPosition())), 1.0f);
            if (p.getAbilities().instabuild) t.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            level.addFreshEntity(t);
            level.playSound(null, t, SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0f, 1.0f);
            if (!p.getAbilities().instabuild) p.getInventory().removeItem(st);
        }
        p.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.tempest_spear").withStyle(ChatFormatting.AQUA));
    }
}
