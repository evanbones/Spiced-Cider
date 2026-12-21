package com.evandev.spicedcider.mixin.smoothanimations;

import com.evandev.spicedcider.compat.smoothanimations.HeldFallingBlocks;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@IfModLoaded("smooth_animations")
@Mixin(ClientLevel.class)
public class ClientLevelHeldFallingBlockMixin {

    @WrapMethod(method = "removeEntity")
    private void spicedcider$trackHeldFallingBlock(int id, Entity.RemovalReason reason, Operation<Void> original) {
        ClientLevel self = (ClientLevel) (Object) this;
        Entity entity = self.getEntity(id);
        original.call(id, reason);
        if (entity instanceof FallingBlockEntity && !entity.isRemoved()) HeldFallingBlocks.held(self, entity);
    }
}
