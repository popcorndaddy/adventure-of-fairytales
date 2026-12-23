package com.aof.mysticalbees.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Sleepyhead's "Z" (owner, 22 Dec, the rare Moon Bee in a nightcap): a small pale-lilac letter that rises about half a
 * block from the bee, swaying gently side to side as it grows from small to full size, then fades. Two in a row make
 * the "Zz".
 */
public class SleepZParticle extends TextureSheetParticle {
    private final double baseX, baseZ, sway;

    SleepZParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        lifetime = 40;
        gravity = 0;
        friction = 1.0f;
        hasPhysics = false;
        xd = 0; zd = 0;
        yd = 0.55 / lifetime;
        baseX = x; baseZ = z;
        sway = random.nextBoolean() ? 1 : -1;
        quadSize = 0.06f;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        float t = (float) age / lifetime;
        quadSize = 0.06f + 0.06f * smooth(Math.min(1f, t * 2f));                 // grows over the first half
        double side = Math.sin(t * Math.PI * 2) * 0.08 * sway;                     // one slow sway
        setPos(baseX + side, y, baseZ);
        alpha = t < 0.6f ? 1f : 1f - smooth((t - 0.6f) / 0.4f);                   // holds, then fades out
    }

    private static float smooth(float x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }

    @Override
    public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    @Override
    protected int getLightColor(float partialTick) { return 0xF000F0; }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) { this.sprites = sprites; }
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new SleepZParticle(level, x, y, z, sprites);
        }
    }
}
