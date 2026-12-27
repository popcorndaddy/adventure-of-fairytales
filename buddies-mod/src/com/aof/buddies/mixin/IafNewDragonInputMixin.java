package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonItems;
import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.github.alexthe666.iceandfire.block.BlockDragonforgeInput;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The forge aperture: an aperture of our type calls only tame (or chained) dragons of that type to breathe on it, and
 *  goes back to our own unlit block when the breath stops. */
@Mixin(value = TileEntityDragonforgeInput.class, remap = false)
public abstract class IafNewDragonInputMixin {
    private DragonKind aof$kind() {
        Block b = ((net.minecraft.world.level.block.entity.BlockEntity) (Object) this).getBlockState().getBlock();
        if (!(b instanceof DragonItems.ForgeInput)) return null;
        for (DragonKind k : DragonKind.ALL) { DragonItems.Set s = DragonItems.of(k); if (s != null && b == s.input.get()) return k; }
        return null;
    }
    @Inject(method = "getDragonType", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$type(CallbackInfoReturnable<Integer> cir) { DragonKind k = aof$kind(); if (k != null) cir.setReturnValue(k.code); }
    @Inject(method = "getDeactivatedState", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$off(CallbackInfoReturnable<BlockState> cir) {
        DragonKind k = aof$kind();
        if (k != null) cir.setReturnValue(DragonItems.of(k).input.get().defaultBlockState().setValue(BlockDragonforgeInput.ACTIVE, false));
    }
}
