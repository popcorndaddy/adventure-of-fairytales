package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonItems;
import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.github.alexthe666.iceandfire.block.IafBlockRegistry;
import com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforge;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ice and Fire's dragon forge, taught our types: a forge built from our bricks around our core is that type's forge,
 * runs on that type's breath only (through the lure, IafNewDragonInputMixin) and makes the recipes whose dragon_type is
 * our id ("dune"). Its own fire, ice and lightning forges are untouched: every hook returns early for them.
 */
@Mixin(value = TileEntityDragonforge.class, remap = false)
public abstract class IafNewDragonForgeMixin {
    @Shadow public int fireType;

    private static DragonKind aof$kind(Block b) {
        if (!(b instanceof DragonItems.ForgeCore)) return null;
        for (DragonKind k : DragonKind.ALL) {
            DragonItems.Set s = DragonItems.of(k);
            if (s != null && (b == s.core.get() || b == s.coreOff.get())) return k;
        }
        return null;
    }

    @Inject(method = "getFireType", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$type(Block block, CallbackInfoReturnable<Integer> cir) {
        DragonKind k = aof$kind(block);
        if (k != null) cir.setReturnValue(k.code);
    }
    @Inject(method = "getTypeID", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$id(CallbackInfoReturnable<String> cir) {
        // from the core block itself, as Ice and Fire's own does (fireType is only refreshed each tick)
        DragonKind k = aof$kind(((net.minecraft.world.level.block.entity.BlockEntity) (Object) this).getBlockState().getBlock());
        if (k != null) cir.setReturnValue(k.id);
    }
    @Inject(method = "getBrick", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$brick(CallbackInfoReturnable<Block> cir) {
        if (fireType < 10) return;
        DragonKind k = DragonKind.byCode(fireType);
        if (k != null) cir.setReturnValue(DragonItems.of(k).bricks.get());
    }
    @Inject(method = "getGrillBlock", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$grill(CallbackInfoReturnable<Block> cir) {
        if (fireType < 10) return;
        DragonKind k = DragonKind.byCode(fireType);
        if (k != null) cir.setReturnValue(DragonItems.of(k).bricks.get());
    }
    @Inject(method = "grillMatches", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$grillMatches(Block block, CallbackInfoReturnable<Boolean> cir) {
        if (fireType < 10) return;
        DragonKind k = DragonKind.byCode(fireType);
        if (k != null) cir.setReturnValue(block == DragonItems.of(k).bricks.get());
    }
    /** What an item with no recipe turns into: ash, as in Ice and Fire's fire and lightning forges. */
    @Inject(method = "getDefaultOutput", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void aof$ash(CallbackInfoReturnable<Block> cir) {
        if (fireType >= 10 && DragonKind.byCode(fireType) != null) cir.setReturnValue(IafBlockRegistry.ASH.get());
    }
}
