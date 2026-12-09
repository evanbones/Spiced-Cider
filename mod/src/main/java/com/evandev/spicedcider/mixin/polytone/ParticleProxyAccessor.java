package com.evandev.spicedcider.mixin.polytone;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.polytone.common.expressions.proxies.ParticleProxy;
import net.minecraft.client.particle.Particle;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("polytone")
@Mixin(value = ParticleProxy.class, remap = false)
public interface ParticleProxyAccessor {

    @Accessor("particle")
    Particle spicedcider$particle();

    @Accessor("level")
    Level spicedcider$level();
}
