package com.evandev.spicedcider.compat.create.oven;

import com.evandev.spicedcider.content.casting.CastingHeat;
import com.evandev.spicedcider.content.multiblock.Cuboid;
import com.evandev.spicedcider.content.multiblock.CuboidBlock;
import com.evandev.spicedcider.content.multiblock.CuboidEntity;
import com.evandev.spicedcider.content.multiblock.CuboidForming;
import com.evandev.spicedcider.content.multiblock.PortItemHandler;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BrickOvenBlockEntity extends SmartBlockEntity implements CuboidEntity, MenuProvider, IHaveGoggleInformation {
    public static final int INPUTS = 9;
    public static final int SLOTS = INPUTS * 2;
    public static final int DATA_COUNT = 5;
    private static final int[] SPEED_PERCENT = {67, 100, 150};
    private static final int PROGRESS_SCALE = 100;
    private static final int DOOR_TICKS = 8;

    private record Contents(List<ItemStack> inputs, List<ItemStack> outputs, ItemStack filter) {
    }

    private record Plan(Recipe<?> recipe, int crafts, int[] used) {
    }

    private final Cuboid cuboid = new Cuboid();
    private final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < INPUTS && (level == null || OvenRecipes.isIngredient(level, stack));
        }

        @Override
        protected void onContentsChanged(int slot) {
            dirty = true;
            setChanged();
        }
    };
    private final IItemHandler automation = new HatchHandler();
    private FilteringBehaviour filtering;
    private boolean dirty = true;
    private int progress;
    private int required;
    private int crafts;
    private int heated;
    private long lastTick = -1;
    private int viewers;
    private boolean doorOpen;
    private int doorTicks;
    private float door;
    private float previousDoor;
    @Nullable
    private Recipe<?> current;
    private Object matchedFrom;
    private ItemStack matchedFilter = ItemStack.EMPTY;
    private List<Recipe<?>> matched = List.of();

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> required <= 0 ? 0 : (int) (1000L * progress / required);
                case 1 -> heated;
                case 2 -> cuboid.width() * cuboid.width();
                case 3 -> crafts;
                default -> cuboid.volume();
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public BrickOvenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new OvenFilterSlot()).withCallback(filter -> {
            BrickOvenBlockEntity oven = controller();
            if (oven != null) oven.dirty = true;
        }).forRecipes();
        behaviours.add(filtering);
    }

    @Nullable
    public BrickOvenBlockEntity controller() {
        return CuboidEntity.controller(this, BrickOvenBlockEntity.class);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null) return;
        if (level.isClientSide()) {
            previousDoor = door;
            door = Mth.approach(door, doorOpen ? 1.0F : 0.0F, 1.0F / DOOR_TICKS);
            return;
        }
        CuboidForming.tick(level, worldPosition, this);
        if (cuboid.pending()) return;
        long now = level.getGameTime();
        if (cuboid.isController()) {
            work();
        } else if (lastTick == now) {
            BrickOvenBlockEntity oven = controller();
            if (oven != null) oven.work();
        }
        lastTick = now;
    }

    private void work() {
        if (level.getGameTime() % 10 == 0 ) updateHeat();
        if (doorTicks > 0 && --doorTicks == 0) {
            CuboidBlock.setAll(level, worldPosition, cuboid, getBlockState().getBlock(), BrickOvenBlock.OPEN, false);
        }
        if (heated <= 0) return;
        if (dirty) {
            dirty = false;
            Plan plan = plan();
            if (plan == null || current != null && plan.recipe() != current) progress = 0;
            current = plan == null ? null : plan.recipe();
            int batch = plan == null ? 0 : plan.crafts();
            if (batch > crafts && crafts > 0) progress = progress * crafts / batch;
            crafts = batch;
            required = plan == null ? 0 : OvenRecipes.cookTime(plan.recipe()) * PROGRESS_SCALE;
        }
        if (current == null) return;
        progress += Math.max(1, SPEED_PERCENT[cuboid.width() - 1] * heated / (cuboid.width() * cuboid.width()));
        if (progress < required) return;
        finish();
        progress = 0;
        dirty = true;
    }

    private void updateHeat() {
        int count = 0;
        for (BlockPos pos : Cuboid.positions(worldPosition, cuboid.width(), 1)) {
            if (CastingHeat.below(level, pos) != CastingHeat.NONE) count++;
        }
        heated = count;
        CuboidBlock.setAll(level, worldPosition, cuboid, getBlockState().getBlock(), CuboidBlock.LIT, heated > 0);
    }

    @Nullable
    private Plan plan() {
        for (Recipe<?> recipe : recipes()) {
            Plan plan = plan(recipe, cuboid.volume());
            if (plan != null) return plan;
        }
        return null;
    }

    @Nullable
    private Plan plan(Recipe<?> recipe, int limit) {
        List<Ingredient> ingredients = OvenRecipes.ingredients(recipe);
        if (ingredients.isEmpty()) return null;
        int[] left = new int[INPUTS];
        for (int slot = 0; slot < INPUTS; slot++) left[slot] = items.getStackInSlot(slot).getCount();
        int done = 0;
        int[] used = new int[INPUTS];
        List<ItemStack> results = new ArrayList<>();
        while (done < limit) {
            int[] picked = new int[ingredients.size()];
            if (!pick(ingredients, 0, left, picked)) break;
            results.add(recipe.getResultItem(level.registryAccess()).copy());
            for (int slot : picked) {
                ItemStack remainder = items.getStackInSlot(slot).getCraftingRemainingItem();
                if (!remainder.isEmpty()) results.add(remainder);
            }
            if (!fits(results)) break;
            for (int slot : picked) {
                left[slot]--;
                used[slot]++;
            }
            done++;
        }
        return done == 0 ? null : new Plan(recipe, done, used);
    }

    private boolean pick(List<Ingredient> ingredients, int index, int[] left, int[] picked) {
        if (index == ingredients.size()) return true;
        for (int slot = 0; slot < INPUTS; slot++) {
            int taken = 0;
            for (int i = 0; i < index; i++) {
                if (picked[i] == slot) taken++;
            }
            if (left[slot] - taken <= 0 || !ingredients.get(index).test(items.getStackInSlot(slot))) continue;
            picked[index] = slot;
            if (pick(ingredients, index + 1, left, picked)) return true;
        }
        return false;
    }

    private boolean fits(List<ItemStack> results) {
        ItemStackHandler room = new ItemStackHandler(INPUTS);
        for (int slot = 0; slot < INPUTS; slot++) room.setStackInSlot(slot, items.getStackInSlot(INPUTS + slot).copy());
        for (ItemStack result : results) {
            if (!ItemHandlerHelper.insertItemStacked(room, result.copy(), false).isEmpty()) return false;
        }
        return true;
    }

    private void finish() {
        Plan plan = plan(current, Math.max(1, crafts));
        if (plan == null) return;
        List<ItemStack> results = new ArrayList<>();
        for (int i = 0; i < plan.crafts(); i++) results.add(current.getResultItem(level.registryAccess()).copy());
        for (int slot = 0; slot < INPUTS; slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (plan.used()[slot] == 0) continue;
            ItemStack remainder = stack.getCraftingRemainingItem();
            for (int i = 0; i < plan.used()[slot] && !remainder.isEmpty(); i++) results.add(remainder.copy());
            items.setStackInSlot(slot, stack.copyWithCount(stack.getCount() - plan.used()[slot]));
        }
        results.forEach(this::store);
        level.playSound(null, worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.12F, 1.6F);
    }

    private void store(ItemStack result) {
        for (int pass = 0; pass < 2; pass++) {
            for (int slot = INPUTS; slot < SLOTS && !result.isEmpty(); slot++) {
                ItemStack present = items.getStackInSlot(slot);
                if (present.isEmpty() && pass == 1) {
                    items.setStackInSlot(slot, result.split(result.getMaxStackSize()));
                } else if (ItemStack.isSameItemSameComponents(present, result)) {
                    int moved = Math.min(result.getCount(), present.getMaxStackSize() - present.getCount());
                    if (moved > 0) {
                        items.setStackInSlot(slot, present.copyWithCount(present.getCount() + moved));
                        result.shrink(moved);
                    }
                }
            }
        }
    }

    private class HatchHandler implements IItemHandler {
        @Override
        public int getSlots() {
            return SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= INPUTS || stack.isEmpty()) return stack;
            int allowed = Math.min(stack.getCount(), room(slot, stack));
            if (allowed <= 0) return stack;
            ItemStack left = items.insertItem(slot, stack.copyWithCount(allowed), simulate);
            return stack.copyWithCount(stack.getCount() - allowed + left.getCount());
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < INPUTS ? ItemStack.EMPTY : items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < INPUTS && room(slot, stack) > 0;
        }

        private int room(int slot, ItemStack stack) {
            if (filter().isEmpty()) {
                for (int other = 0; other < INPUTS; other++) {
                    if (other != slot && ItemStack.isSameItemSameComponents(items.getStackInSlot(other), stack)) return 0;
                }
                return stack.getMaxStackSize();
            }
            int best = 0;
            for (Recipe<?> recipe : recipes()) {
                List<Ingredient> accepting = OvenRecipes.ingredients(recipe).stream().filter(ingredient -> ingredient.test(stack)).toList();
                if (accepting.isEmpty()) continue;
                int stored = 0;
                for (int other = 0; other < INPUTS; other++) {
                    ItemStack present = items.getStackInSlot(other);
                    if (!present.isEmpty() && accepting.stream().anyMatch(ingredient -> ingredient.test(present))) stored += present.getCount();
                }
                int slotsAllowed = accepting.size() * stack.getMaxStackSize();
                int wanted = Math.min(slotsAllowed, accepting.size() * cuboid.volume() * 2);
                best = Math.max(best, wanted - stored);
            }
            return best;
        }
    }

    public FilterItemStack filter() {
        for (BlockPos pos : Cuboid.positions(worldPosition, cuboid.width(), cuboid.height())) {
            if (level.getBlockEntity(pos) instanceof BrickOvenBlockEntity part && !part.filtering.getFilter().isEmpty()) {
                return FilterItemStack.of(part.filtering.getFilter());
            }
        }
        return FilterItemStack.empty();
    }

    private List<Recipe<?>> recipes() {
        FilterItemStack filter = filter();
        Object source = OvenRecipes.all(level);
        if (matchedFrom != source || !ItemStack.isSameItemSameComponents(matchedFilter, filter.item())) {
            matched = OvenRecipes.matching(level, filter);
            matchedFrom = source;
            matchedFilter = filter.item().copy();
        }
        return matched;
    }

    public boolean holdsFilter() {
        Direction facing = getBlockState().getValue(CuboidBlock.FACING);
        return cuboid.exposed(facing) && cuboid.exposed(Direction.UP) && worldPosition.equals(filterPosition(cuboid.origin(worldPosition), facing));
    }

    private BlockPos filterPosition(BlockPos origin, Direction facing) {
        int width = cuboid.width();
        int middle = width / 2;
        BlockPos top = origin.above(cuboid.height() - 1);
        return switch (facing) {
            case NORTH -> top.offset(middle, 0, 0);
            case SOUTH -> top.offset(middle, 0, width - 1);
            case WEST -> top.offset(0, 0, middle);
            default -> top.offset(width - 1, 0, middle);
        };
    }

    public int comparatorSignal() {
        int used = 0;
        for (int slot = INPUTS; slot < SLOTS; slot++) used += items.getStackInSlot(slot).getCount();
        return used == 0 ? 0 : 1 + Math.min(14, 14 * used / (INPUTS * 64));
    }

    public ItemStackHandler getItems() {
        return items;
    }

    @Nullable
    public IItemHandler hatch(@Nullable Direction side) {
        BrickOvenBlockEntity oven = controller();
        int access = CuboidBlock.access(getBlockState(), cuboid, side);
        if (oven == null || access == 0) return null;
        return access == Cuboid.BOTH ? oven.automation : new PortItemHandler(oven.automation, access == Cuboid.INPUT, access == Cuboid.OUTPUT);
    }

    public void startOpen(Player player) {
        if (level == null || level.isClientSide() || player.isSpectator() || viewers++ > 0) return;
        moveDoor(true);
    }

    public void stopOpen(Player player) {
        if (level == null || level.isClientSide() || player.isSpectator() || viewers == 0 || --viewers > 0) return;
        moveDoor(false);
    }

    private void moveDoor(boolean open) {
        if (isRemoved()) return;
        doorOpen = open;
        doorTicks = open ? 0 : DOOR_TICKS;
        if (open) CuboidBlock.setAll(level, worldPosition, cuboid, getBlockState().getBlock(), BrickOvenBlock.OPEN, true);
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("culturaldelights", open ? "block.oven.open" : "block.oven.close");
        SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getOptional(id).orElse(open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE);
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.6F, 1.0F - 0.08F * cuboid.width());
        sendData();
    }

    public void setDoor(boolean open) {
        doorOpen = open;
    }

    public float door(float partialTick) {
        return Mth.lerp(partialTick, previousDoor, door);
    }

    @Override
    public Cuboid cuboid() {
        return cuboid;
    }

    @Override
    public void cuboidChanged() {
        dirty = true;
        if (viewers == 0) doorTicks = 1;
        setChanged();
        sendData();
    }

    @Override
    public ModelData getModelData() {
        return CuboidEntity.modelData(cuboid.shape());
    }

    @Override
    public @Nullable Object takeContents() {
        List<ItemStack> inputs = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();
        for (int slot = 0; slot < SLOTS; slot++) {
            ItemStack stack = items.getStackInSlot(slot);
            if (!stack.isEmpty()) (slot < INPUTS ? inputs : outputs).add(stack.copy());
            items.setStackInSlot(slot, ItemStack.EMPTY);
        }
        ItemStack filter = ItemStack.EMPTY;
        for (BlockPos pos : Cuboid.positions(worldPosition, cuboid.width(), cuboid.height())) {
            if (level.getBlockEntity(pos) instanceof BrickOvenBlockEntity part && !part.filtering.getFilter().isEmpty()) {
                if (filter.isEmpty()) {
                    filter = part.filtering.getFilter().copy();
                    part.filtering.setFilter(ItemStack.EMPTY);
                }
            }
        }
        progress = 0;
        current = null;
        crafts = 0;
        viewers = 0;
        doorOpen = false;
        doorTicks = DOOR_TICKS;
        return inputs.isEmpty() && outputs.isEmpty() && filter.isEmpty() ? null : new Contents(inputs, outputs, filter);
    }

    @Override
    public @Nullable Object addContents(Object added) {
        Contents contents = (Contents) added;
        List<ItemStack> inputs = new ArrayList<>();
        for (ItemStack stack : contents.inputs()) {
            ItemStack left = stack.copy();
            for (int slot = 0; slot < INPUTS && !left.isEmpty(); slot++) left = items.insertItem(slot, left, false);
            if (!left.isEmpty()) inputs.add(left);
        }
        List<ItemStack> outputs = new ArrayList<>();
        for (ItemStack stack : contents.outputs()) {
            ItemStack left = stack.copy();
            store(left);
            if (!left.isEmpty()) outputs.add(left);
        }
        ItemStack filter = contents.filter();
        if (!filter.isEmpty() && filter().isEmpty() && level.getBlockEntity(filterPosition(worldPosition, getBlockState().getValue(CuboidBlock.FACING))) instanceof BrickOvenBlockEntity holder) {
            holder.filtering.setFilter(filter);
            filter = ItemStack.EMPTY;
        }
        dirty = true;
        return inputs.isEmpty() && outputs.isEmpty() && filter.isEmpty() ? null : new Contents(inputs, outputs, filter);
    }

    @Override
    public void dropContents(Level level, BlockPos pos, Object dropped) {
        Contents contents = (Contents) dropped;
        List<ItemStack> stacks = new ArrayList<>(contents.inputs());
        stacks.addAll(contents.outputs());
        if (FilterItemStack.of(contents.filter()).isFilterItem()) stacks.add(contents.filter());
        stacks.forEach(stack -> Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        cuboid.save(tag);
        tag.putInt("Progress", progress);
        tag.putInt("Crafts", crafts);
        tag.putInt("Heated", heated);
        if (clientPacket) {
            tag.putBoolean("DoorOpen", doorOpen);
        } else {
            tag.put("Inventory", items.serializeNBT(registries));
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        Cuboid.Shape before = cuboid.shape();
        super.read(tag, registries, clientPacket);
        cuboid.load(tag);
        progress = tag.getInt("Progress");
        crafts = tag.getInt("Crafts");
        heated = tag.getInt("Heated");
        if (clientPacket) {
            doorOpen = tag.getBoolean("DoorOpen");
            invalidateRenderBoundingBox();
            if (!before.equals(cuboid.shape())) CuboidEntity.refreshModel(this);
        } else if (tag.contains("Inventory")) {
            items.deserializeNBT(registries, tag.getCompound("Inventory"));
            dirty = true;
        }
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return cuboid.bounds(worldPosition).inflate(cuboid.width());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        BrickOvenBlockEntity oven = controller();
        if (oven == null) return false;
        int area = oven.cuboid.width() * oven.cuboid.width();
        int lit = 0;
        for (BlockPos pos : Cuboid.positions(oven.worldPosition, oven.cuboid.width(), 1)) {
            if (CastingHeat.below(level, pos) != CastingHeat.NONE) lit++;
        }
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable("spicedcider.brick_oven.heated", lit, area).withStyle(lit == 0 ? ChatFormatting.RED : ChatFormatting.GRAY)));
        tooltip.add(Component.literal("    ").append(Component.translatable("spicedcider.brick_oven.batch", oven.cuboid.volume()).withStyle(ChatFormatting.GRAY)));
        return true;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new BrickOvenMenu(id, inventory, this, data);
    }
}
