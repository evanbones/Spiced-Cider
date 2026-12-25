package com.evandev.spicedcider.compat.carryon;

import com.evandev.spicedcider.compat.boatload.BoatChests;
import com.evandev.spicedcider.entities.vehicle.CargoChest;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.registry.ModAttachments;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import tschipp.carryon.CarryOnCommon;
import tschipp.carryon.Constants;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;
import tschipp.carryon.common.carry.PickupHandler;
import tschipp.carryon.common.config.ListHandler;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiPredicate;
import java.util.function.Supplier;

class CarryOnBridge {
    static boolean isCarrying(Player player) {
        return CarryOnDataManager.getCarryData(player).isCarrying();
    }

    static boolean isCarryingBlock(Player player) {
        return CarryOnDataManager.getCarryData(player).isCarrying(CarryOnData.CarryType.BLOCK);
    }

    static boolean handsAreFull(Player player) {
        return isCarrying(player) && !Constants.COMMON_CONFIG.settings.hitWhileCarrying;
    }

    static boolean canPickUp(Player player, HitResult aim) {
        if (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty() || isCarrying(player) || !player.mayBuild()) return false;
        if (aim instanceof EntityHitResult hit) return canTakeChest(player, hit.getEntity());
        return aim instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK && canPickUpBlock(player, hit.getBlockPos());
    }

    private static boolean canTakeChest(Player player, Entity entity) {
        ItemStack chest = ItemStack.EMPTY;
        if (entity instanceof HitchedVehicle vehicle) {
            int slot = vehicle.aimedChest(player);
            if (slot >= 0) chest = vehicle.chestItem(slot);
        } else if (entity instanceof VehicleEntity boat && BoatChests.canCarryChests(boat) && BoatChests.isAimedAt(boat, player)) {
            chest = BoatChests.chest(boat);
        }
        return !chest.isEmpty() && ListHandler.isPermitted(Block.byItem(chest.getItem()));
    }

    private static boolean canPickUpBlock(Player player, BlockPos pos) {
        Level level = player.level();
        BlockState state = level.getBlockState(pos);
        if (!ListHandler.isPermitted(state.getBlock())) return false;
        if (level.getBlockEntity(pos) == null && !Constants.COMMON_CONFIG.settings.pickupAllBlocks) return false;
        double distance = Constants.COMMON_CONFIG.settings.maxDistance;
        if (Constants.COMMON_CONFIG.settings.scaleDistance) {
            distance *= player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) / player.getAttributeBaseValue(Attributes.BLOCK_INTERACTION_RANGE);
        }
        return player.distanceToSqr(Vec3.atCenterOf(pos)) < distance * distance;
    }

    static void placeInVehicle(ServerPlayer player, HitchedVehicle vehicle) {
        place(player, vehicle, (item, blockEntity) -> item.is(ModTags.Items.VEHICLE_CHESTS) && vehicle.hasRoomForChest()
                && vehicle.addChest(player, CargoChest.fromBlock(vehicle, item, blockEntity)));
    }

    static void placeInBoat(ServerPlayer player, VehicleEntity boat) {
        place(player, boat, (item, blockEntity) -> blockEntity.getExistingData(ModAttachments.KEY_LOCK).orElse("").isEmpty()
                && BoatChests.load(boat, player, item, blockEntity));
    }

    private static void place(ServerPlayer player, Entity vehicle, BiPredicate<ItemStack, BlockEntity> loader) {
        CarryOnData carry = CarryOnDataManager.getCarryData(player);
        if (!carry.isCarrying(CarryOnData.CarryType.BLOCK) || player.tickCount == carry.getTick()) return;
        ItemStack item = new ItemStack(carry.getBlock().getBlock());
        BlockEntity blockEntity = carry.getBlockEntity(vehicle.blockPosition(), player.registryAccess());
        if (blockEntity == null) {
            refuse(player);
            return;
        }
        item.set(DataComponents.CUSTOM_NAME, blockEntity.collectComponents().get(DataComponents.CUSTOM_NAME));
        if (blockEntity instanceof RandomizableContainerBlockEntity container) {
            container.setLevel(player.level());
            container.unpackLootTable(player);
        }
        if (!loader.test(item, blockEntity)) {
            refuse(player);
            return;
        }
        carry.clear();
        CarryOnDataManager.setCarryData(player, carry);
        player.swing(InteractionHand.MAIN_HAND, true);
        if (slows(player)) player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
    }

    static boolean takeFromVehicle(ServerPlayer player, HitchedVehicle vehicle, int slot) {
        CargoChest chest = vehicle.cargo(slot);
        return chest != null && take(player, vehicle, chest.item(), chest::toBlock, () -> vehicle.removeChest(slot));
    }

    static boolean takeFromBoat(ServerPlayer player, VehicleEntity boat) {
        ItemStack chest = BoatChests.chest(boat);
        return !chest.isEmpty() && take(player, boat, chest, () -> boatChest(player, boat, chest), () -> BoatChests.unload(boat));
    }

    @Nullable
    private static BlockEntity boatChest(ServerPlayer player, VehicleEntity boat, ItemStack chest) {
        Block block = Block.byItem(chest.getItem());
        BlockEntity blockEntity = block instanceof EntityBlock entityBlock ? entityBlock.newBlockEntity(boat.blockPosition(), block.defaultBlockState()) : null;
        if (blockEntity == null) return null;
        blockEntity.applyComponentsFromItemStack(chest);
        blockEntity.setLevel(boat.level());
        if (chest.is(Items.ENDER_CHEST)) return blockEntity;
        if (!(boat instanceof ContainerEntity from) || !(blockEntity instanceof Container to) || to.getContainerSize() < from.getContainerSize()) return null;
        from.unpackChestVehicleLootTable(player);
        for (int slot = 0; slot < from.getContainerSize(); slot++) to.setItem(slot, from.getItem(slot).copy());
        return blockEntity;
    }

    private static boolean take(ServerPlayer player, Entity vehicle, ItemStack chest, Supplier<BlockEntity> contents, Runnable remove) {
        if (!PickupHandler.canCarryGeneral(player)) return false;
        BlockState state = Block.byItem(chest.getItem()).defaultBlockState();
        if (!ListHandler.isPermitted(state.getBlock())) return false;
        BlockEntity blockEntity = contents.get();
        if (blockEntity == null) return false;
        CarryOnData carry = CarryOnDataManager.getCarryData(player);
        carry.setBlock(state, blockEntity);
        remove.run();
        CarryOnDataManager.setCarryData(player, carry);
        player.level().playSound(null, vehicle, state.getSoundType().getHitSound(), SoundSource.BLOCKS, 1.0F, 0.5F);
        player.swing(InteractionHand.MAIN_HAND, true);
        if (slows(player)) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100000000, CarryOnCommon.potionLevel(carry, player), false, false));
        }
        return true;
    }

    private static boolean slows(ServerPlayer player) {
        return !player.isCreative() || Constants.COMMON_CONFIG.settings.slownessInCreative;
    }

    private static void refuse(ServerPlayer player) {
        player.level().playSound(null, player.blockPosition(), SoundEvents.LAVA_POP, SoundSource.PLAYERS, 0.5F, 0.5F);
    }
}
