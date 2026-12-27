/*
 * Parts of this file (the core swap) are adapted from Ice and Fire's BlockDragonforgeCore (https://github.com/AlexModGuy/Ice_and_Fire),
 * licensed under the GNU Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0.
 * See CREDITS-ART.md.
 */
package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonItems;
import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.github.alexthe666.iceandfire.block.BlockDragonforgeCore;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The forge core lights up and goes dark as its structure is finished or broken: for our types, swap to our own core
 *  blocks, the way Ice and Fire swaps its own (keeping the block entity and its items). */
@Mixin(value = BlockDragonforgeCore.class, remap = false)
public abstract class IafNewDragonForgeBlocksMixin {
    @Inject(method = "setState", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void aof$swap(int dragonType, boolean active, Level level, BlockPos pos, CallbackInfo ci) {
        if (dragonType < 10) return;
        DragonKind k = DragonKind.byCode(dragonType);
        if (k == null) return;
        BlockEntity be = level.getBlockEntity(pos);
        net.minecraft.world.level.block.Block to = active ? DragonItems.of(k).core.get() : DragonItems.of(k).coreOff.get();
        if (level.getBlockState(pos).getBlock() != to) level.setBlock(pos, to.defaultBlockState(), 3);
        if (be != null) { be.clearRemoved(); level.setBlockEntity(be); }
        ci.cancel();
    }
}
