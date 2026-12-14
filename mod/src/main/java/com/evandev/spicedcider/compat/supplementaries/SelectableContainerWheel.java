package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.client.gui.ItemWheel;
import com.evandev.spicedcider.mixin.supplementaries.client.SelectableContainerItemHudInvoker;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class SelectableContainerWheel {
    private static final ItemWheel WHEEL = new ItemWheel();
    private static final List<Integer> SLOTS = new ArrayList<>();
    private static int selectedSlot = -1;
    private static boolean openedByKey;

    @Nullable
    public static InteractionHand heldHand(@Nullable Player player) {
        if (player == null) return null;
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof SelectableContainerItem<?, ?>) return hand;
        }
        return null;
    }

    public static boolean openedByKey() {
        return openedByKey;
    }

    public static void tickKey(boolean held) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        SelectableContainerItemHud hud = SelectableContainerItemHud.getInstance();
        if (openedByKey) {
            if (held && minecraft.screen == null && player != null && heldHand(player) != null && hud.isActive()) return;
            openedByKey = false;
            if (player != null && hud.isUsingKey()) hud.setUsingKeybind(SlotReference.EMPTY, player);
            return;
        }
        if (!held || minecraft.screen != null || player == null || hud.isActive() || player.isUsingItem()) return;
        InteractionHand hand = heldHand(player);
        if (hand == null) return;
        hud.setUsingKeybind(SlotReference.hand(hand), player);
        openedByKey = hud.isActive();
    }

    public static boolean isOpen() {
        return WHEEL.isOpen() && SelectableContainerItemHud.getInstance().isActive();
    }

    public static void close() {
        WHEEL.close();
        SLOTS.clear();
    }

    public static void render(SelectableContainerItemHud hud, GuiGraphics graphics, SelectableContainerContent<?> content) {
        List<ItemStack> stacks = content.getContentUnsafe();
        List<ItemWheel.Entry> entries = new ArrayList<>();
        SLOTS.clear();
        int selected = -1;
        selectedSlot = content.getSelectedSlot();
        for (int slot = 0; slot < stacks.size(); slot++) {
            ItemStack stack = stacks.get(slot);
            if (stack.isEmpty()) continue;
            if (slot == content.getSelectedSlot()) selected = entries.size();
            SLOTS.add(slot);
            entries.add(new ItemWheel.Entry(icon -> {
                icon.renderFakeItem(stack, 0, 0);
                icon.renderItemDecorations(Minecraft.getInstance().font, stack, 0, 0);
            }, stack.getHoverName()));
        }
        WHEEL.open(hud, entries.size());
        WHEEL.render(graphics, entries, selected, null, true);
    }

    public static boolean onMouseTurn(double dx, double dy) {
        if (!isOpen()) return false;
        select(WHEEL.turn(dx, dy));
        return true;
    }

    public static boolean onStick(double x, double y) {
        if (!isOpen()) return false;
        select(WHEEL.stick(x, y));
        return true;
    }

    private static void select(int index) {
        if (index < 0 || index >= SLOTS.size() || SLOTS.get(index) == selectedSlot) return;
        selectedSlot = SLOTS.get(index);
        ((SelectableContainerItemHudInvoker) SelectableContainerItemHud.getInstance()).spicedcider$sendSetSlot(SLOTS.get(index));
    }
}
