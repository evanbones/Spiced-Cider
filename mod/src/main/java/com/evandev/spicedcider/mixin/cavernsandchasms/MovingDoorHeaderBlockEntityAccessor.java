package com.evandev.spicedcider.mixin.cavernsandchasms;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.teamabnormals.caverns_and_chasms.common.block.entity.holdable.MovingDoorHeaderBlockEntity;
import com.teamabnormals.caverns_and_chasms.common.block.holdable.MovingDoorType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@IfModLoaded("caverns_and_chasms")
@Mixin(value = MovingDoorHeaderBlockEntity.class, remap = false)
public interface MovingDoorHeaderBlockEntityAccessor {
    @Accessor("storedBlocks")
    List<MovingDoorType> spicedcider$storedBlocks();
}
