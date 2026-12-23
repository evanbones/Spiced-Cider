package com.evandev.spicedcider.entities.strawgolem;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class StrawGolemDeliverer {
    private static final int SEARCH_COOLDOWN = 40;
    private static final int PRIORITY_COOLDOWN = 20;

    private final StrawGolem golem;
    @Nullable
    private BlockPos storagePos;
    private int nextSearch;
    private int nextPriorityCheck;
    private boolean priorityValid;
    private boolean stranded;

    public StrawGolemDeliverer(StrawGolem golem) {
        this.golem = golem;
    }

    public boolean isValid(@Nullable BlockPos pos) {
        return isUsable(pos) && StrawGolemSenses.canPathToStorage(golem, pos);
    }

    public boolean isUsable(@Nullable BlockPos pos) {
        return pos != null && (pos.equals(golem.getPriorityPos()) || StrawGolemSenses.canSee(golem, pos))
                && StrawGolemSenses.accepts(golem.level(), pos, golem.getMainHandItem());
    }

    public boolean shouldChangeDeliverable(BlockPos pos) {
        BlockPos priority = golem.getPriorityPos();
        return priority != null && !pos.equals(priority) && isPriorityValid();
    }

    public boolean isStranded() {
        return stranded && !golem.getMainHandItem().isEmpty();
    }

    public void onPriorityChanged() {
        nextPriorityCheck = 0;
        nextSearch = 0;
    }

    private boolean isPriorityValid() {
        if (golem.tickCount >= nextPriorityCheck) {
            nextPriorityCheck = golem.tickCount + PRIORITY_COOLDOWN;
            priorityValid = isValid(golem.getPriorityPos());
        }
        return priorityValid;
    }

    @Nullable
    public BlockPos getDeliverable() {
        BlockPos target = findDeliverable();
        stranded = target == null;
        return target;
    }

    @Nullable
    private BlockPos findDeliverable() {
        BlockPos priority = golem.getPriorityPos();
        if (priority != null && isPriorityValid()) {
            return priority;
        }
        if (isValid(storagePos)) {
            return storagePos;
        }
        storagePos = null;
        if (golem.tickCount < nextSearch) {
            return null;
        }
        nextSearch = golem.tickCount + SEARCH_COOLDOWN + golem.getRandom().nextInt(20);
        storagePos = StrawGolemSenses.findNearestBlock(golem, (golem, pos) -> isValid(pos));
        return storagePos;
    }

    public void deliver(BlockPos pos) {
        ItemStack held = golem.getMainHandItem();
        if (held.isEmpty()) {
            return;
        }
        golem.setItemSlot(EquipmentSlot.MAINHAND, StrawGolemSenses.insert(golem.level(), pos, held));
    }
}
