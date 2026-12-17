package com.evandev.spicedcider.mixin.tide;

import com.evandev.spicedcider.compat.tide.TideHookEffects;
import com.evandev.spicedcider.content.handler.FishingMagnet;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.li64.tide.data.TideFishingManager;
import com.li64.tide.data.fishing.CatchResult;
import com.li64.tide.data.fishing.FishingContext;
import com.li64.tide.data.rods.BaitContents;
import com.li64.tide.registries.entities.misc.fishing.TideFishingHook;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


@IfModLoaded("tide")
@Mixin(value = TideFishingHook.class, remap = false)
public class TideFishingHookMixin {

    @Shadow
    protected TideFishingHook.CatchType catchType;

    @Inject(method = "retrieve(Z)V", at = @At("HEAD"))
    private void spicedcider$perfectCatchReward(boolean perfectCatch, CallbackInfo ci) {
        if (perfectCatch && this.catchType == TideFishingHook.CatchType.FISH) {
            TideHookEffects.rewardPerfectCatch((TideFishingHook) (Object) this);
        }
    }

    @Inject(method = "retrieve(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;)I", at = @At("HEAD"))
    private void spicedcider$magnetStart(ItemStack rod, ServerLevel level, Player player, CallbackInfoReturnable<Integer> cir) {
        FishingMagnet.begin(player);
    }

    @Inject(method = "retrieve(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;)I", at = @At("RETURN"))
    private void spicedcider$magnetEnd(ItemStack rod, ServerLevel level, Player player, CallbackInfoReturnable<Integer> cir) {
        FishingMagnet.end();
    }

    @ModifyVariable(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;IIFLnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private static int spicedcider$lureEffect(int lureSpeed, @Local(argsOnly = true) Player player) {
        return TideHookEffects.lureSpeed(player, lureSpeed);
    }

    @ModifyVariable(method = "<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;IIFLnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"), argsOnly = true)
    private static float spicedcider$lightHookCast(float charge, @Local(argsOnly = true) ItemStack rod) {
        return TideHookEffects.castCharge(rod, charge);
    }

    @ModifyArg(method = "getContext", at = @At(value = "INVOKE", target = "Lcom/li64/tide/data/fishing/FishingContext;<init>(Lnet/minecraft/server/level/ServerLevel;Lcom/li64/tide/registries/entities/misc/fishing/TideFishingHook;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/core/BlockPos;ILjava/lang/String;Lnet/minecraft/core/Holder;Lnet/minecraft/core/Holder;Lnet/minecraft/resources/ResourceKey;FILcom/li64/tide/compat/seasons/Season;)V"), index = 6)
    private int spicedcider$hookLuck(int luck) {
        return TideHookEffects.luck((TideFishingHook) (Object) this, luck);
    }

    @WrapOperation(method = "retrieve(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/player/Player;)I", at = @At(value = "INVOKE", target = "Lcom/li64/tide/data/rods/BaitContents$Mutable;shrinkAll()V"))
    private void spicedcider$necromiumKeepsBait(BaitContents.Mutable contents, Operation<Void> original) {
        if (!TideHookEffects.keepsBait((TideFishingHook) (Object) this)) original.call(contents);
    }

    @WrapOperation(method = "selectCatch", at = @At(value = "INVOKE", target = "Lcom/li64/tide/util/TideUtils;getLootTable(Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/server/MinecraftServer;)Lnet/minecraft/world/level/storage/loot/LootTable;"))
    private LootTable spicedcider$lavaFallbackJunk(ResourceKey<LootTable> key, MinecraftServer server, Operation<LootTable> original) {
        TideFishingHook hook = (TideFishingHook) (Object) this;
        if (hook.level().getFluidState(hook.blockPosition()).is(FluidTags.LAVA)) {
            key = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("tide", "gameplay/fishing/junk_lava"));
        }
        return original.call(key, server);
    }

    @WrapOperation(method = "selectCatch", at = @At(value = "INVOKE", target = "Lcom/li64/tide/data/TideFishingManager;selectCatch(Lcom/li64/tide/data/fishing/FishingContext;)Lcom/li64/tide/data/fishing/CatchResult;"))
    private CatchResult spicedcider$rerollEmptyCatch(TideFishingManager manager, FishingContext context, Operation<CatchResult> original) {
        CatchResult result = original.call(manager, context);
        for (int i = 0; i < 8 && result.isEmpty(); i++) {
            result = original.call(manager, context);
        }
        return result;
    }
}
