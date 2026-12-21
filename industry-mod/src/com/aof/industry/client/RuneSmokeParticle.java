package com.aof.industry.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Smoke from the Assembler's stacks: rises slowly, drifts, swells and thins out. It uses vanilla's own smoke sprites,
 * tinted a mossy green-grey to match the magic palette (docs/art/magic-direction.md), the way vanilla tints its dust.
 */
public class RuneSmokeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    protected RuneSmokeParticle(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        xd = vx + (random.nextDouble() - .5) * .006; yd = .025 + vy + random.nextDouble() * .012; zd = vz + (random.nextDouble() - .5) * .006;
        gravity = 0; friction = .96f; hasPhysics = false;
        lifetime = 34 + random.nextInt(20);
        quadSize = .07f + random.nextFloat() * .04f;
        float g = .9f + random.nextFloat() * .1f;
        setColor(.42f * g, .55f * g, .44f * g);
        alpha = .75f;
        setSpriteFromAge(sprites);
    }
    @Override public void tick() {
        super.tick();
        if (!removed) {
            setSpriteFromAge(sprites);
            float k = age / (float) lifetime;
            quadSize *= 1.012f; alpha = .75f * (1 - k * k);
        }
    }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public Particle createParticle(SimpleParticleType t, ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            return new RuneSmokeParticle(level, x, y, z, vx, vy, vz, sprites);
        }
    }
}
