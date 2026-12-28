package com.aof.mysticalbees.garden;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import java.util.List;

/** The Rich Soil and Herbalist's Charms' extra harvest, for crops whose drops come from a loot table (CharmEvents.harvest). */
public class CharmLoot extends LootModifier {
    public static final Codec<CharmLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, CharmLoot::new));

    public CharmLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        BlockState state = ctx.getParamOrNull(LootContextParams.BLOCK_STATE);
        Vec3 at = ctx.getParamOrNull(LootContextParams.ORIGIN);
        if (state == null || at == null) return loot;
        List<ItemStack> out = CharmEvents.harvest(ctx.getLevel(), BlockPos.containing(at), state, loot);
        if (out == loot) return loot;
        loot.clear();
        loot.addAll(out);
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
