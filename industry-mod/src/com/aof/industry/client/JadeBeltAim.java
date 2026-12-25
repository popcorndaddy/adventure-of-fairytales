package com.aof.industry.client;

import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;

/** Jade shows a Drive Belt you look at (owner, 25 Dec). Kept out of JadePlugin because it uses the client's level and player,
 *  and a dedicated server loads JadePlugin too. */
public final class JadeBeltAim {
    private JadeBeltAim() {}

    public static Accessor<?> aim(snownee.jade.api.IWailaClientRegistration r, Accessor<?> accessor) {
        var aim = com.aof.industry.client.BeltPick.aimed();
        if (aim == null || !(accessor instanceof BlockAccessor || accessor == null)) return accessor;
        var node = aim.node(); var mc = net.minecraft.client.Minecraft.getInstance();
        return r.blockAccessor().level(mc.level).player(mc.player).blockState(node.getBlockState()).blockEntity(node)
                .hit(new net.minecraft.world.phys.BlockHitResult(aim.at(), net.minecraft.core.Direction.UP, node.getBlockPos(), false))
                .fakeBlock(new net.minecraft.world.item.ItemStack(com.aof.industry.Registry.DRIVE_BELT.get())).build();
    }
}
