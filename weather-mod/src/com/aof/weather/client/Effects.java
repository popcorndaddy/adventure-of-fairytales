package com.aof.weather.client;

import com.aof.weather.ClientConfig;
import com.aof.weather.WeatherConfig;
import com.aof.weather.storm.Storm;
import com.aof.weather.storm.StormType;
import com.aof.weather.storm.Whirl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Everything the weather puts in the air around you, once a tick: leaves off the trees, driven snow and sand, rain mist,
 * the funnels of dust devils and tornadoes, cold breath, and the wind's push on you. Every count is scaled by the preset,
 * Minecraft's Particles setting and the join fade, and nothing spawns past the budget.
 */
public final class Effects {
    private static final RandomSource R = RandomSource.create();
    private static TextureAtlasSprite lastLeaf;
    private static int lastLeafTint = 0x48B518;
    private Effects() {}

    static int budget() { return (int) (300 + 2600 * ClientConfig.particles()); }
    private static boolean full() { return WeatherParticles.alive >= budget(); }
    /** Fractional counts: 2.3 means 2, and a third one 30% of the time. */
    private static int n(float f) { int i = (int) f; return i + (R.nextFloat() < f - i ? 1 : 0); }
    private static boolean open(ClientLevel l, double x, double y, double z) { return l.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)) <= y; }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel l = mc.level;
        if (l == null || mc.player == null || mc.isPaused() || !ClientWeather.active()) return;
        float p = ClientConfig.particles() * ClientWeather.fade();
        Vec3 c = mc.gameRenderer.getMainCamera().getPosition();
        if (ClientConfig.LEAVES.get()) Safe.run("leaves", () -> leaves(mc, l, c, p));
        Safe.run("storms", () -> storms(mc, l, c, p));
        Safe.run("columns", () -> columns(mc, l, c, p));
        if (ClientConfig.BREATH.get()) Safe.run("breath", () -> breath(mc, l, c));
        if (ClientConfig.PUSH.get()) Safe.run("push", () -> push(mc));
    }

    // ---- leaves ----
    private static void leaves(Minecraft mc, ClientLevel l, Vec3 c, float p) {
        float wind = ClientWeather.windFelt;
        if (wind < .08f) return;
        int samples = n(p * (3 + 40 * wind * wind));
        for (int i = 0; i < samples && !full(); i++) {
            BlockPos at = BlockPos.containing(c.x + R.nextInt(33) - 16, c.y + R.nextInt(22) - 6, c.z + R.nextInt(33) - 16);
            BlockState s = l.getBlockState(at);
            if (!s.is(BlockTags.LEAVES) || !l.getBlockState(at.below()).isAir()) continue;
            if (R.nextFloat() > .1f + wind * .6f) continue;
            TextureAtlasSprite sp = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(s);
            int tint = mc.getBlockColors().getColor(s, l, at, 0);
            if (tint == -1) tint = 0xFFFFFF;
            lastLeaf = sp; lastLeafTint = tint;
            mc.particleEngine.add(new WeatherParticles.Leaf(l, at.getX() + R.nextDouble(), at.getY() - .05, at.getZ() + R.nextDouble(), sp, tint, wind));
        }
        // in a strong wind, loose leaves skim across open ground too
        float strong = Math.max(0, wind - .5f) * 2 * ClientWeather.exposure;
        if (strong <= 0) return;
        if (lastLeaf == null) lastLeaf = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.OAK_LEAVES.defaultBlockState());
        for (int i = n(p * 7 * strong); i > 0 && !full(); i--) {
            double x = c.x + R.nextInt(41) - 20 - ClientWeather.dx() * 10, z = c.z + R.nextInt(41) - 20 - ClientWeather.dz() * 10;
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            BlockPos at = BlockPos.containing(x, y - 1, z);
            BlockState g = l.getBlockState(at);
            if (!g.is(BlockTags.DIRT) && !g.is(Blocks.GRASS_BLOCK) && !g.is(BlockTags.LEAVES)) continue;   // grassland and woods, not sand or snow
            int tint = g.is(BlockTags.LEAVES) ? lastLeafTint : BiomeColors.getAverageFoliageColor(l, at);
            mc.particleEngine.add(new WeatherParticles.Leaf(l, x, y + .2 + R.nextDouble() * 1.5, z, lastLeaf, tint, wind * 1.3f));
        }
    }

    // ---- regional storms ----
    private static void storms(Minecraft mc, ClientLevel l, Vec3 c, float p) {
        float out = ClientWeather.exposure;
        float bz = ClientWeather.blizzard, sd = ClientWeather.sand, rn = ClientWeather.rain;
        double wx = ClientWeather.dx(), wz = ClientWeather.dz();
        if (bz > .05f) {
            for (int i = n(p * 55 * bz * (.3f + .7f * out)); i > 0 && !full(); i--) {
                double x = c.x + R.nextGaussian() * 9 - wx * 10, y = c.y + R.nextDouble() * 9 - 3, z = c.z + R.nextGaussian() * 9 - wz * 10;
                if (!open(l, x, y, z)) continue;
                double sp = .5 + .45 * bz + R.nextDouble() * .2;
                mc.particleEngine.add(new WeatherParticles.Streak(l, x, y, z, wx * sp + (R.nextDouble() - .5) * .06, -.07 - R.nextDouble() * .05, wz * sp + (R.nextDouble() - .5) * .06,
                        0xF4F8FF, .04f + R.nextFloat() * .05f, .75f + R.nextFloat() * .2f, "minecraft:generic_" + R.nextInt(2)));
            }
            for (int i = n(p * 3 * bz * out); i > 0 && !full(); i--) whiteout(mc, l, c, 0xEEF3FA, .13f * bz, wx, wz);
        }
        if (sd > .05f) {
            BlockPos under = BlockPos.containing(c.x, l.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(c.x), Mth.floor(c.z)) - 1, c.z);
            int col = l.getBlockState(under).getMapColor(l, under).col;
            if (col == 0) col = 0xD8C08A;
            int dust = darker(col, .85f);
            for (int i = n(p * 45 * sd * (.3f + .7f * out)); i > 0 && !full(); i--) {
                double x = c.x + R.nextGaussian() * 9 - wx * 10, y = c.y + R.nextDouble() * 6 - 2.5, z = c.z + R.nextGaussian() * 9 - wz * 10;
                if (!open(l, x, y, z)) continue;
                double sp = .55 + .4 * sd + R.nextDouble() * .2;
                mc.particleEngine.add(new WeatherParticles.Streak(l, x, y, z, wx * sp, (R.nextDouble() - .45) * .04, wz * sp,
                        col, .03f + R.nextFloat() * .04f, .8f, "minecraft:generic_" + R.nextInt(2)));
            }
            for (int i = n(p * 4 * sd * out); i > 0 && !full(); i--) whiteout(mc, l, c, dust, .16f * sd, wx, wz);
        }
        if (rn > .3f && out > .3f) for (int i = n(p * 2.5f * (rn - .3f)); i > 0 && !full(); i--) whiteout(mc, l, c, 0xB8BEC6, .07f * rn, wx, wz);
    }
    /** A big faint cloud sweeping past at head height: what makes a storm feel thick. */
    private static void whiteout(Minecraft mc, ClientLevel l, Vec3 c, int color, float a, double wx, double wz) {
        double x = c.x + R.nextGaussian() * 7 - wx * 12, y = c.y + R.nextDouble() * 4 - 1.5, z = c.z + R.nextGaussian() * 7 - wz * 12;
        if (!open(l, x, y, z)) return;
        double sp = .35 + R.nextDouble() * .2;
        mc.particleEngine.add(new WeatherParticles.Puff(l, x, y, z, wx * sp, 0, wz * sp, color, 1.4f + R.nextFloat() * 1.6f, a, 50, 1.01f));
    }
    static int darker(int c, float f) { return ((int) (((c >> 16) & 255) * f) << 16) | ((int) (((c >> 8) & 255) * f) << 8) | (int) ((c & 255) * f); }

    // ---- funnels ----
    private static void columns(Minecraft mc, ClientLevel l, Vec3 c, float p) {
        for (Storm s : ClientWeather.storms()) {
            if (!s.type.column()) continue;
            boolean big = s.type == StormType.TORNADO;
            double d = Math.hypot(s.x - c.x, s.z - c.z);
            if (d > (big ? 320 : 110)) continue;
            BlockPos top = BlockPos.containing(s.x, 0, s.z);
            if (!l.isLoaded(top)) continue;
            int ground = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, top.getX(), top.getZ());
            BlockState floor = l.getBlockState(BlockPos.containing(s.x, ground - 1, s.z));
            float str = s.strength(0) * ClientWeather.fade();
            float far = (float) Mth.clamp(1.3 - d / (big ? 320 : 110), .35, 1);          // far away, fewer (they're small on screen)
            double height = big ? 90 : 9 + (s.seed & 7);
            if (big) {
                for (int i = n(p * 30 * str * far); i > 0 && !full(); i--) {
                    double h = height * Math.pow(R.nextDouble(), 1.25);
                    int shade = (int) Mth.lerp(h / height, 0x56, 0x70);
                    mc.particleEngine.add(new WeatherParticles.Funnel(l, s, ground, h, height, R.nextDouble() * 6.283, shade << 16 | (shade + 3) << 8 | (shade + 9),
                            (float) (2.2 + h * .055), .6f, false, WeatherParticles.sprite("minecraft:big_smoke_" + R.nextInt(12))));
                }
                TextureAtlasSprite dirt = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(floor.isAir() ? Blocks.DIRT.defaultBlockState() : floor);
                int tint = mc.getBlockColors().getColor(floor, l, BlockPos.containing(s.x, ground - 1, s.z), 0);
                for (int i = n(p * 7 * str * far); i > 0 && !full(); i--)
                    mc.particleEngine.add(new WeatherParticles.Funnel(l, s, ground, R.nextDouble() * 8, height, R.nextDouble() * 6.283, tint == -1 ? 0xFFFFFF : tint,
                            .12f + R.nextFloat() * .16f, 1, true, R.nextInt(3) == 0 && lastLeaf != null ? lastLeaf : dirt));
                for (int i = n(p * 4 * str * far); i > 0 && !full(); i--) {        // the dust ring where it touches down
                    double a = R.nextDouble() * 6.283, r = s.radius * (1.2 + R.nextDouble());
                    mc.particleEngine.add(new WeatherParticles.Puff(l, s.x + Math.cos(a) * r, ground + .3, s.z + Math.sin(a) * r, -Math.sin(a) * .25, .03, Math.cos(a) * .25,
                            0x6E655A, 1.8f + R.nextFloat(), .35f * str, 40, 1.02f));
                }
            } else {
                int col = floor.getMapColor(l, BlockPos.containing(s.x, ground - 1, s.z)).col;
                if (col == 0) col = 0xD8C08A;
                for (int i = n(p * 14 * str * far); i > 0 && !full(); i--) {
                    double h = height * Math.pow(R.nextDouble(), 1.1);
                    mc.particleEngine.add(new WeatherParticles.Funnel(l, s, ground, h, height, R.nextDouble() * 6.283, darker(col, .9f + R.nextFloat() * .1f),
                            (float) (.5 + h * .07), .5f, false, WeatherParticles.sprite("minecraft:generic_" + (3 + R.nextInt(4)))));
                }
                TextureAtlasSprite sandSp = mc.getBlockRenderer().getBlockModelShaper().getParticleIcon(floor.isAir() ? Blocks.SAND.defaultBlockState() : floor);
                for (int i = n(p * 3 * str * far); i > 0 && !full(); i--)
                    mc.particleEngine.add(new WeatherParticles.Funnel(l, s, ground, R.nextDouble() * 2, height, R.nextDouble() * 6.283, 0xFFFFFF, .08f + R.nextFloat() * .08f, 1, true, sandSp));
            }
        }
    }

    // ---- cold breath ----
    private static void breath(Minecraft mc, ClientLevel l, Vec3 c) {
        long t = l.getGameTime();
        for (Player pl : l.players()) {
            if (pl.distanceToSqr(c) > 32 * 32 || pl.isInvisible() || pl.isUnderWater() || pl.isSpectator()) continue;
            int every = 55 + Math.floorMod(pl.getId() * 7, 25);
            if ((t + pl.getId() * 13L) % every != 0) continue;
            BlockPos at = pl.blockPosition();
            boolean cold = ClientWeather.felt(StormType.BLIZZARD, pl.getX(), pl.getZ()) > .2f || l.getBiome(at).value().coldEnoughToSnow(at);
            if (!cold) continue;
            Vec3 look = pl.getLookAngle(), eye = pl.getEyePosition();
            boolean me = pl == mc.player && mc.options.getCameraType().isFirstPerson();
            Vec3 mouth = eye.add(look.scale(me ? .45 : .28)).add(0, me ? -.22 : -.12, 0);
            float wind = ClientWeather.windAtLocal(pl.getX(), pl.getZ());
            for (int i = 0; i < 4; i++)
                mc.particleEngine.add(new WeatherParticles.Puff(l, mouth.x, mouth.y, mouth.z,
                        look.x * .035 + ClientWeather.dx() * wind * .03 + (R.nextDouble() - .5) * .01, .006 + R.nextDouble() * .006,
                        look.z * .035 + ClientWeather.dz() * wind * .03 + (R.nextDouble() - .5) * .01,
                        0xEEF2F8, .045f + R.nextFloat() * .03f, me ? .32f : .5f, 24 + R.nextInt(10), 1.045f));
        }
    }

    // ---- the wind's hand on you ----
    private static void push(Minecraft mc) {
        var pl = mc.player;
        if (pl.isSpectator() || pl.getAbilities().flying || pl.isPassenger()) return;
        float wind = ClientWeather.windFelt * ClientWeather.exposure;
        if (wind > .55f && !pl.isCreative()) {
            double f = (wind - .55f) * .006;
            pl.setDeltaMovement(pl.getDeltaMovement().add(ClientWeather.dx() * f, 0, ClientWeather.dz() * f));
        }
        if (pl.isCreative() || com.aof.weather.WeatherHooks.sheltered(mc.level, pl.blockPosition())) return;
        for (Storm s : ClientWeather.storms()) {
            if (!s.type.column()) continue;
            int ground = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(pl.getX()), Mth.floor(pl.getZ()));
            Vec3 v = Whirl.push(s, pl.getX(), pl.getY() - ground, pl.getZ(), pl.getDeltaMovement(), (float) (double) WeatherConfig.TORNADO_THROW.get() * ClientWeather.fade(), 1);
            if (v != null) pl.setDeltaMovement(v);
        }
    }
}
