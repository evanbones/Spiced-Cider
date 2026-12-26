package com.evandev.spicedcider.compat.create.oven;

import com.evandev.spicedcider.compat.create.CreateMultiblocks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class BrickOvenMenu extends AbstractContainerMenu {
    public static final int INPUT_X = 18;
    public static final int OUTPUT_X = 106;
    public static final int GRID_Y = 17;

    private final ContainerData data;
    private final int volume;
    @Nullable
    private final BrickOvenBlockEntity oven;

    public BrickOvenMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, null, clientItems(inventory, buf), new SimpleContainerData(BrickOvenBlockEntity.DATA_COUNT));
    }

    public BrickOvenMenu(int id, Inventory inventory, BrickOvenBlockEntity oven, ContainerData data) {
        this(id, inventory, oven, oven.getItems(), data);
        oven.startOpen(inventory.player);
    }

    private BrickOvenMenu(int id, Inventory inventory, @Nullable BrickOvenBlockEntity oven, IItemHandler items, ContainerData data) {
        super(CreateMultiblocks.OVEN_MENU.get(), id);
        this.oven = oven;
        this.data = data;
        this.volume = oven == null ? 0 : oven.cuboid().volume();
        for (int slot = 0; slot < BrickOvenBlockEntity.SLOTS; slot++) {
            int cell = slot % BrickOvenBlockEntity.INPUTS;
            int x = (slot < BrickOvenBlockEntity.INPUTS ? INPUT_X : OUTPUT_X) + cell % 3 * 18;
            addSlot(new SlotItemHandler(items, slot, x, GRID_Y + cell / 3 * 18));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    private static IItemHandler clientItems(Inventory inventory, RegistryFriendlyByteBuf buf) {
        var level = inventory.player.level();
        buf.readBlockPos();
        return new ItemStackHandler(BrickOvenBlockEntity.SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot < BrickOvenBlockEntity.INPUTS && OvenRecipes.isIngredient(level, stack);
            }
        };
    }

    public float progress() {
        return data.get(0) / 1000.0F;
    }

    public int heated() {
        return Math.max(0, data.get(1));
    }

    public int heatSpots() {
        return data.get(2);
    }

    public int crafts() {
        return data.get(3);
    }

    public int maxCrafts() {
        return data.get(4);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (oven != null) oven.stopOpen(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int machine = BrickOvenBlockEntity.SLOTS;
        if (index < machine ? !moveItemStackTo(stack, machine, slots.size(), true) : !moveItemStackTo(stack, 0, BrickOvenBlockEntity.INPUTS, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        if (oven == null) return true;
        return !oven.isRemoved() && oven.cuboid().isController() && oven.cuboid().volume() == volume
                && player.canInteractWithEntity(oven.cuboid().bounds(oven.getBlockPos()), 4.0);
    }
}
