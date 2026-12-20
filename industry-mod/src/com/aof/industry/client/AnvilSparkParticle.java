package com.aof.industry.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * A spark off the Artificer's Anvil (tools/industry_art/ch1/strike.py): it jumps a hand's width up and out, slows in
 * the air, falls, cools white -> yellow -> orange -> red, and if it lands it skips once and lies there cooling.
 */
public class AnvilSparkParticle extends TextureSheetParticle {
    private static final float[][] COLOURS = {{1f, 0.98f, 0.86f}, {1f, 0.84f, 0.43f}, {1f, 0.59f, 0.2f}, {0.7f, 0.2f, 0.08f}};
    private static final float[] AT = {0f, 0.25f, 0.55f, 1f};
    private boolean bounced;

    protected AnvilSparkParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
        super(level, x, y, z);
        xd = vx; yd = vy; zd = vz;
        gravity = 0; friction = 1;
        lifetime = 8 + random.nextInt(9);
        quadSize = 0.022f + random.nextFloat() * 0.012f;
        hasPhysics = true;
        colour(0);
    }

    private void colour(float k) {
        int i = 0; while (i < AT.length - 2 && k > AT[i + 1]) i++;
        float f = (k - AT[i]) / (AT[i + 1] - AT[i]);
        setColor(COLOURS[i][0] + (COLOURS[i + 1][0] - COLOURS[i][0]) * f, COLOURS[i][1] + (COLOURS[i + 1][1] - COLOURS[i][1]) * f,
                COLOURS[i][2] + (COLOURS[i + 1][2] - COLOURS[i][2]) * f);
    }

    @Override public void tick() {
        xo = x; yo = y; zo = z;
        if (age++ >= lifetime) { remove(); return; }
        double vyBefore = yd;
        move(xd, yd, zd);
        xd *= 0.9; zd *= 0.9; yd = yd * 0.95 - 0.012;
        if (onGround) {
            if (!bounced && vyBefore < 0) { yd = -vyBefore * 0.3; bounced = true; }
            else { xd = zd = yd = 0; }
        }
        colour(age / (float) lifetime);
    }

    @Override public int getLightColor(float pt) { return 0xF000F0; }      // sparks are their own light
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_OPAQUE; }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public Particle createParticle(SimpleParticleType t, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            AnvilSparkParticle p = new AnvilSparkParticle(level, x, y, z, vx, vy, vz);
            p.pickSprite(sprites);
            return p;
        }
    }
}
