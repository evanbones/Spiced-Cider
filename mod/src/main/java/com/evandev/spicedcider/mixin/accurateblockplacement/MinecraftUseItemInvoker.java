package com.evandev.spicedcider.mixin.accurateblockplacement;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@IfModLoaded("accurateblockplacement")
@Mixin(Minecraft.class)
public interface MinecraftUseItemInvoker {
    @Invoker("startUseItem")
    void spicedcider$startUseItem();
}
