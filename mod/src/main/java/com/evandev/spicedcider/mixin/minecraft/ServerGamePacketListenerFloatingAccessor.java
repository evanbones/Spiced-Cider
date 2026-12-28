package com.evandev.spicedcider.mixin.minecraft;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerGamePacketListenerImpl.class)
public interface ServerGamePacketListenerFloatingAccessor {

    @Accessor("aboveGroundTickCount")
    void spicedcider$setAboveGroundTickCount(int ticks);

    @Accessor("aboveGroundVehicleTickCount")
    void spicedcider$setAboveGroundVehicleTickCount(int ticks);
}
