package com.evandev.spicedcider.mixin.manuallabour;

import com.evandev.manual_labour.content.block.entity.AbstractMortarBlockEntity;
import com.evandev.manual_labour.recipe.MortarProcess;
import com.evandev.spicedcider.compat.manuallabour.MortarBrewing;
import com.evandev.spicedcider.content.dripping.DryMortars;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import org.spongepowered.asm.mixin.Mixin;

import java.util.Optional;

@IfModLoaded("manual_labour")
@IfModLoaded("create")
@Mixin(AbstractMortarBlockEntity.class)
public class MortarBrewingMixin {

    @WrapMethod(method = "findMixingProcess")
    private Optional<MortarProcess> spicedcider$brewLikeBasin(Operation<Optional<MortarProcess>> original) {
        if (DryMortars.brewing()) {
            Optional<MortarProcess> brewing = MortarBrewing.find((AbstractMortarBlockEntity) (Object) this);
            if (brewing.isPresent()) return brewing;
        }
        return original.call();
    }
}
