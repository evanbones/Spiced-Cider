package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.compat.spelunkery.ChannelItemDrift;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.item.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@IfModLoaded("spelunkery")
@Mixin(ItemEntity.class)
public abstract class ItemEntityChannelDriftMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void spicedcider$channelDrift(CallbackInfo ci) {
        ChannelItemDrift.tick((ItemEntity) (Object) this);
    }
}
