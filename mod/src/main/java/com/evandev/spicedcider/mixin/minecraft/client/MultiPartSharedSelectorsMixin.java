package com.evandev.spicedcider.mixin.minecraft.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.block.model.multipart.MultiPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.MultiPartBakedModel;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.function.Function;

@Mixin(MultiPart.class)
public abstract class MultiPartSharedSelectorsMixin {
    @Unique
    @Nullable
    private MultiPartBakedModel spicedcider$baked;
    @Unique
    @Nullable
    private ModelState spicedcider$bakedState;

    @WrapMethod(method = "bake")
    private BakedModel spicedcider$shareSelectors(ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter,
                                                  ModelState state, Operation<BakedModel> original) {
        MultiPartBakedModel baked = this.spicedcider$baked;
        if (baked != null && state.equals(this.spicedcider$bakedState)) {
            return new MultiPartBakedModel(((MultiPartBakedModelAccessor) baked).spicedcider$getSelectors());
        }
        BakedModel result = original.call(baker, spriteGetter, state);
        if (result != null && result.getClass() == MultiPartBakedModel.class) {
            this.spicedcider$bakedState = state;
            this.spicedcider$baked = (MultiPartBakedModel) result;
        }
        return result;
    }
}
