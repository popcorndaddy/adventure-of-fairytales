package com.aof.mysticalbees.soul;

import com.aof.mysticalbees.combos.GhostBee;
import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Gravecaller Staff: right-click spends 5 Souls a bee to raise up to 3 ghost bees. Counts as an Iron's blood staff in the main hand. */
public class GravecallerStaff extends Item implements SetWeapon {
    public GravecallerStaff() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.SOUL; }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.STAFF_DAMAGE, SetWeapons.STAFF_SPEED);
        SetWeapons.staff(b, SetRules.SetId.SOUL);
        return b.build();
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (!(p instanceof ServerPlayer sp)) return InteractionResultHolder.success(st);
        int n = SoulRules.beesFor(Meters.souls(sp));
        if (n == 0) {
            sp.displayClientMessage(Component.translatable("message.mysticalbees.not_enough_souls"), true);
            level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 0.4f, 0.6f);
            return InteractionResultHolder.fail(st);
        }
        Meters.spendSouls(sp, n * SoulRules.STAFF_COST_PER_BEE);
        GhostBee.summon(sp.serverLevel(), sp, n, SoulRules.BEE_STING, SoulRules.BURST_TICKS);
        level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0f, 0.9f);
        p.getCooldowns().addCooldown(this, 40);
        p.swing(hand, true);
        return InteractionResultHolder.consume(st);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(com.aof.mysticalbees.client.StaffRenderer.gravecaller());
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.gravecaller_staff").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
