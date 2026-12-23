package com.evandev.spicedcider.mixin.minecraft;

import com.evandev.spicedcider.content.entity.HeadedSnowGolem;
import com.evandev.spicedcider.registry.ModPaleGardenBlocks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SnowGolem.class)
public abstract class SnowGolemHeadMixin implements HeadedSnowGolem {
    @Unique
    private static final String SPICEDCIDER$HEAD_KEY = "spicedcider:Head";
    @Unique
    private static final String SPICEDCIDER$PALE_KEY = "spicedcider:PalePumpkin";
    @Unique
    private static final EntityDataAccessor<BlockState> SPICEDCIDER$HEAD = SynchedEntityData.defineId(SnowGolem.class, EntityDataSerializers.BLOCK_STATE);

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void spicedcider$defineHead(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(SPICEDCIDER$HEAD, Blocks.CARVED_PUMPKIN.defaultBlockState());
    }

    @Override
    public Block spicedcider$head() {
        return ((SnowGolem) (Object) this).getEntityData().get(SPICEDCIDER$HEAD).getBlock();
    }

    @Override
    public void spicedcider$setHead(Block head) {
        ((SnowGolem) (Object) this).getEntityData().set(SPICEDCIDER$HEAD, head.defaultBlockState());
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void spicedcider$saveHead(CompoundTag tag, CallbackInfo ci) {
        Block head = this.spicedcider$head();
        if (head != Blocks.CARVED_PUMPKIN) tag.putString(SPICEDCIDER$HEAD_KEY, BuiltInRegistries.BLOCK.getKey(head).toString());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void spicedcider$loadHead(CompoundTag tag, CallbackInfo ci) {
        Block head = Blocks.CARVED_PUMPKIN;
        if (tag.contains(SPICEDCIDER$HEAD_KEY, Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString(SPICEDCIDER$HEAD_KEY));
            if (id != null) head = BuiltInRegistries.BLOCK.getOptional(id).orElse(head);
        } else if (tag.getBoolean(SPICEDCIDER$PALE_KEY)) {
            head = ModPaleGardenBlocks.CARVED_PALE_PUMPKIN.get();
        }
        this.spicedcider$setHead(head);
    }

    @ModifyExpressionValue(method = "shear", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Items;CARVED_PUMPKIN:Lnet/minecraft/world/item/Item;"))
    private Item spicedcider$dropHead(Item original) {
        Item head = this.spicedcider$head().asItem();
        this.spicedcider$setHead(Blocks.CARVED_PUMPKIN);
        return head == Items.AIR ? original : head;
    }
}
