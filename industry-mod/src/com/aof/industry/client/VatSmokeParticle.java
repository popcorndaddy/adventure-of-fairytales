package com.aof.industry.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * Smoke and steam from the Mixing Vat, in the colour of what it is making (owner, 21 Dec: pink dye, pink smoke; a potion's
 * colour; plain steam for food). Vanilla's own smoke sprites, tinted. The colour comes in as the speed (red, green, blue from
 * 0 to 1), as vanilla's potion swirls do; the particle chooses its own drift.
 */
public class VatSmokeParticle extends TextureSheetParticle {
    private final SpriteSet sprites;
    protected VatSmokeParticle(ClientLevel level, double x, double y, double z, double r, double g, double b, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        xd = (random.nextDouble() - .5) * .008; yd = .03 + random.nextDouble() * .015; zd = (random.nextDouble() - .5) * .008;
        gravity = 0; friction = .955f; hasPhysics = false;
        lifetime = 30 + random.nextInt(18);
        quadSize = .06f + random.nextFloat() * .035f;
        float k = .92f + random.nextFloat() * .08f;
        setColor((float) r * k, (float) g * k, (float) b * k);
        alpha = .8f;
        setSpriteFromAge(sprites);
    }
    @Override public void tick() {
        super.tick();
        if (!removed) {
            setSpriteFromAge(sprites);
            float k = age / (float) lifetime;
            quadSize *= 1.015f; alpha = .8f * (1 - k * k);
        }
    }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) { this.sprites = sprites; }
        @Override public Particle createParticle(SimpleParticleType t, ClientLevel level, double x, double y, double z, double r, double g, double b) {
            return new VatSmokeParticle(level, x, y, z, r, g, b, sprites);
        }
    }
}
