package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = ClientLevel.class, priority = 2000)
public abstract class ClientLevelSkyColorCacheMixin {
    @Unique
    private Vec3 spicedcider$skyPos;
    @Unique
    private float spicedcider$skyPartialTick;
    @Unique
    private long spicedcider$skyGameTime;
    @Unique
    private int spicedcider$skyFlash;
    @Unique
    private Vec3 spicedcider$skyColor;

    @WrapMethod(method = "getSkyColor")
    private Vec3 spicedcider$cacheSkyColor(Vec3 pos, float partialTick, Operation<Vec3> original) {
        ClientLevel level = (ClientLevel) (Object) this;
        long gameTime = level.getGameTime();
        int flash = level.getSkyFlashTime();
        if (spicedcider$skyColor != null && partialTick == spicedcider$skyPartialTick && gameTime == spicedcider$skyGameTime
                && flash == spicedcider$skyFlash && pos.equals(spicedcider$skyPos)) {
            return spicedcider$skyColor;
        }
        Vec3 color = original.call(pos, partialTick);
        spicedcider$skyPos = pos;
        spicedcider$skyPartialTick = partialTick;
        spicedcider$skyGameTime = gameTime;
        spicedcider$skyFlash = flash;
        spicedcider$skyColor = color;
        return color;
    }
}
