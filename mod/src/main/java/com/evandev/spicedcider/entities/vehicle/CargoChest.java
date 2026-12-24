package com.evandev.spicedcider.entities.vehicle;

import com.evandev.spicedcider.registry.ModAttachments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public class CargoChest extends SimpleContainer {
    private final HitchedVehicle vehicle;
    private final ItemStack item;
    private final CompoundTag blockData;

    private CargoChest(HitchedVehicle vehicle, ItemStack item, CompoundTag blockData, int size) {
        super(size);
        this.vehicle = vehicle;
        this.item = item;
        this.blockData = blockData;
    }

    @Nullable
    public static CargoChest fromItem(HitchedVehicle vehicle, ItemStack stack) {
        Block block = Block.byItem(stack.getItem());
        if (!(block instanceof EntityBlock entityBlock)) return null;
        BlockEntity blockEntity = entityBlock.newBlockEntity(vehicle.blockPosition(), block.defaultBlockState());
        if (blockEntity == null) return null;
        blockEntity.applyComponentsFromItemStack(stack);
        return fromBlock(vehicle, stack.copyWithCount(1), blockEntity);
    }

    @Nullable
    public static CargoChest fromBlock(HitchedVehicle vehicle, ItemStack item, BlockEntity blockEntity) {
        if (!blockEntity.getExistingData(ModAttachments.KEY_LOCK).orElse("").isEmpty()) return null;
        int size;
        if (blockEntity instanceof Container container) {
            size = container.getContainerSize();
            if (size == 0 || size % 9 != 0 || size > 54) return null;
        } else if (Block.byItem(item.getItem()) instanceof EnderChestBlock) {
            size = 0;
        } else {
            return null;
        }
        Level level = vehicle.level();
        blockEntity.setLevel(level);
        CargoChest chest = new CargoChest(vehicle, item, new CompoundTag(), size);
        for (int slot = 0; slot < size; slot++) {
            chest.setItem(slot, ((Container) blockEntity).removeItemNoUpdate(slot));
        }
        chest.blockData.merge(blockEntity.saveWithId(level.registryAccess()));
        chest.blockData.remove("Items");
        return chest;
    }

    @Nullable
    public BlockEntity toBlock() {
        Level level = vehicle.level();
        BlockEntity blockEntity = BlockEntity.loadStatic(vehicle.blockPosition(), Block.byItem(item.getItem()).defaultBlockState(), blockData, level.registryAccess());
        if (blockEntity == null) return null;
        if (getContainerSize() > 0) {
            if (!(blockEntity instanceof Container container) || container.getContainerSize() < getContainerSize()) return null;
            for (int slot = 0; slot < getContainerSize(); slot++) {
                container.setItem(slot, getItem(slot).copy());
            }
        }
        blockEntity.setLevel(level);
        return blockEntity;
    }

    public ItemStack item() {
        return item;
    }

    public boolean isEnder() {
        return getContainerSize() == 0;
    }

    public CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Chest", item.save(registries));
        tag.put("BlockData", blockData);
        tag.putInt("Size", getContainerSize());
        ContainerHelper.saveAllItems(tag, getItems(), registries);
        return tag;
    }

    @Nullable
    public static CargoChest load(HitchedVehicle vehicle, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStack item = ItemStack.parseOptional(registries, tag.getCompound("Chest"));
        if (item.isEmpty()) return null;
        CargoChest chest = new CargoChest(vehicle, item, tag.getCompound("BlockData"), tag.getInt("Size"));
        ContainerHelper.loadAllItems(tag, chest.getItems(), registries);
        return chest;
    }

    @Override
    public boolean stillValid(Player player) {
        return vehicle.carries(this) && player.canInteractWithEntity(vehicle.getBoundingBox(), 4.0);
    }
}
