package com.evandev.spicedcider.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(StructureTemplate.class)
public class StructureTemplateAttachedEntityMixin {
    @WrapOperation(method = "addEntitiesToWorld", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate;createEntityIgnoreException(Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/nbt/CompoundTag;)Ljava/util/Optional;"))
    private static Optional<Entity> spicedcider$moveAttachedBlock(ServerLevelAccessor level, CompoundTag tag, Operation<Optional<Entity>> original) {
        if (tag.contains("TileX", Tag.TAG_ANY_NUMERIC)) {
            ListTag pos = tag.getList("Pos", Tag.TAG_DOUBLE);
            if (pos.size() == 3) {
                tag.putInt("TileX", (int) Math.floor(pos.getDouble(0)));
                tag.putInt("TileY", (int) Math.floor(pos.getDouble(1)));
                tag.putInt("TileZ", (int) Math.floor(pos.getDouble(2)));
            }
        }
        return original.call(level, tag);
    }
}
