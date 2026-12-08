package com.evandev.spicedcider.content.block.sluice;

import com.evandev.spicedcider.registry.ModBlockEntities;
import com.evandev.spicedcider.registry.ModCriteria;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SluiceGrateBlockEntity extends BaseContainerBlockEntity {
    private static final int SIZE = 9;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int cooldown;

    public SluiceGrateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SLUICE_GRATE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SluiceGrateBlockEntity grate) {
        if (!(level instanceof ServerLevel server)) return;
        String fluid = flowingFluid(server, pos);
        if (fluid == null) return;
        List<ItemEntity> floating = server.getEntitiesOfClass(ItemEntity.class, new AABB(pos.above()), EntitySelector.ENTITY_STILL_ALIVE);
        ItemEntity caught = null;
        LootTable table = null;
        for (ItemEntity entity : floating) {
            LootTable candidate = table(server, fluid, BuiltInRegistries.ITEM.getKey(entity.getItem().getItem()).getPath());
            if (candidate == LootTable.EMPTY) continue;
            Vec3 center = Vec3.atCenterOf(pos.above());
            entity.setDeltaMovement((center.x - entity.getX()) * 0.2, entity.getDeltaMovement().y, (center.z - entity.getZ()) * 0.2);
            if (caught == null) {
                caught = entity;
                table = candidate;
            }
        }
        if (caught == null || --grate.cooldown > 0) return;
        grate.cooldown = 20 + server.random.nextInt(20);
        if (grate.isFull()) return;
        ItemStack found = grate.roll(server, table, state);
        if (found == null) return;
        caught.getItem().shrink(1);
        server.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, caught.getItem().isEmpty() ? found : caught.getItem()),
                pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 5, 0.25, 0.1, 0.25, 0.05);
        if (caught.getItem().isEmpty()) caught.discard();
    }

    public void passiveSift(ServerLevel level, BlockState state) {
        String fluid = flowingFluid(level, worldPosition);
        if (fluid == null || isFull()) return;
        roll(level, table(level, fluid, "passive"), state);
    }

    @Nullable
    private ItemStack roll(ServerLevel level, LootTable table, BlockState state) {
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition))
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                .withOptionalParameter(LootContextParams.BLOCK_ENTITY, this)
                .create(LootContextParamSets.BLOCK);
        ObjectArrayList<ItemStack> loot = table.getRandomItems(params);
        if (loot.isEmpty() || loot.getFirst().isEmpty()) return null;
        ItemStack found = loot.getFirst();
        BlockPos above = worldPosition.above();
        if (found.getItem() instanceof SpawnEggItem egg) {
            Entity mob = egg.getType(found).create(level);
            if (mob == null) return null;
            mob.moveTo(above.getX() + 0.5, above.getY(), above.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
            level.addFreshEntity(mob);
            return found;
        }
        ItemStack result = found.copy();
        HopperBlockEntity.addItem(null, this, found, Direction.UP);
        setChanged();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(worldPosition).inflate(16))) {
            ModCriteria.SLUICE_SIFT.get().trigger(player, level, above, result);
        }
        return result;
    }

    private boolean isFull() {
        for (ItemStack stack : items) {
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) return false;
        }
        return true;
    }

    @Nullable
    private static String flowingFluid(ServerLevel level, BlockPos pos) {
        BlockPos above = pos.above();
        FluidState fluid = level.getFluidState(above);
        if (fluid.isEmpty() || fluid.getFlow(level, above).horizontalDistanceSqr() < 1.0E-4) return null;
        return BuiltInRegistries.FLUID.getKey(fluid.getType()).getPath().replace("flowing_", "");
    }

    private static LootTable table(ServerLevel level, String fluid, String name) {
        ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("spelunkery", "gameplay/sluice/" + fluid + "/" + name));
        return level.getServer().reloadableRegistries().getLootTable(key);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.spicedcider.sluice_grate");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x1, id, inventory, this, 1);
    }

    @Override
    public int getContainerSize() {
        return SIZE;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        cooldown = tag.getInt("Cooldown");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("Cooldown", cooldown);
    }
}
