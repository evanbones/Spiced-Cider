package com.evandev.spicedcider.mixin.cavernsandchasms;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.caverns_and_chasms.common.block.entity.holdable.MovingDoorBlockEntity;
import com.teamabnormals.caverns_and_chasms.common.block.holdable.MovingDoorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@IfModLoaded("caverns_and_chasms")
@Mixin(value = MovingDoorBlockEntity.class, remap = false)
public interface MovingDoorBlockEntityAccessor {
    @Accessor("openness")
    void spicedcider$setOpenness(double openness);

    @Accessor("isBelowBottom")
    void spicedcider$setBelowBottom(boolean belowBottom);

    @Accessor("belowDoorType")
    void spicedcider$setBelowDoorType(MovingDoorType type);

    @Accessor("visualOpenness")
    double spicedcider$visualOpenness();

    @Accessor("visualOpennessOld")
    void spicedcider$setVisualOpennessOld(double openness);
}
