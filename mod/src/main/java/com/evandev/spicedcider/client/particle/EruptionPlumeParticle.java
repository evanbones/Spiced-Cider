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

public class EruptionPlumeParticle extends TextureSheetParticle {
    private static final float FADE_FROM = 0.55F;

    private final SpriteSet sprites;
    private final float initialSize;
    private final float targetSize;
    private final float spreadX;
    private final float spreadZ;

    private EruptionPlumeParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites, float shade, int lifetime) {
        super(level, x, y, z);
        this.sprites = sprites;
        this.lifetime = lifetime + this.random.nextInt(lifetime / 2 + 1);
        this.friction = 0.88F;
        this.gravity = -0.012F;
        this.hasPhysics = true;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        float angle = this.random.nextFloat() * Mth.TWO_PI;
        float spread = 0.004F + this.random.nextFloat() * 0.006F;
        this.spreadX = Mth.cos(angle) * spread;
        this.spreadZ = Mth.sin(angle) * spread;
        this.initialSize = 0.3F + this.random.nextFloat() * 0.2F;
        this.targetSize = this.initialSize * (4.0F + this.random.nextFloat() * 2.0F);
        this.quadSize = this.initialSize;
        float tone = shade + (this.random.nextFloat() - 0.5F) * 0.08F;
        this.rCol = tone;
        this.gCol = tone;
        this.bCol = tone;
        this.alpha = 0.95F;
        this.setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        float speed = (float) Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
        float slowed = Mth.clamp(1.0F - speed * 3.0F, 0.0F, 1.0F);
        this.xd += this.spreadX * slowed;
        this.zd += this.spreadZ * slowed;
        super.tick();
        if (this.removed) return;
        float age = Mth.clamp((float) this.age / this.lifetime, 0.0F, 1.0F);
        this.quadSize = Mth.lerp(Mth.sqrt(age), this.initialSize, this.targetSize);
        float fade = age <= FADE_FROM ? 0.0F : (age - FADE_FROM) / (1.0F - FADE_FROM);
        this.alpha = 0.95F * (1.0F - fade * fade);
        this.setSpriteFromAge(this.sprites);
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return VentSmokeParticle.MERGED_PLUME;
    }

    public record Provider(SpriteSet sprites, float shade, int lifetime) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            return new EruptionPlumeParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites, this.shade, this.lifetime);
        }
    }
}
