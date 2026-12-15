package com.evandev.spicedcider.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class PanningSparkleParticle extends TextureSheetParticle {
    private static final int FADE_IN_TICKS = 6;
    private static final int FADE_OUT_TICKS = 12;
    private static final float MAX_ALPHA = 0.9F;

    private final float fullSize;

    private PanningSparkleParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z);
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.friction = 0.96F;
        this.gravity = 0.0F;
        this.hasPhysics = false;
        this.lifetime = Mth.randomBetweenInclusive(this.random, 24, 40);
        this.fullSize = this.quadSize * 0.75F;
        this.quadSize = 0.0F;
        this.alpha = 0.0F;
        this.setColor(1.0F, 0.96F, 0.8F);
    }

    @Override
    public void tick() {
        super.tick();
        float fade = this.fade(this.age);
        this.alpha = fade * MAX_ALPHA;
        this.quadSize = this.fullSize * (0.5F + 0.5F * fade);
    }

    private float fade(float age) {
        float in = age / FADE_IN_TICKS;
        float out = (this.lifetime - age) / FADE_OUT_TICKS;
        return Mth.clamp(Math.min(in, out), 0.0F, 1.0F);
    }

    @Override
    public float getQuadSize(float partialTick) {
        return this.fullSize * (0.5F + 0.5F * this.fade(this.age + partialTick));
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            PanningSparkleParticle particle = new PanningSparkleParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
