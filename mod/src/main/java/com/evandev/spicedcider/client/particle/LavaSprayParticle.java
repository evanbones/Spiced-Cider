package com.evandev.spicedcider.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

public class LavaSprayParticle extends TextureSheetParticle {
    private final float initialSize;

    private LavaSprayParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z);
        this.lifetime = 40 + this.random.nextInt(20);
        this.gravity = 0.9F;
        this.friction = 0.99F;
        this.hasPhysics = true;
        this.xd = xSpeed;
        this.yd = ySpeed;
        this.zd = zSpeed;
        this.initialSize = 0.12F + this.random.nextFloat() * 0.1F;
        this.quadSize = this.initialSize;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.removed) return;
        this.quadSize = this.initialSize * (1.0F - (float) this.age / this.lifetime * 0.6F);
        if (this.random.nextFloat() < 0.3F) {
            this.level.addParticle(ParticleTypes.SMOKE, this.x, this.y, this.z, this.xd * 0.2, 0.02, this.zd * 0.2);
        }
        if (this.onGround) {
            this.level.addParticle(ParticleTypes.SMOKE, this.x, this.y + 0.05, this.z, 0.0, 0.04, 0.0);
            this.remove();
        }
    }

    @Override
    public int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(@NotNull SimpleParticleType type, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            LavaSprayParticle particle = new LavaSprayParticle(level, x, y, z, xSpeed, ySpeed, zSpeed);
            particle.pickSprite(this.sprites);
            return particle;
        }
    }
}
