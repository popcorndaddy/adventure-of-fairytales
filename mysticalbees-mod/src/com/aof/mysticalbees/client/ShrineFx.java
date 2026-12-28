package com.aof.mysticalbees.client;

import com.aof.mysticalbees.shrine.ShrineCoreBlockEntity;
import com.aof.mysticalbees.shrine.ShrineRules;
import com.aof.mysticalbees.shrine.ShrineScenes;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Random;

/**
 * The rituals' particles and screen effects on the client. The set pieces themselves (the shapes, lightning, rain and snow)
 * are drawn by ShrineSceneRenderer; the particles here are only their dressing: splashes, sparks, dust and chips thrown up
 * where things burst out of the floor, smoke along the cracks, the shriek. All come from ShrineScenes, the script the
 * previews are drawn from, with a random seeded by the shrine and the tick so every player sees the same burst.
 */
public final class ShrineFx {
    private ShrineFx() {}

    public static void tick(ShrineCoreBlockEntity be) {
        Level level = be.getLevel();
        if (level == null) return;
        ShrineGhost.seen(be);
        if (be.ritual().isEmpty() || be.started() < 0) return;
        int t = (int) (level.getGameTime() - be.started());
        if (t < 0 || t > ShrineRules.LENGTH) return;
        ShrineScreen.active(be.getBlockPos(), be.ritual(), be.started());
        var o = be.getBlockPos();
        Random r = new Random(o.asLong() * 31 + t);
        for (ShrineScenes.Emit e : ShrineScenes.emits(be.ritual(), t, r)) {
            ParticleOptions p = particle(e.kind());
            if (p != null) level.addParticle(p, o.getX() + e.x(), o.getY() + e.y(), o.getZ() + e.z(), e.vx(), e.vy(), e.vz());
        }
    }

    static ParticleOptions particle(String kind) {
        if (kind.startsWith("block:")) {
            var block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(kind.substring(6)));
            return block == null ? null : new BlockParticleOption(ParticleTypes.BLOCK, block.defaultBlockState());
        }
        return switch (kind) {
            case "splash" -> ParticleTypes.SPLASH;
            case "spark" -> ParticleTypes.ELECTRIC_SPARK;
            case "flash" -> ParticleTypes.FLASH;
            case "lava" -> ParticleTypes.LAVA;
            case "smoke" -> ParticleTypes.LARGE_SMOKE;
            case "explosion" -> ParticleTypes.EXPLOSION;
            case "snow" -> ParticleTypes.SNOWFLAKE;
            case "soul" -> ParticleTypes.SOUL;
            case "shriek" -> new ShriekParticleOption(0);
            case "flame" -> ParticleTypes.FLAME;
            case "end_rod" -> ParticleTypes.END_ROD;
            case "ink" -> ParticleTypes.SQUID_INK;
            default -> null;
        };
    }
}
