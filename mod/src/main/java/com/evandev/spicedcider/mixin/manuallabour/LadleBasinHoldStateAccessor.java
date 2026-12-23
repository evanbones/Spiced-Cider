package com.evandev.spicedcider.mixin.manuallabour;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("manual_labour")
@IfModLoaded("create")
@Mixin(targets = "com.evandev.manual_labour.compat.create.impl.LadleBasinInteraction$HoldState", remap = false)
public interface LadleBasinHoldStateAccessor {
    @Accessor("player")
    ServerPlayer spicedcider$player();
}
