package com.aof.mysticalbees.dragon;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.SmithingTemplateItem;

import java.util.List;

/** One template a dragon type, shown in the smithing table like vanilla's Netherite Upgrade. */
public class DragonUpgradeTemplate extends SmithingTemplateItem {
    private final String kind;

    public DragonUpgradeTemplate(String kind) {
        super(Component.translatable(DragonRules.wild(kind) ? "item.mysticalbees.dragon_upgrade.applies_to_any" : "item.mysticalbees.dragon_upgrade.applies_to").withStyle(ChatFormatting.BLUE),
                Component.translatable("item.mysticalbees.dragon_upgrade." + kind + ".ingredients").withStyle(ChatFormatting.BLUE),
                Component.translatable("upgrade.mysticalbees." + kind + "_dragon").withStyle(ChatFormatting.GRAY),
                Component.translatable("item.mysticalbees.dragon_upgrade.base_slot"),
                Component.translatable("item.mysticalbees.dragon_upgrade.additions_slot"),
                List.of(new ResourceLocation("item/empty_armor_slot_helmet"), new ResourceLocation("item/empty_armor_slot_chestplate"),
                        new ResourceLocation("item/empty_armor_slot_leggings"), new ResourceLocation("item/empty_armor_slot_boots")),
                List.of(new ResourceLocation("item/empty_slot_ingot")));
        this.kind = kind;
    }

    public String kind() { return kind; }
}
