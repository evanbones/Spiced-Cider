package com.evandev.spicedcider.compat.boatload;

import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.teamabnormals.blueprint.client.renderer.HasBlueprintBoatType;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.blueprint.core.registry.BlueprintEntityTypes;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

class BoatloadBridge {
    private static final int CHEST_SIZE = 27;

    static boolean isCushion(ItemStack stack) {
        return BoatloadConfig.COMMON.vehicleCushions.get() && BoatloadCushionUtil.getVehicleCushion(stack).isPresent();
    }

    static boolean cushionKeepsOut(HitchedVehicle vehicle, Entity passenger) {
        return BoatloadCushionUtil.shouldPreventPassengerFromRiding(vehicle, passenger);
    }

    static void cushionFromItem(ItemStack stack, HitchedVehicle vehicle) {
        ItemStackWrapper cushion = stack.get(BoatloadDataComponents.CUSHION);
        if (cushion != null) ((IDataManager) vehicle).setValue(BoatloadTrackedData.CUSHION, cushion.getItem().copy());
    }

    static void cushionToItem(HitchedVehicle vehicle, ItemStack stack) {
        ItemStack cushion = cushion(vehicle);
        if (!cushion.isEmpty() && !BoatloadConfig.COMMON.vehicleCushionsDropWhenBroken.get()) {
            stack.set(BoatloadDataComponents.CUSHION.get(), new ItemStackWrapper(cushion.copy()));
        }
    }

    static void dropCushion(HitchedVehicle vehicle) {
        ItemStack cushion = cushion(vehicle);
        if (!cushion.isEmpty() && BoatloadConfig.COMMON.vehicleCushionsDropWhenBroken.get()) vehicle.spawnAtLocation(cushion.copy());
    }

    private static ItemStack cushion(Entity vehicle) {
        return ((IDataManager) vehicle).getValue(BoatloadTrackedData.CUSHION);
    }

    static ItemStack chest(VehicleEntity vehicle) {
        boolean chestBoat = vehicle instanceof Boat boat && type(boat) != null && boat.getDropItem() == type(boat).chestBoat().get();
        if (!chestBoat && !(vehicle instanceof MinecartChest)) return ItemStack.EMPTY;
        ItemStack chest = ((IDataManager) vehicle).getValue(BoatloadTrackedData.CHEST);
        return chest.isEmpty() ? new ItemStack(Items.CHEST) : chest.copy();
    }

    private static BoatloadBoatType type(Boat boat) {
        return BoatloadBoatType.getTypeFromBoat(boat);
    }

    static boolean load(VehicleEntity vehicle, Player player, ItemStack chest, BlockEntity blockEntity) {
        if (!BoatloadConfig.COMMON.placeItemsInVehicles.get() || !chest.is(BoatloadItemTags.ALL_CHESTS_ALLOWED_IN_VEHICLES)) return false;
        Container contents = blockEntity instanceof Container container ? container : null;
        if (!chest.is(Items.ENDER_CHEST) && (contents == null || contents.getContainerSize() != CHEST_SIZE)) return false;
        List<Entity> before = nearby(vehicle);
        if (vehicle instanceof AbstractMinecart ? !loadMinecart(vehicle, chest) : !loadBoat(vehicle, player, chest)) return false;
        if (contents == null) return true;
        for (Entity entity : nearby(vehicle)) {
            if (before.contains(entity) || !(entity instanceof ContainerEntity loaded)) continue;
            for (int slot = 0; slot < contents.getContainerSize(); slot++) loaded.setItem(slot, contents.removeItemNoUpdate(slot));
            break;
        }
        return true;
    }

    private static boolean loadBoat(VehicleEntity boat, Player player, ItemStack chest) {
        boolean sneaking = player.isShiftKeyDown();
        player.setShiftKeyDown(true);
        try {
            return BoatloadChestUtil.addChestToVehicle(boat, chest.copy(), boat.level(), player);
        } finally {
            player.setShiftKeyDown(sneaking);
        }
    }

    private static boolean loadMinecart(VehicleEntity minecart, ItemStack chest) {
        MinecartChest loaded = minecart instanceof Minecart ? EntityType.CHEST_MINECART.create(minecart.level()) : null;
        if (loaded == null) return false;
        ((IDataManager) minecart).setValue(BoatloadTrackedData.CHEST, chest.copy());
        BoatloadUtil.convertBoat(minecart, loaded);
        loaded.playSound(Block.byItem(chest.getItem()).defaultBlockState().getSoundType().getPlaceSound(), 1.0F, 0.8F);
        return true;
    }

    private static List<Entity> nearby(VehicleEntity vehicle) {
        return vehicle.level().getEntities((Entity) null, vehicle.getBoundingBox().inflate(0.5), entity -> entity instanceof VehicleEntity);
    }

    static void unload(VehicleEntity vehicle) {
        Level level = vehicle.level();
        VehicleEntity empty = !(vehicle instanceof Boat) ? EntityType.MINECART.create(level)
                : vehicle instanceof HasBlueprintBoatType ? BlueprintEntityTypes.BOAT.get().create(level) : EntityType.BOAT.create(level);
        if (empty == null) return;
        if (vehicle instanceof Container container) container.clearContent();
        ((IDataManager) vehicle).setValue(BoatloadTrackedData.CHEST, ItemStack.EMPTY);
        BoatloadUtil.convertBoat(vehicle, empty);
    }
}
