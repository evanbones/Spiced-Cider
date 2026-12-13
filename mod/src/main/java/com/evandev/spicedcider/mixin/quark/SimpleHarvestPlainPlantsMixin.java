package com.evandev.spicedcider.mixin.quark;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.violetmoon.quark.content.tweaks.module.SimpleHarvestModule;
import org.violetmoon.zeta.event.load.ZConfigChanged;

@IfModLoaded("quark")
@Mixin(value = SimpleHarvestModule.class, remap = false)
public class SimpleHarvestPlainPlantsMixin {

    @Inject(method = "configChanged", at = @At("TAIL"))
    private void spicedcider$dropPlantsWithoutClicks(ZConfigChanged event, CallbackInfo ci) {
        SimpleHarvestModule.rightClickCrops.removeIf(block ->
                !SimpleHarvestModule.rightClickableBlocks.contains(BuiltInRegistries.BLOCK.getKey(block).toString())
                        && !spicedcider$handlesClicks(block));
    }

    private static boolean spicedcider$handlesClicks(Block block) {
        for (Class<?> c = block.getClass(); c != null && c != BushBlock.class && c != Block.class; c = c.getSuperclass()) {
            for (var method : c.getDeclaredMethods()) {
                String name = method.getName();
                if (name.equals("useWithoutItem") || name.equals("useItemOn")) return true;
            }
        }
        return false;
    }
}
