package com.evandev.spicedcider.mixin.oniononion;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("onion_onion")
@Mixin(targets = "com.davigj.onion_onion.neoforge.OONFDataMapUtil", remap = false)
public class OnionCryingAdvancementMixin {
    @Unique
    private static final ResourceLocation spicedcider$ADVANCEMENT = ResourceLocation.fromNamespaceAndPath("spicedcider", "nether/crying_obsidian");

    @WrapOperation(method = "weepingConversions", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", remap = true))
    private static boolean spicedcider$awardCrying(Level level, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        boolean changed = original.call(level, pos, state, flags);
        if (changed && level instanceof ServerLevel server) {
            AdvancementHolder advancement = server.getServer().getAdvancements().get(spicedcider$ADVANCEMENT);
            if (advancement != null) {
                for (ServerPlayer player : server.players()) {
                    if (player.blockPosition().closerThan(pos, 8)) player.getAdvancements().award(advancement, "crying_obsidian");
                }
            }
        }
        return changed;
    }
}
