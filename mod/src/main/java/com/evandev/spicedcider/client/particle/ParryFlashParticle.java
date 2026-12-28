package com.evandev.spicedcider.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class ParryFlashParticle extends TextureSheetParticle {
    private static final int LIFETIME = 6;
    private static final float SIZE = 0.38F;

    private ParryFlashParticle(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        this.lifetime = LIFETIME;
        this.hasPhysics = false;
        this.roll = this.random.nextFloat() * Mth.HALF_PI;
        this.oRoll = this.roll;
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) this.remove();
    }

    @Override
    public float getQuadSize(float partialTick) {
        float progress = Mth.clamp((this.age + partialTick) / LIFETIME, 0.0F, 1.0F);
        return SIZE * Mth.sqrt(progress + 0.15F) * (1.0F - progress * progress);
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            ParryFlashParticle particle = new ParryFlashParticle(level, x, y, z);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
