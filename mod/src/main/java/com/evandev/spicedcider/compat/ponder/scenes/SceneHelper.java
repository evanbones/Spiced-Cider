package com.evandev.spicedcider.compat.ponder.scenes;

import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

final class SceneHelper {

    static void cuboid(SceneBuilder scene, SceneBuildingUtil util, BlockPos origin, int width) {
        for (BlockPos pos : Cuboid.positions(origin, width, width)) {
            BlockPos offset = pos.subtract(origin);
            editCuboid(scene, util, pos, tag -> {
                tag.putIntArray("Offset", new int[]{offset.getX(), offset.getY(), offset.getZ()});
                tag.putInt("Width", width);
                tag.putInt("Height", width);
            });
        }
    }

    static void port(SceneBuilder scene, SceneBuildingUtil util, BlockPos pos, Direction side, int mode) {
        int shift = side.get3DDataValue() * Cuboid.PORT_BITS;
        editCuboid(scene, util, pos, tag -> tag.putInt("Sides", tag.getInt("Sides") & ~(7 << shift) | mode << shift));
    }

    private static void editCuboid(SceneBuilder scene, SceneBuildingUtil util, BlockPos pos, Consumer<CompoundTag> edit) {
        scene.world().modifyBlockEntityNBT(util.select().position(pos), BlockEntity.class, nbt -> {
            CompoundTag tag = nbt.getCompound("Cuboid");
            edit.accept(tag);
            nbt.put("Cuboid", tag);
        }, true);
    }

    static ItemStack item(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)).getDefaultInstance();
    }

    static BlockState block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
    }

    static ElementLink<EntityElement> spawn(SceneBuilder scene, EntityType<?> type, Vec3 pos, float yaw, Consumer<Entity> setup) {
        return scene.world().createEntity(level -> {
            Entity entity = type.create(level);
            entity.setPos(pos);
            entity.xo = pos.x;
            entity.yo = pos.y;
            entity.zo = pos.z;
            face(entity, yaw);
            setup.accept(entity);
            return entity;
        });
    }

    static ElementLink<EntityElement> spawn(SceneBuilder scene, String type, Vec3 pos, float yaw, Consumer<Entity> setup) {
        return spawn(scene, BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(type)), pos, yaw, setup);
    }

    static void walk(SceneBuilder scene, ElementLink<EntityElement> link, Vec3 from, Vec3 to, int ticks) {
        float yaw = (float) (Mth.atan2(to.z - from.z, to.x - from.x) * Mth.RAD_TO_DEG) - 90;
        scene.world().modifyEntity(link, entity -> face(entity, yaw));
        for (int i = 1; i <= ticks; i++) {
            Vec3 pos = from.lerp(to, i / (double) ticks);
            scene.world().modifyEntity(link, entity -> {
                entity.setPos(pos);
                if (entity instanceof LivingEntity living) {
                    living.walkAnimation.update(0.6F, 0.4F);
                }
            });
            scene.idle(1);
        }
    }

    static BlockState with(BlockState state, String... properties) {
        for (int i = 0; i + 1 < properties.length; i += 2) {
            Property<?> property = state.getBlock().getStateDefinition().getProperty(properties[i]);
            if (property != null) state = withValue(state, property, properties[i + 1]);
        }
        return state;
    }

    private static <T extends Comparable<T>> BlockState withValue(BlockState state, Property<T> property, String value) {
        return property.getValue(value).map(parsed -> state.setValue(property, parsed)).orElse(state);
    }

    static ElementLink<EntityElement> floatItem(SceneBuilder scene, ItemStack stack, Vec3 from, Vec3 to, int ticks) {
        ElementLink<EntityElement> link = scene.world().createEntity(level -> {
            ItemEntity item = new ItemEntity(level, from.x, from.y, from.z, stack.copy(), 0, 0, 0);
            item.setNoGravity(true);
            item.setNeverPickUp();
            item.xo = from.x;
            item.yo = from.y;
            item.zo = from.z;
            return item;
        });
        floatItem(scene, link, from, to, ticks);
        return link;
    }

    static void floatItem(SceneBuilder scene, ElementLink<EntityElement> link, Vec3 from, Vec3 to, int ticks) {
        for (int i = 1; i <= ticks; i++) {
            Vec3 pos = from.lerp(to, i / (double) ticks);
            scene.world().modifyEntity(link, entity -> {
                entity.setPos(pos);
                entity.setDeltaMovement(Vec3.ZERO);
            });
            scene.idle(1);
        }
    }

    static void hold(SceneBuilder scene, ElementLink<EntityElement> link, Vec3 pos, int ticks) {
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntity(link, entity -> {
                entity.setPos(pos);
                entity.setDeltaMovement(Vec3.ZERO);
            });
            scene.idle(1);
        }
    }

    static void face(Entity entity, float yaw) {
        entity.setYRot(yaw);
        entity.yRotO = yaw;
        if (entity instanceof LivingEntity living) {
            living.yBodyRot = yaw;
            living.yBodyRotO = yaw;
            living.yHeadRot = yaw;
            living.yHeadRotO = yaw;
        }
    }
}
