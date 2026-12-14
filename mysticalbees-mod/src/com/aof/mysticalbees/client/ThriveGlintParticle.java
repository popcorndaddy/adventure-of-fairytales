package com.aof.mysticalbees.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/** The Thrive Glint over a Thriving crop: a violet bud opens into a twinkle and fades as it drifts up about 0.4 blocks. */
public class ThriveGlintParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    ThriveGlintParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        lifetime = 30;
        gravity = 0;
        friction = 1.0f;
        hasPhysics = false;
        xd = 0; zd = 0;
        yd = 0.4 / lifetime;
        quadSize = 0.125f;
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (!removed) setSpriteFromAge(sprites);
        float t = (float) age / lifetime;
        alpha = t < 0.6f ? 1f : 1f - smooth((t - 0.6f) / 0.4f);   // holds, then eases out
    }

    private static float smooth(float x) { x = Math.max(0, Math.min(1, x)); return x * x * (3 - 2 * x); }

    @Override
    public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    @Override
    protected int getLightColor(float partialTick) { return 0xF000F0; }   // full-bright, like other magic sparkles

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) { this.sprites = sprites; }
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double dx, double dy, double dz) {
            return new ThriveGlintParticle(level, x, y, z, sprites);
        }
    }
}
