package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackItems;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@IfModLoaded("reliable_backpacks")
@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponBackpackAmmoMixin {
    @Inject(method = "useAmmo", at = @At("RETURN"))
    private static void spicedcider$returnBackpackAmmo(ItemStack weapon, ItemStack ammo, LivingEntity shooter, boolean intangible,
                                                       CallbackInfoReturnable<ItemStack> cir) {
        WornBackpackItems.returnLent(shooter, ammo);
    }
}
