package com.aof.mysticalbees.worlds;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Bumblezone's honeycomb brood blocks hatch a baby vanilla bee when they're ready (Bumblezone 7.20.3,
 * HoneycombBrood.spawnBroodMob). Now and then that baby is one of the wild bees instead (WorldRules). Bumblezone's own
 * Productive Bees option still swaps some babies for configurable bees; this adds the bees it doesn't know. Only new baby
 * vanilla bees right beside a brood block in the Bumblezone count, so bred bees and bees from anywhere else are left alone.
 */
public final class BumblezoneHatch {
    private BumblezoneHatch() {}
    static final ResourceLocation DIMENSION = new ResourceLocation("the_bumblezone", "the_bumblezone");
    static final ResourceLocation BROOD = new ResourceLocation("the_bumblezone", "honeycomb_brood_block");

    @SubscribeEvent public static void joined(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() || !(e.getLevel() instanceof ServerLevel sl) || !(e.getEntity() instanceof Bee b)) return;
        if (b.getType() != EntityType.BEE || !b.isBaby() || !DIMENSION.equals(sl.dimension().location())) return;
        if (!besideBrood(sl, b.blockPosition())) return;
        String id = WorldRules.hatch(sl.random.nextDouble(), sl.random.nextInt(1 << 16));
        if (id == null) return;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
        if (type == null || !(type.create(sl) instanceof Mob made)) return;   // that mod isn't installed: keep the vanilla bee
        made.moveTo(b.getX(), b.getY(), b.getZ(), b.getYRot(), 0);
        if (made instanceof Bee mb) mb.setBaby(true);
        made.finalizeSpawn(sl, sl.getCurrentDifficultyAt(made.blockPosition()), MobSpawnType.TRIGGERED, null, null);
        e.setCanceled(true);
        sl.addFreshEntity(made);
    }

    static boolean besideBrood(ServerLevel sl, BlockPos at) {
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, 1, 1)))
            if (BROOD.equals(ForgeRegistries.BLOCKS.getKey(sl.getBlockState(p).getBlock()))) return true;
        return false;
    }
}
