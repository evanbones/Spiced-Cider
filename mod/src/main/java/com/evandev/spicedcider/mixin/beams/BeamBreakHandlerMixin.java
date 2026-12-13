package com.evandev.spicedcider.mixin.beams;

import com.evandev.spicedcider.compat.beams.BeamTargets;
import com.evandev.spicedcider.compat.beams.BeamMaterials;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.syl.beams.blockentities.BeamBlockEntity;
import com.syl.beams.event.BeamBreakHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("beams")
@Mixin(value = BeamBreakHandler.class, remap = false)
public class BeamBreakHandlerMixin {

    @WrapOperation(method = "breakOneLinkAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V", remap = true))
    private static void spicedcider$materialBreakSound(Level level, Player player, BlockPos pos, SoundEvent sound, SoundSource source, float volume, float pitch, Operation<Void> original, @Local BeamBlockEntity.BeamLink target) {
        BlockState reference = BeamMaterials.reference(target);
        original.call(level, player, pos, reference != null ? reference.getSoundType().getBreakSound() : sound, source, volume, pitch);
    }

    @WrapOperation(method = "breakOneLinkAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;popResource(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;)V", remap = true))
    private static void spicedcider$materialNeedsTool(Level level, BlockPos pos, ItemStack stack, Operation<Void> original, @Local(argsOnly = true) ServerPlayer player, @Local BeamBlockEntity.BeamLink target) {
        BlockState reference = BeamMaterials.reference(target);
        if (reference != null && !player.hasCorrectToolForDrops(reference)) return;
        original.call(level, pos, stack);
    }

    @WrapOperation(method = "breakOneLinkAt", at = @At(value = "INVOKE", target = "Lcom/syl/beams/blocks/beam/BeamAnchorBlock;findTargetedLink(Lnet/minecraft/core/BlockPos;Lcom/syl/beams/blockentities/BeamBlockEntity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lcom/syl/beams/blockentities/BeamBlockEntity$BeamLink;"))
    private static BeamBlockEntity.BeamLink spicedcider$hitBoxFallback(BlockPos pos, BeamBlockEntity be, Vec3 from, Vec3 to, Operation<BeamBlockEntity.BeamLink> original) {
        BeamBlockEntity.BeamLink link = original.call(pos, be, from, to);
        if (link != null) return link;
        return BeamTargets.hitBoxLink(be, from, to);
    }
}
