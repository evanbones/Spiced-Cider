package com.evandev.spicedcider.compat.create.silo;

import com.evandev.spicedcider.compat.create.CreateMultiblocks;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import com.evandev.spicedcider.content.multiblock.CuboidEntity;
import com.simibubi.create.api.connectivity.ConnectivityHandler;
import com.simibubi.create.api.packager.InventoryIdentifier;
import com.simibubi.create.content.logistics.vault.ItemVaultBlock;
import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.foundation.ICapabilityProvider;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.VersionedInventoryWrapper;
import com.simibubi.create.foundation.utility.SameSizeCombinedInvWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class TinSiloBlock extends ItemVaultBlock {
    public TinSiloBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public BlockEntityType<? extends ItemVaultBlockEntity> getBlockEntityType() {
        return CreateMultiblocks.SILO_ENTITY.get();
    }

    public static class Entity extends ItemVaultBlockEntity {
        public Entity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
            super(type, pos, state);
        }

        @Nullable
        public IItemHandler getItemHandler() {
            initSiloCapability();
            return itemCapability == null ? null : itemCapability.getCapability();
        }

        @Override
        public InventoryIdentifier getInvId() {
            initSiloCapability();
            return invId;
        }

        @Override
        public Entity getControllerBE() {
            if (isController()) return this;
            if (controller == null || level == null) return null;
            return level.getBlockEntity(controller) instanceof Entity entity ? entity : null;
        }

        @Override
        public Direction.Axis getMainConnectionAxis() {
            return Direction.Axis.Y;
        }

        @Override
        public int getMaxLength(Direction.Axis longAxis, int width) {
            return getMaxLength(width);
        }

        @Override
        protected void updateConnectivity() {
            updateConnectivity = false;
            if (level.isClientSide() || !isController()) return;
            ConnectivityHandler.formMulti(this);
        }

        @Override
        protected void updateComparators() {
            Entity silo = getControllerBE();
            if (silo == null) return;
            level.blockEntityChanged(silo.worldPosition);
            for (BlockPos pos : silo.positions()) {
                if (level.isLoaded(pos)) level.updateNeighbourForOutputSignal(pos, getBlockState().getBlock());
            }
        }

        @Override
        public void notifyMultiUpdated() {
            super.notifyMultiUpdated();
            sendData();
        }

        private Iterable<BlockPos> positions() {
            return BlockPos.betweenClosed(worldPosition, worldPosition.offset(radius - 1, length - 1, radius - 1));
        }

        private void initSiloCapability() {
            if (itemCapability != null && itemCapability.getCapability() != null) return;
            if (!isController()) {
                Entity silo = getControllerBE();
                if (silo == null) return;
                silo.initSiloCapability();
                itemCapability = ICapabilityProvider.of(() -> silo.isRemoved() || silo.itemCapability == null ? null : silo.itemCapability.getCapability());
                invId = silo.invId;
                return;
            }
            IItemHandlerModifiable[] inventories = new IItemHandlerModifiable[length * radius * radius];
            int index = 0;
            for (int y = 0; y < length; y++) {
                for (int x = 0; x < radius; x++) {
                    for (int z = 0; z < radius; z++) {
                        Entity part = ConnectivityHandler.partAt(getType(), level, worldPosition.offset(x, y, z));
                        inventories[index++] = part == null ? new ItemStackHandler() : part.inventory;
                    }
                }
            }
            itemCapability = ICapabilityProvider.of(new VersionedInventoryWrapper(SameSizeCombinedInvWrapper.create(inventories)));
            invId = new InventoryIdentifier.Bounds(BoundingBox.fromCorners(worldPosition, worldPosition.offset(radius, length, radius)));
        }

        @Override
        protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
            Cuboid.Shape before = clientPacket && level != null ? shape() : null;
            super.read(tag, registries, clientPacket);
            if (before != null && !before.equals(shape())) refreshModels();
        }

        @Override
        public void onLoad() {
            super.onLoad();
            if (level.isClientSide()) refreshModels();
        }

        private void refreshModels() {
            CuboidEntity.refreshModel(this);
            if (!isController()) return;
            for (BlockPos pos : positions()) {
                if (!pos.equals(worldPosition) && level.isLoaded(pos) && level.getBlockEntity(pos) instanceof Entity part) CuboidEntity.refreshModel(part);
            }
        }

        private Cuboid.Shape shape() {
            Entity silo = getControllerBE();
            if (silo == null) return Cuboid.Shape.SINGLE;
            BlockPos offset = worldPosition.subtract(silo.worldPosition);
            return new Cuboid.Shape(offset.getX(), offset.getY(), offset.getZ(), Math.max(1, silo.radius), Math.max(1, silo.length), 0);
        }

        @Override
        public ModelData getModelData() {
            return CuboidEntity.modelData(shape());
        }
    }
}
