package com.evandev.spicedcider.compat.reliablebackpacks;

import com.evandev.spicedcider.mixin.reliablebackpacks.AbstractContainerMenuAccessor;
import com.evandev.spicedcider.mixin.reliablebackpacks.SlotAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class WornBackpackSlots {
    private static final int MAIN_END = 36;
    private static final int HOTBAR_END = 9;
    private static final Set<ResourceLocation> WORKSTATION_MENUS = Stream.of(
            "minecraft:furnace", "minecraft:smoker", "minecraft:blast_furnace", "minecraft:stonecutter",
            "minecraft:loom", "minecraft:cartography_table", "minecraft:grindstone", "minecraft:brewing_stand",
            "minecraft:enchantment", "minecraft:generic_3x3", "minecraft:crafter_3x3", "minecraft:anvil",
            "minecraft:smithing", "easyanvils:repair", "farmersdelight:cooking_pot", "clayworks:kiln",
            "clayworks:pottery", "culturaldelights:oven_menu", "culturaldelights:vat_menu",
            "modestmining:forge_menu", "modestmining:millstone_menu", "alloyed:forge", "tide:angling_table"
    ).map(ResourceLocation::parse).collect(Collectors.toUnmodifiableSet());

    public static WornBackpackContainer addTo(Player owner, Consumer<Slot> addSlot) {
        WornBackpackContainer backpack = new WornBackpackContainer(owner);
        for (int i = 0; i < WornBackpackContainer.SIZE; i++) {
            addSlot.accept(new WornBackpackSlot(backpack, i));
        }
        return backpack;
    }

    public static boolean isWorkstation(AbstractContainerMenu menu) {
        MenuType<?> declared = ((AbstractContainerMenuAccessor) menu).spicedcider$getMenuType();
        if (declared == null) return false;
        ResourceLocation declaredId = BuiltInRegistries.MENU.getKey(declared);
        if (declaredId != null && WORKSTATION_MENUS.contains(declaredId)) return true;
        ResourceLocation id = BuiltInRegistries.MENU.getKey(menu.getType());
        return id != null && WORKSTATION_MENUS.contains(id);
    }

    public static boolean hasWorkstationRows(AbstractContainerMenu menu) {
        return first(menu) >= 0 && isWorkstation(menu);
    }

    public static <T extends AbstractContainerMenu> T addToWorkstation(T menu, Player player) {
        if (menu == null || !WornBackpackContainer.enabled() || first(menu) >= 0 || !isWorkstation(menu) || !hasStandardInventory(menu)) {
            return menu;
        }
        addTo(player, ((AbstractContainerMenuAccessor) menu)::spicedcider$addSlot);
        return menu;
    }

    public static ItemStack quickMoveWorkstation(AbstractContainerMenu menu, Player player, int index, IntFunction<ItemStack> original) {
        Mover mover = ((AbstractContainerMenuAccessor) menu)::spicedcider$moveItemStackTo;
        if (isBackpackSlot(menu, index)) return moveFromBackpackIntoMenu(menu, index, original);
        ItemStack result = original.apply(index);
        if (index < 0 || index >= menu.slots.size() || !isOpen(menu)) return result;
        Slot slot = menu.slots.get(index);
        if (slot.container instanceof Inventory || !slot.hasItem() || !slot.mayPlace(slot.getItem())) return result;
        ItemStack overflow = moveIntoPlayer(menu, player, index, mover);
        return result.isEmpty() ? overflow : result;
    }

    private static boolean hasStandardInventory(AbstractContainerMenu menu) {
        int[] range = playerRange(menu);
        if (range[0] < 0 || range[1] - range[0] != MAIN_END) return false;
        for (int i = range[0]; i < range[1]; i++) {
            Slot slot = menu.slots.get(i);
            if (!isPlayerMain(slot)) return false;
            int index = slot.getContainerSlot();
            int expected = index < HOTBAR_END ? 142 : 84 + (index - HOTBAR_END) / 9 * 18;
            if (slot.y != expected) return false;
        }
        return true;
    }

    public static int first(AbstractContainerMenu menu) {
        for (int i = menu.slots.size() - 1; i >= 0; i--) {
            if (menu.slots.get(i) instanceof WornBackpackSlot slot && slot.getContainerSlot() == 0) return i;
        }
        return -1;
    }

    public static boolean isBackpackSlot(AbstractContainerMenu menu, int index) {
        return index >= 0 && index < menu.slots.size() && menu.slots.get(index) instanceof WornBackpackSlot;
    }

    public static boolean isOpen(AbstractContainerMenu menu) {
        int first = first(menu);
        return first >= 0 && menu.slots.get(first).isActive();
    }

    public static List<Slot> withBackpack(AbstractContainerMenu menu, List<Slot> sources) {
        if (!isOpen(menu)) return sources;
        List<Slot> list = new ArrayList<>(sources);
        for (Slot slot : menu.slots) {
            if (slot instanceof WornBackpackSlot) list.add(slot);
        }
        return list;
    }

    public static void layout(AbstractContainerMenu menu, boolean expanded) {
        int offset = expanded ? WornBackpackSlot.ROWS_OFFSET : 0;
        for (Slot slot : menu.slots) {
            if (!isPlayerMain(slot)) continue;
            int index = slot.getContainerSlot();
            int base = index < HOTBAR_END ? 142 : 84 + (index - HOTBAR_END) / 9 * 18;
            ((SlotAccessor) slot).spicedcider$setY(base + offset);
        }
    }

    private static boolean isPlayerMain(Slot slot) {
        return slot.container instanceof Inventory && slot.getContainerSlot() < MAIN_END;
    }

    private static int[] playerRange(AbstractContainerMenu menu) {
        int start = -1;
        int end = -1;
        for (int i = 0; i < menu.slots.size(); i++) {
            if (isPlayerMain(menu.slots.get(i))) {
                if (start < 0) start = i;
                end = i + 1;
            }
        }
        return new int[]{start, end};
    }

    private static ItemStack moveFromBackpackIntoMenu(AbstractContainerMenu menu, int index, IntFunction<ItemStack> original) {
        int[] range = playerRange(menu);
        Slot from = menu.slots.get(index);
        if (range[0] < 0 || !from.hasItem()) return ItemStack.EMPTY;
        Slot proxy = menu.slots.get(range[0]);
        ItemStack saved = proxy.getItem();
        ItemStack moving = from.getItem();
        ItemStack copy = moving.copy();
        from.set(ItemStack.EMPTY);
        proxy.set(moving);
        original.apply(range[0]);
        ItemStack left = proxy.getItem();
        proxy.set(saved);
        from.set(left);
        if (left.getCount() == copy.getCount()) return ItemStack.EMPTY;
        return copy;
    }

    public static ItemStack moveFromBackpack(AbstractContainerMenu menu, Player player, int index, Mover mover) {
        int[] range = playerRange(menu);
        return move(menu, player, index, stack -> range[0] >= 0 && mover.move(stack, range[0], range[1], false));
    }

    public static ItemStack moveIntoPlayer(AbstractContainerMenu menu, Player player, int index, Mover mover) {
        int[] range = playerRange(menu);
        int first = first(menu);
        return move(menu, player, index, stack -> range[0] >= 0 && (mover.move(stack, range[0], range[1], true)
                || first >= 0 && mover.move(stack, first, first + WornBackpackContainer.SIZE, false)));
    }

    public static boolean overflowIntoBackpack(AbstractContainerMenu menu, ItemStack stack, boolean moved, Mover mover) {
        if (stack.isEmpty() || !isOpen(menu)) return moved;
        int first = first(menu);
        return mover.move(stack, first, first + WornBackpackContainer.SIZE, false) || moved;
    }

    private static ItemStack move(AbstractContainerMenu menu, Player player, int index, Predicate<ItemStack> moved) {
        Slot slot = menu.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (!moved.test(stack)) return ItemStack.EMPTY;
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, copy);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return copy;
    }

    @FunctionalInterface
    public interface Mover {
        boolean move(ItemStack stack, int start, int end, boolean reverse);
    }
}
