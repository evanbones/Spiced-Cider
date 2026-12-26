package com.evandev.spicedcider.content.casting.smeltery;

import com.evandev.spicedcider.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.Mth;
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

public class SmelteryMenu extends AbstractContainerMenu {
    public static final int AREA_X = 26;
    public static final int AREA_W = 102;
    public static final int AREA_Y = 17;
    public static final int AREA_H = 50;
    public static final int STEP_X = 20;
    public static final int STEP_Y = 18;
    public static final int DUMP_OFFSET = 100;

    private final ContainerData data;
    private final BlockPos pos;
    private final int machineSlots;
    @Nullable
    private final SmelteryBlockEntity smeltery;

    public SmelteryMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, buf.readBlockPos(), buf.readVarInt());
    }

    private SmelteryMenu(int id, Inventory inventory, BlockPos pos, int slots) {
        this(id, inventory, inventory.player.level().getBlockEntity(pos) instanceof SmelteryBlockEntity be ? be : null,
                new ItemStackHandler(slots), new SimpleContainerData(slots * 2), pos, slots);
    }

    public SmelteryMenu(int id, Inventory inventory, SmelteryBlockEntity smeltery, ContainerData data) {
        this(id, inventory, smeltery, smeltery.getItems(), data, smeltery.getBlockPos(), smeltery.slots());
    }

    private SmelteryMenu(int id, Inventory inventory, @Nullable SmelteryBlockEntity smeltery, IItemHandler items, ContainerData data, BlockPos pos, int slots) {
        super(ModMenuTypes.SMELTERY.get(), id);
        this.smeltery = smeltery;
        this.data = data;
        this.pos = pos;
        this.machineSlots = slots;
        IItemHandler handler = smeltery != null && !inventory.player.level().isClientSide() ? smeltery.getItems() : items;
        for (int i = 0; i < slots; i++) {
            addSlot(new SlotItemHandler(handler, i, slotX(i), slotY(i)));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, inventoryX() + col * 18, 84 + growth() + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, inventoryX() + col * 18, 142 + growth()));
        }
        addDataSlots(data);
    }

    private int columns() {
        return switch (this.machineSlots) {
            case 1, 2, 3 -> this.machineSlots;
            case 4 -> 2;
            case 9 -> 3;
            case 8, 12 -> 4;
            case 18 -> 6;
            case 27 -> 9;
            default -> 5;
        };
    }

    private int rows() {
        return Mth.positiveCeilDiv(this.machineSlots, columns());
    }

    public int growth() {
        return Math.max(0, rows() * STEP_Y - AREA_H);
    }

    public int widening() {
        return columns() > 5 ? columns() * STEP_X + 6 - AREA_W : 0;
    }

    public int inventoryX() {
        return 8 + widening() / 2;
    }

    public int slotX(int slot) {
        return AREA_X + (AREA_W + widening() - columns() * STEP_X) / 2 + 1 + slot % columns() * STEP_X;
    }

    public int slotY(int slot) {
        return AREA_Y + (AREA_H + growth() - rows() * STEP_Y) / 2 + 1 + slot / columns() * STEP_Y;
    }

    public int machineSlots() {
        return this.machineSlots;
    }

    @Nullable
    public SmelteryBlockEntity smeltery() {
        return this.smeltery;
    }

    public BlockPos pos() {
        return this.pos;
    }

    public float progress(int slot) {
        int total = this.data.get(this.machineSlots + slot);
        return total <= 0 ? 0.0F : Math.min(1.0F, (float) this.data.get(slot) / total);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.smeltery != null) {
            if (id >= DUMP_OFFSET) {
                this.smeltery.dumpMetal(id - DUMP_OFFSET);
            } else {
                this.smeltery.selectMetal(id);
            }
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int machine = this.machineSlots;
        if (index < machine) {
            if (!moveItemStackTo(stack, machine, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, machine, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        if (this.smeltery == null) return true;
        return !this.smeltery.isRemoved() && this.smeltery.cuboid().isController() && this.smeltery.slots() == this.machineSlots
                && player.canInteractWithEntity(this.smeltery.cuboid().bounds(this.pos), 4.0);
    }
}
