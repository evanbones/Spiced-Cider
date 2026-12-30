package com.evandev.spicedcider.mixin.obe;

import com.evandev.spicedcider.compat.obe.NestedModelBakes;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import fr.madu59.obe.client.renderer.blockentity.ext.BlockEntityExt;
import fr.madu59.obe.client.model.bakery.ModelBaker;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.Consumer;

@IfModLoaded("obe")
@Mixin(value = ModelBaker.class, remap = false)
public class ModelBakerNestedBakeMixin {
    @WrapMethod(method = "updateModel")
    private static void spicedcider$deferNested(BlockEntityExt ext, Consumer<BlockEntity> onUpdate, Operation<Void> original) {
        if (NestedModelBakes.isBaking()) {
            NestedModelBakes.defer((BlockEntity) ext, onUpdate);
            return;
        }
        original.call(ext, onUpdate);
    }

    @WrapMethod(method = "bakeModel")
    private static BakedModel spicedcider$markBlockEntityBake(BlockEntity blockEntity, BlockState state, Operation<BakedModel> original) {
        return NestedModelBakes.bake(() -> original.call(blockEntity, state));
    }

    @WrapMethod(method = "bakeEntityModel(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/client/resources/model/BakedModel;")
    private static BakedModel spicedcider$markEntityBake(Entity entity, Operation<BakedModel> original) {
        return NestedModelBakes.bake(() -> original.call(entity));
    }
}
