package com.evandev.spicedcider.mixin.supplementaries;

import com.evandev.spicedcider.content.item.ExplorerMapMarkers;
import com.evandev.spicedcider.content.item.ExplorerMapNames;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.supplementaries.common.entities.trades.AdventurerMapsHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("supplementaries")
@Mixin(value = AdventurerMapsHandler.class, remap = false)
public class AdventurerMapsStructureMixin {

    @ModifyVariable(method = "createStructureMap", at = @At("HEAD"), argsOnly = true)
    private static ResourceLocation spicedcider$structureMarker(ResourceLocation decoration, ServerLevel level, BlockPos pos, Holder<Structure> structure) {
        return ExplorerMapMarkers.forStructure(level, structure, decoration);
    }

    @Inject(method = "createStructureMap", at = @At("RETURN"))
    private static void spicedcider$recordStructure(ServerLevel level, BlockPos pos, Holder<Structure> structure, int zoom, ResourceLocation decoration, String name, int color, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack map = cir.getReturnValue();
        structure.unwrapKey().ifPresent(key -> {
            map.set(ModDataComponents.MAP_STRUCTURE.get(), key.location());
            map.set(DataComponents.ITEM_NAME, ExplorerMapNames.explorerMap(name != null ? ExplorerMapNames.key(name) : ExplorerMapNames.structure(key.location())));
        });
    }
}
