package com.aof.mysticalbees.mixin;

import com.aof.mysticalbees.Pollination;
import com.blakebr0.mysticalagriculture.block.InferiumCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = InferiumCropBlock.class, remap = false)
public abstract class InferiumCropBlockMixin {
    @Inject(method = "m_49635_", at = @At("RETURN"), cancellable = true, remap = false)
    private void mysticalbees$drops(BlockState state, LootParams.Builder builder, CallbackInfoReturnable<List<ItemStack>> cir) {
        try {
            Vec3 origin = builder.getOptionalParameter(LootContextParams.ORIGIN);
            ServerLevel level = builder.getLevel();
            if (origin == null || level == null) return;
            BlockPos pos = BlockPos.containing(origin);
            List<ItemStack> drops = Pollination.harvest(level, pos, state, cir.getReturnValue());
            cir.setReturnValue(com.aof.mysticalbees.ancient.HeirloomLoot.keep(level, pos, state, drops));   // MA builds its drops in code, so the loot modifier never sees them
        } catch (Throwable t) {
            com.aof.mysticalbees.MysticalBees.LOG.error("Pollination harvest failed", t);
        }
    }
}
