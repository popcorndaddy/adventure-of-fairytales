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
            cir.setReturnValue(Pollination.harvest(level, BlockPos.containing(origin), state, cir.getReturnValue()));
        } catch (Throwable t) {
            com.aof.mysticalbees.MysticalBees.LOG.error("Pollination harvest failed", t);
        }
    }
}
