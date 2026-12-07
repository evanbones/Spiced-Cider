package com.evandev.spicedcider.mixin.leaks;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.syl.beams.targeting.BeamTargeting;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@IfModLoaded("beams")
@Mixin(value = BeamTargeting.class, remap = false)
public interface BeamTargetingAccessor {
    @Accessor("lastClientLevel")
    static void spicedcider$setLastClientLevel(Level level) {
        throw new AssertionError();
    }

    @Accessor("lastClientResult")
    static void spicedcider$setLastClientResult(Optional<BeamTargeting.Result> result) {
        throw new AssertionError();
    }
}
