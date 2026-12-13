package com.evandev.spicedcider.mixin.milkyway;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.blueprint.common.world.storage.tracking.SyncType;
import com.teamabnormals.blueprint.common.world.storage.tracking.TrackedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("milky_way")
@Mixin(targets = "com.davigj.milky_way.core.MilkyWay", remap = false)
public class MilkTimersSyncMixin {

    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/teamabnormals/blueprint/common/world/storage/tracking/TrackedData$Builder;build()Lcom/teamabnormals/blueprint/common/world/storage/tracking/TrackedData;"))
    private static TrackedData<?> spicedcider$syncMilkTimers(TrackedData.Builder<?> builder, Operation<TrackedData<?>> original) {
        return original.call(builder.setSyncType(SyncType.TO_CLIENTS));
    }
}
