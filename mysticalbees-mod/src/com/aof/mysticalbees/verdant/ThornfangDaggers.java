package com.aof.mysticalbees.verdant;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
import java.util.UUID;

/** Thornfang Daggers (owner, 26 Dec: dual daggers with green blades): one item that holds a dagger in
 *  each hand, so the off hand must stay empty. Very fast, 1 block less reach than anything else, swings alternate hands, every
 *  fourth hit roots the target. Right-click, for 30 Bloom: Vine Lunge. */
public class ThornfangDaggers extends Item implements SetWeapon {
    private static final UUID REACH = UUID.fromString("7d1f9a42-3c5e-4b8a-9e21-6f0c4d2b8a71");

    public ThornfangDaggers() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.VERDANT; }
    @Override public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState s, Level l, net.minecraft.core.BlockPos p, Player pl) { return !pl.isCreative(); }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.DAGGER_DAMAGE, SetWeapons.DAGGER_SPEED);
        b.put(net.minecraftforge.common.ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH, "Weapon modifier", VerdantRules.DAGGER_REACH, AttributeModifier.Operation.ADDITION));
        return b.build();
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(st);
        if (p instanceof ServerPlayer sp) {
            if (!VerdantRules.lungeAllowed(Meters.bloom(sp))) {
                sp.displayClientMessage(Component.translatable("message.mysticalbees.not_enough_bloom_lunge"), true);
                return InteractionResultHolder.fail(st);
            }
            VerdantAbilities.lunge(sp);
        }
        p.getCooldowns().addCooldown(this, VerdantRules.LUNGE_COOLDOWN_TICKS);
        p.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.thornfang_daggers").withStyle(ChatFormatting.GREEN));
    }
}
