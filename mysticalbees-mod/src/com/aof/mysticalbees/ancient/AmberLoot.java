package com.aof.mysticalbees.ancient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/**
 * Ancient Amber as an extra find (rework batch 9, owner 27 Dec: "never a replacement"). Brushing a desert or trail ruin
 * (or a Better Archeology dig) now and then knocks a piece of amber loose beside the find: a brushed block shows only one
 * find, so the amber pops out of the block's top as the brushing starts. Mining Alex's Caves' amber in the Primordial
 * Caves now and then gives a piece of Ancient Amber too, with the amber block.
 */
public class AmberLoot extends LootModifier {
    public static final Codec<AmberLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, AmberLoot::new));

    public AmberLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        ResourceLocation id = ctx.getQueriedLootTableId();
        if (id == null) return loot;
        if (AncientRules.primordialAmber(id.getNamespace(), id.getPath())) {
            if (ctx.getRandom().nextFloat() < AncientRules.PRIMORDIAL_AMBER) loot.add(new ItemStack(Ancient.AMBER.get()));
            return loot;
        }
        if (!AncientRules.amberTable(id.getNamespace(), id.getPath())) return loot;
        if (AncientRules.amberRoll(ctx.getRandom().nextFloat(), Ancient.AMBER_CHANCE)) {
            var at = ctx.getParamOrNull(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN);
            if (at != null) {   // beside the find, never instead of it
                var drop = new net.minecraft.world.entity.item.ItemEntity(ctx.getLevel(), Math.floor(at.x) + 0.5, Math.floor(at.y) + 1.05,
                        Math.floor(at.z) + 0.5, new ItemStack(Ancient.AMBER.get()));
                drop.setDefaultPickUpDelay();
                ctx.getLevel().addFreshEntity(drop);
            }
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
