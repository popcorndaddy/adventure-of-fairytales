package com.aof.industry.anvil;

import com.aof.industry.anim.AnvilWork;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** The Artificer's Hammer and its two better tiers: they strike the Artificer's Anvil. Also a weak weapon. */
public class HammerItem extends Item {
    private final AnvilWork.Hammer tier;
    private final Multimap<Attribute, AttributeModifier> attributes;

    public HammerItem(AnvilWork.Hammer tier, Properties p) {
        super(p.durability(tier.uses));
        this.tier = tier;
        attributes = ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Hammer", 3.0 + tier.ordinal(), AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Hammer", -3.0, AttributeModifier.Operation.ADDITION));
    }
    public AnvilWork.Hammer tier() { return tier; }

    @Override public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND ? attributes : super.getDefaultAttributeModifiers(slot);
    }
    @Override public boolean isValidRepairItem(ItemStack self, ItemStack with) { return false; }

    @Override public void appendHoverText(ItemStack stack, Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("tooltip.aof_industry.hammer").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("tooltip.aof_industry.hammer." + tier.name().toLowerCase(java.util.Locale.ROOT)).withStyle(ChatFormatting.DARK_GRAY));
    }
}
