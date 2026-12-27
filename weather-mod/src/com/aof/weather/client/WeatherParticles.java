package com.aof.weather.client;

import com.aof.weather.storm.Storm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The weather's particles. All are spawned straight into the particle engine by {@link Effects}, counted, and capped. */
public final class WeatherParticles {
    private WeatherParticles() {}
    /** How many of ours are alive, so the effects stay under their budget. */
    public static int alive;

    private static final java.util.Map<String, TextureAtlasSprite> SPRITES = new java.util.HashMap<>();
    private static TextureAtlas atlas;
    /** A sprite from the particle atlas (it belongs to the particle engine, registered with the texture manager). */
    static TextureAtlasSprite sprite(String name) {
        TextureAtlas a = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        if (a != atlas) { atlas = a; SPRITES.clear(); }                         // resource reloads make a new atlas
        return SPRITES.computeIfAbsent(name, n -> a.getSprite(new ResourceLocation(n)));
    }

    abstract static class Counted extends TextureSheetParticle {
        Counted(ClientLevel l, double x, double y, double z) { super(l, x, y, z); alive++; }
        @Override public void remove() { if (!removed) alive--; super.remove(); }
    }

    /** A leaf off a real leaf block (a corner of its own texture, tinted like the block): flutters, spins, drifts with the wind, settles. */
    public static final class Leaf extends Counted {
        private final float u, v, spin, flutter, phase;
        private int settled;
        public Leaf(ClientLevel l, double x, double y, double z, TextureAtlasSprite blockSprite, int tint, float wind) {
            super(l, x, y, z);
            setSprite(blockSprite);
            u = random.nextFloat() * 3; v = random.nextFloat() * 3;
            rCol = ((tint >> 16) & 255) / 255f; gCol = ((tint >> 8) & 255) / 255f; bCol = (tint & 255) / 255f;
            quadSize = .07f + random.nextFloat() * .05f;
            lifetime = 120 + random.nextInt(120);
            spin = (random.nextFloat() - .5f) * .3f; flutter = .02f + random.nextFloat() * .03f; phase = random.nextFloat() * 6.28f;
            gravity = 0; hasPhysics = true; friction = .96f;
            xd = ClientWeather.dx() * wind * .25; zd = ClientWeather.dz() * wind * .25; yd = -.01;
        }
        @Override public void tick() {
            super.tick();
            if (removed) return;
            float wind = ClientWeather.windAtLocal(x, z);
            if (onGround) {                                                        // on the ground it tumbles a little in gusts, then rests
                if (wind > .5f && random.nextFloat() < .05f) yd = .08;
                xd *= .7; zd *= .7; oRoll = roll;
                if (++settled > 40) alpha = Math.max(0, alpha - .05f);
                if (alpha <= 0) remove();
                return;
            }
            float t = age * .25f + phase;
            double side = Math.sin(t) * flutter;                                   // swings side to side as it falls, like a real leaf
            xd += (ClientWeather.dx() * wind * .3 - xd) * .06 - ClientWeather.dz() * side * .2;
            zd += (ClientWeather.dz() * wind * .3 - zd) * .06 + ClientWeather.dx() * side * .2;
            yd += (-.035 + Math.cos(t) * .012 + (wind > .6f ? (random.nextFloat() - .45f) * .02 : 0) - yd) * .1;
            oRoll = roll; roll += spin * (1 + wind);
            if (age > lifetime - 20) alpha = (lifetime - age) / 20f;
        }
        @Override protected float getU0() { return sprite.getU((u + 0) * 4); }
        @Override protected float getU1() { return sprite.getU((u + 1) * 4); }
        @Override protected float getV0() { return sprite.getV((v + 0) * 4); }
        @Override protected float getV1() { return sprite.getV((v + 1) * 4); }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.TERRAIN_SHEET; }
    }

    /** A streak of driven snow or sand: fast, low, along the wind; gone if it would pass into a block. */
    public static final class Streak extends Counted {
        public Streak(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, int color, float size, float a, String spriteName) {
            super(l, x, y, z);
            setSprite(sprite(spriteName));
            xd = vx; yd = vy; zd = vz;
            rCol = ((color >> 16) & 255) / 255f; gCol = ((color >> 8) & 255) / 255f; bCol = (color & 255) / 255f;
            quadSize = size; alpha = a; lifetime = 18 + random.nextInt(18); hasPhysics = false; gravity = 0; friction = 1;
        }
        @Override public void tick() {
            xo = x; yo = y; zo = z;
            if (age++ >= lifetime) { remove(); return; }
            yd += (random.nextFloat() - .5f) * .01;
            move(xd, yd, zd);
            if ((age & 3) == 0 && !level.getBlockState(BlockPos.containing(x, y, z)).isAir()) remove();
            if (age < 4) alpha = Math.min(alpha, age / 4f); 
        }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    /** A soft puff that grows and fades: cold breath, a cloud of dust. */
    public static final class Puff extends Counted {
        private final float grow, startAlpha;
        public Puff(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, int color, float size, float a, int life, float grow) {
            super(l, x, y, z);
            setSprite(sprite("minecraft:generic_" + (2 + random.nextInt(3))));
            xd = vx; yd = vy; zd = vz; friction = .9f; gravity = 0; hasPhysics = false;
            rCol = ((color >> 16) & 255) / 255f; gCol = ((color >> 8) & 255) / 255f; bCol = (color & 255) / 255f;
            quadSize = size; alpha = startAlpha = a; lifetime = life; this.grow = grow;
            roll = oRoll = random.nextFloat() * 6.28f;
        }
        @Override public void tick() {
            super.tick();
            float f = (float) age / lifetime;
            quadSize *= grow;
            alpha = startAlpha * (f < .15f ? f / .15f : 1 - (f - .15f) / .85f);
            oRoll = roll; roll += .02f;
        }
        @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }

    /**
     * A piece of a funnel (tornado or dust devil): it orbits the storm's moving centre at a height, rising slowly, its ring
     * wider the higher it is. If the storm is gone it drifts off and fades.
     */
    public static final class Funnel extends Counted {
        private final int storm;
        private final double base, height;
        private double h, ang;
        private final double spin, rise, widen;
        private final float startAlpha;
        private final boolean debris;
        private final float u, v;
        public Funnel(ClientLevel l, Storm s, double base, double h, double height, double ang, int color, float size, float a, boolean debris, TextureAtlasSprite sp) {
            super(l, s.x, base + h, s.z);
            this.storm = s.id; this.base = base; this.h = h; this.height = height; this.ang = ang; this.debris = debris;
            setSprite(sp); u = random.nextFloat() * 3; v = random.nextFloat() * 3;
            boolean big = s.type == com.aof.weather.storm.StormType.TORNADO;
            spin = (big ? .16 : .3) * (.8 + random.nextFloat() * .4) * (debris ? 1.3 : 1);
            rise = (big ? .12 : .08) * (.6 + random.nextFloat() * .8) * (debris ? .7 : 1);
            widen = .85 + random.nextFloat() * .3;
            rCol = ((color >> 16) & 255) / 255f; gCol = ((color >> 8) & 255) / 255f; bCol = (color & 255) / 255f;
            quadSize = size; alpha = startAlpha = a; lifetime = 50 + random.nextInt(40); hasPhysics = false; gravity = 0;
            place(s, 0);
        }
        /** Funnel width at a height: narrow at the ground, flaring out under the cloud (a tornado's classic shape). */
        static double width(Storm s, double h, double height) {
            double f = Mth.clamp(h / height, 0, 1);
            boolean big = s.type == com.aof.weather.storm.StormType.TORNADO;
            return s.radius * (big ? .45 + Math.pow(f, 1.7) * 3.4 : .5 + f * 1.4);
        }
        private void place(Storm s, float wobble) {
            double r = width(s, h, height) * widen;
            double lean = h * .12 * (s.type == com.aof.weather.storm.StormType.TORNADO ? 1 : .5);   // the funnel leans with the wind aloft
            x = s.x + Math.cos(ang) * r + ClientWeather.dx() * lean + wobble;
            z = s.z + Math.sin(ang) * r + ClientWeather.dz() * lean;
            y = base + h;
        }
        @Override public void tick() {
            xo = x; yo = y; zo = z;
            if (age++ >= lifetime) { remove(); return; }
            Storm s = ClientWeather.storm(storm);
            if (s == null) { x += xd; y += .02; z += zd; alpha *= .93f; if (alpha < .02f) remove(); return; }
            double r = Math.max(1, width(s, h, height));
            ang += spin * 3 / r;                                                   // faster near the narrow base, like a real vortex
            h += rise; if (debris && h > height * .35) h -= rise * 2;            // debris stays low and churns
            place(s, (float) Math.sin((age + storm) * .2) * .3f);
            xd = x - xo; zd = z - zo;
            float f = (float) age / lifetime;
            alpha = startAlpha * s.strength(0) * (f < .1f ? f / .1f : f > .7f ? (1 - f) / .3f : 1);
            if (h > height) remove();
            oRoll = roll; roll += .05f;
        }
        @Override protected float getU0() { return debris ? sprite.getU(u * 4) : super.getU0(); }
        @Override protected float getU1() { return debris ? sprite.getU((u + 1) * 4) : super.getU1(); }
        @Override protected float getV0() { return debris ? sprite.getV(v * 4) : super.getV0(); }
        @Override protected float getV1() { return debris ? sprite.getV((v + 1) * 4) : super.getV1(); }
        @Override public ParticleRenderType getRenderType() { return debris ? ParticleRenderType.TERRAIN_SHEET : ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }
    }
}
