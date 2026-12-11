package com.evandev.spicedcider.mixin.reliablebackpacks;

import com.evandev.spicedcider.compat.reliablebackpacks.WornBackpackItems;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("reliable_backpacks")
@Mixin(Player.class)
public abstract class PlayerBackpackProjectileMixin {
    @WrapOperation(method = "getProjectile", at = @At(value = "INVOKE", ordinal = 2,
            target = "Lnet/neoforged/neoforge/common/CommonHooks;getProjectile(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack spicedcider$backpackAmmo(LivingEntity entity, ItemStack weapon, ItemStack ammo, Operation<ItemStack> original) {
        if (ammo.isEmpty() && weapon.getItem() instanceof ProjectileWeaponItem item) {
            ItemStack lent = WornBackpackItems.lend((Player) (Object) this, item.getAllSupportedProjectiles(weapon));
            if (!lent.isEmpty()) ammo = lent;
        }
        return original.call(entity, weapon, ammo);
    }
}
