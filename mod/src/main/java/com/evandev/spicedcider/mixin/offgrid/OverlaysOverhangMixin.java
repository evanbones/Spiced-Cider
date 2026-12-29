package com.evandev.spicedcider.mixin.offgrid;

import com.evandev.spicedcider.compat.offgrid.OverhangShapes;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.tazer.offgrid.world.Occupant;
import dev.tazer.offgrid.world.Overlays;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@IfModLoaded("offgrid")
@Mixin(value = Overlays.class, remap = false)
public class OverlaysOverhangMixin {

    @WrapMethod(method = "blockers")
    private static List<Occupant> spicedcider$ignorePlacedOverhang(Level level, Occupant block, VoxelShape shape, @Nullable Occupant self, boolean sitters, Operation<List<Occupant>> original) {
        return original.call(level, block, OverhangShapes.withinCell(shape, block.offset()), self, sitters);
    }

    @ModifyReturnValue(method = "solidOutline", at = @At("RETURN"))
    private static VoxelShape spicedcider$ignoreResidentOverhang(VoxelShape outline, Level level, Occupant occupant) {
        return OverhangShapes.withinCell(outline, occupant.offset());
    }
}
