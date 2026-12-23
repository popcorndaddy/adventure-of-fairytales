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

/** Brushing a desert or trail ruin (or a Better Archeology dig) now and then turns up Ancient Amber instead of its find. */
public class AmberLoot extends LootModifier {
    public static final Codec<AmberLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, AmberLoot::new));

    public AmberLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        ResourceLocation id = ctx.getQueriedLootTableId();
        if (id == null || !AncientRules.amberTable(id.getNamespace(), id.getPath())) return loot;
        if (AncientRules.amberRoll(ctx.getRandom().nextFloat(), Ancient.AMBER_CHANCE)) {
            loot.clear();   // a brush shows one find, so the amber takes its place
            loot.add(new ItemStack(Ancient.AMBER.get()));
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
