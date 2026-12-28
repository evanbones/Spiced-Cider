package com.evandev.spicedcider.mixin.snowyspirit;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.snowyspirit.common.entity.ContainerHolderEntity;
import net.mehvahdjukaar.snowyspirit.integration.LootrCompat;
import net.minecraft.world.entity.Entity;
import noobanidus.mods.lootr.common.api.data.entity.ILootrEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@IfModLoaded("snowyspirit")
@IfModLoaded("lootr")
@Mixin(value = LootrCompat.SledContainerLootrInfoProvider.class, remap = false)
public abstract class SledContainerLootrEntityMixin implements ILootrEntity {

    @Shadow
    @Final
    private ContainerHolderEntity entity;

    @Override
    public Entity asEntity() {
        return this.entity;
    }
}
