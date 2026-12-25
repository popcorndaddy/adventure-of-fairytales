package com.aof.mysticalbees.ancient;

import com.aof.mysticalbees.garden.GardenData;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import java.util.List;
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
        if (state == null || at == null) return loot;
        ServerLevel level = ctx.getLevel();   // a loot context is always on the server (Java 17 has no unconditional instanceof pattern)
        List<ItemStack> out = keep(level, BlockPos.containing(at), state, loot);
        if (out == loot) return loot;   // not an Heirloom crop: untouched
        loot.clear();
        loot.addAll(out);
        return loot;
    }

    /** An Heirloom crop broken (not harvested in place) gives one of its seeds back as an Heirloom Seed. Used by this loot
     *  modifier for crops with a loot table, and by the crop mixins for Mystical Agriculture crops, which build their drops in code. */
    public static List<ItemStack> keep(ServerLevel level, BlockPos pos, BlockState state, List<ItemStack> drops) {
        GardenData garden = GardenData.get(level);
        if (!garden.heirloom(pos)) return drops;
        if (level.getBlockState(pos).is(state.getBlock())) return drops;   // harvested in place: still an Heirloom crop
        List<ItemStack> loot = new java.util.ArrayList<>(drops);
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
