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

public class ThermalSteamParticle extends TextureSheetParticle {
    private static final float MAX_ALPHA = 0.42F;

    private final SpriteSet sprites;
    private final float initialSize;
    private final double seed;

    private ThermalSteamParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites, float r, float g, float b) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.lifetime = 50 + this.random.nextInt(40);
        this.gravity = -0.004F;
        this.friction = 0.94F;
        this.hasPhysics = false;
        this.xd = xSpeed + (this.random.nextFloat() - 0.5F) * 0.006F;
        this.yd = ySpeed + 0.012F + this.random.nextFloat() * 0.01F;
        this.zd = zSpeed + (this.random.nextFloat() - 0.5F) * 0.006F;
        this.seed = this.random.nextDouble() * Mth.TWO_PI;
        this.initialSize = 0.18F + this.random.nextFloat() * 0.1F;
        this.quadSize = this.initialSize;
        float tone = (this.random.nextFloat() - 0.5F) * 0.04F;
        this.rCol = Mth.clamp(r + tone, 0.0F, 1.0F);
        this.gCol = Mth.clamp(g + tone, 0.0F, 1.0F);
        this.bCol = Mth.clamp(b + tone, 0.0F, 1.0F);
        this.alpha = 0.0F;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) return;
        float age = Mth.clamp((float) this.age / this.lifetime, 0.0F, 1.0F);
        this.xd += Math.sin(this.age * 0.12 + this.seed) * 0.0006;
        this.zd += Math.cos(this.age * 0.1 + this.seed) * 0.0006;
        this.quadSize = this.initialSize * (1.0F + age * 1.6F);
        float fadeIn = Mth.clamp(age / 0.2F, 0.0F, 1.0F);
        float fadeOut = Mth.clamp((1.0F - age) / 0.45F, 0.0F, 1.0F);
        this.alpha = MAX_ALPHA * fadeIn * fadeOut;
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return VentSmokeParticle.MERGED_PLUME;
    }

    public record Provider(SpriteSet sprites, float r, float g, float b) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new ThermalSteamParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites, this.r, this.g, this.b);
        }
    }
}
