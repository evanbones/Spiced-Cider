package com.evandev.spicedcider.client.flowers;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.modernfix.HangingFruitLazyModelWrapping;
import com.evandev.spicedcider.content.flowers.FlowerClusters;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.Map;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public final class FlowerClusterModels {
    public static BakedModel wrap(ModelResourceLocation location, BakedModel model) {
        if (model == null || model instanceof FlowerClusterModel) return model;
        int count = FlowerClusterModel.countOf(location);
        return count > 1 ? new FlowerClusterModel(model, Math.min(count, FlowerClusters.MAX)) : model;
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        if (ModList.get().isLoaded("modernfix") && HangingFruitLazyModelWrapping.bakesLazily(event.getModelBakery())) return;
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (Block block : BuiltInRegistries.BLOCK) {
            for (BlockState state : block.getStateDefinition().getPossibleStates()) {
                if (FlowerClusters.count(state) <= 1) continue;
                ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);
                BakedModel model = models.get(location);
                if (model != null) models.put(location, wrap(location, model));
            }
        }
    }
}
