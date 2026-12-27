package com.aof.weather.client;

import com.aof.weather.ClientConfig;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The wind on a banner. Its flag hangs from the top bar; we lean it downwind (out from the wall for wall banners, never
 * into it) and let it flutter faster and harder as the wind rises. Sheltered banners (no sky above) hardly move.
 */
public final class BannerWind {
    private BannerWind() {}

    public static void apply(BannerBlockEntity be, ModelPart flag, float partial) {
        flag.zRot = 0;                                                          // the model is shared by every banner: start clean
        if (!ClientConfig.BANNERS.get() || !ClientWeather.active() || be.getLevel() == null || Safe.off("banners")) return;
        try {
            BlockState s = be.getBlockState();
            float yaw;                                                          // the same turn vanilla gives the banner, in degrees
            boolean wall = s.getBlock() instanceof WallBannerBlock;
            if (wall) yaw = -s.getValue(WallBannerBlock.FACING).toYRot();
            else if (s.hasProperty(BannerBlock.ROTATION)) yaw = -(s.getValue(BannerBlock.ROTATION) * 360 / 16f);
            else return;
            var pos = be.getBlockPos();
            float sky = be.getLevel().getBrightness(LightLayer.SKY, pos) / 15f;
            float w = ClientWeather.windAtLocal(pos.getX(), pos.getZ()) * sky * sky;
            if (w < .02f) return;
            float a = yaw * Mth.DEG_TO_RAD, wx = ClientWeather.dx(), wz = ClientWeather.dz();
            float lx = wx * Mth.cos(a) - wz * Mth.sin(a), lz = wx * Mth.sin(a) + wz * Mth.cos(a);   // wind in the banner's own frame
            float lean = (float) Math.pow(w, 1.3) * 1.1f;                       // a gale holds it out about 60 degrees
            float t = (be.getLevel().getGameTime() % 100000L + partial) + (pos.getX() * 7 + pos.getZ() * 13);
            float flutter = Mth.sin(t * (.35f + w * .9f)) * .07f * w + Mth.sin(t * (.9f + w * 1.4f)) * .03f * w;
            float x = flag.xRot - lz * lean + flutter;
            if (wall) x = Math.min(x, -.04f * Mth.PI);                          // out from the wall, never through it
            flag.xRot = Mth.clamp(x, -1.4f, 1.4f);
            flag.zRot = -lx * lean * .55f + flutter * .4f;
        } catch (Throwable e) { Safe.run("banners", () -> { throw new RuntimeException(e); }); }
    }
}
