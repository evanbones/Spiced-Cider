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

public class ParrySparkParticle extends TextureSheetParticle {
    private final float startSize;

    private ParrySparkParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z);
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.friction = 0.9F;
        this.gravity = 0.7F;
        this.lifetime = Mth.randomBetweenInclusive(this.random, 8, 16);
        this.startSize = 0.05F + this.random.nextFloat() * 0.05F;
    }

    @Override
    public void tick() {
        super.tick();
        float heat = 1.0F - (float) this.age / this.lifetime;
        this.setColor(1.0F, 0.45F + 0.55F * heat, 0.15F + 0.75F * heat * heat);
    }

    @Override
    public float getQuadSize(float partialTick) {
        return this.startSize * Mth.clamp(1.0F - (this.age + partialTick) / this.lifetime, 0.0F, 1.0F);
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
            ParrySparkParticle particle = new ParrySparkParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
