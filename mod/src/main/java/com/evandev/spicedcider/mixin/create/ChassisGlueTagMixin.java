package com.evandev.spicedcider.mixin.create;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.contraptions.chassis.AbstractChassisBlock;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("create")
@Mixin(value = AbstractChassisBlock.class)
public class ChassisGlueTagMixin {
    @Unique
    private static final TagKey<Item> SPICEDCIDER$CHASSIS_GLUE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("spicedcider", "chassis_glue"));

    @WrapOperation(method = "useItemOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean spicedcider$chassisGlue(ItemStack stack, TagKey<Item> tag, Operation<Boolean> original) {
        if (tag == Tags.Items.SLIMEBALLS) return original.call(stack, SPICEDCIDER$CHASSIS_GLUE);
        return original.call(stack, tag);
    }

    @ModifyExpressionValue(method = "useItemOn", at = @At(value = "FIELD", target = "Lnet/minecraft/core/particles/ParticleTypes;ITEM_SLIME:Lnet/minecraft/core/particles/SimpleParticleType;"))
    private SimpleParticleType spicedcider$glueParticle(SimpleParticleType original, @Local(argsOnly = true) ItemStack stack) {
        return stack.isEmpty() || stack.is(Tags.Items.SLIMEBALLS) ? original : ParticleTypes.FALLING_HONEY;
    }
}
