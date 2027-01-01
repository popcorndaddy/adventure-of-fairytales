package com.aof.weather.mixin;

import com.aof.weather.WeatherHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Rain and snow aren't drawn over a column a Weather Ward keeps dry: as far as the drawing knows, its roof is above the sky. */
@Mixin(value = LevelRenderer.class, remap = false)
public abstract class LevelRendererMixin {
    @Redirect(method = "m_109703_", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;m_6924_(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I", remap = false), remap = false, require = 0)
    private int aofweather$column(Level l, Heightmap.Types t, int x, int z) { return WeatherHooks.sheltered(l, new BlockPos(x, 64, z)) ? 30000 : l.getHeight(t, x, z); }
    /** And no drops splash on the ground there. */
    @Redirect(method = "m_109693_", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/LevelReader;m_5452_(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;", remap = false), remap = false, require = 0)
    private BlockPos aofweather$splash(LevelReader l, Heightmap.Types t, BlockPos p) { return l instanceof Level w && WeatherHooks.sheltered(w, p) ? new BlockPos(p.getX(), w.getMinBuildHeight(), p.getZ()) : l.getHeightmapPos(t, p); }
}
