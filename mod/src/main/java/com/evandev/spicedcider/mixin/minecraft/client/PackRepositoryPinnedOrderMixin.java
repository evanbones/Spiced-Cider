package com.evandev.spicedcider.mixin.minecraft.client;

import com.evandev.spicedcider.client.resource.PinnedPackOrder;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(PackRepository.class)
public abstract class PackRepositoryPinnedOrderMixin {

    @ModifyReturnValue(method = "rebuildSelected", at = @At("RETURN"))
    private List<Pack> spicedcider$playerPacksAbovePinned(List<Pack> selected) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || (Object) this != minecraft.getResourcePackRepository()) {
            return selected;
        }
        return PinnedPackOrder.apply(selected);
    }
}
