package com.evandev.spicedcider.mixin.minecraft;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockBehaviour.class)
public interface BlockBehaviourSoundTypeAccessor {
    @Mutable
    @Accessor("soundType")
    void spicedcider$setSoundType(SoundType soundType);
}
