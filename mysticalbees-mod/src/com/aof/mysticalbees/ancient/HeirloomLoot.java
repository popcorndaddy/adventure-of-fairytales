package com.aof.mysticalbees.ancient;

import com.aof.mysticalbees.garden.GardenData;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

/**
 * Breaking an Heirloom crop gives one of its seeds back as an Heirloom Seed, so the Nectar spent on it isn't lost. A
 * right-click harvest (the crop stays) keeps the crop Heirloom and gives plain seeds.
 */
public class HeirloomLoot extends LootModifier {
    public static final Codec<HeirloomLoot> CODEC = RecordCodecBuilder.create(i -> codecStart(i).apply(i, HeirloomLoot::new));

    public HeirloomLoot(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        BlockState state = ctx.getParamOrNull(LootContextParams.BLOCK_STATE);
        Vec3 at = ctx.getParamOrNull(LootContextParams.ORIGIN);
        if (state == null || at == null || !(ctx.getLevel() instanceof ServerLevel level)) return loot;
        BlockPos pos = BlockPos.containing(at);
        GardenData garden = GardenData.get(level);
        if (!garden.heirloom(pos)) return loot;
        if (level.getBlockState(pos).is(state.getBlock())) return loot;   // harvested in place: still an Heirloom crop
        for (ItemStack s : loot)
            if (s.getItem() instanceof BlockItem bi && bi.getBlock() == state.getBlock()) {
                ItemStack one = s.split(1);
                one.getOrCreateTag().putBoolean(Ancient.HEIRLOOM, true);
                loot.add(one);
                break;
            }
        loot.removeIf(ItemStack::isEmpty);
        garden.clearHeirloom(pos);
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
