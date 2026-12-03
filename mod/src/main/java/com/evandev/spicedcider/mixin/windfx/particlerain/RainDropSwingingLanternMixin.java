package com.evandev.spicedcider.mixin.windfx.particlerain;

import com.evandev.spicedcider.client.windfx.lantern.LanternBlocks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("particlerain")
@Mixin(targets = "pigcart.particlerain.particle.CustomParticle", remap = false)
public class RainDropSwingingLanternMixin {
    @WrapMethod(method = "onCollision")
    private void spicedcider$passSwingingLanterns(BlockHitResult hit, Operation<Void> original) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && LanternBlocks.swinging(level, hit.getBlockPos())) return;
        original.call(hit);
    }
}
