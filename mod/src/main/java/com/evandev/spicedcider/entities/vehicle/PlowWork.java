package com.evandev.spicedcider.entities.vehicle;

import com.evandev.spicedcider.registry.ModTags;
import com.evandev.spicedcider.util.BrokenItemUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

class PlowWork {
    private static final double BLADE_OFFSET = -1.0;
    private static final int[] GROUND_HEIGHTS = {0, -1, -2};
    private static final int[] PLANT_HEIGHTS = {0, 1, -1};

    private final HitchedVehicle plow;
    private final ServerLevel level;
    @Nullable
    private final ServerPlayer driver;
    private final PlowTool kind;
    private final ItemStack tool;
    private boolean planted;

    private PlowWork(HitchedVehicle plow, ServerLevel level, @Nullable ServerPlayer driver, PlowTool kind, ItemStack tool) {
        this.plow = plow;
        this.level = level;
        this.driver = driver;
        this.kind = kind;
        this.tool = tool;
    }

    static void run(HitchedVehicle plow, ServerLevel level, @Nullable ServerPlayer driver) {
        ItemStack tool = plow.tool().copy();
        PlowTool kind = PlowTool.of(tool);
        if (kind == null || BrokenItemUtil.isBroken(tool)) return;
        new PlowWork(plow, level, driver, kind, tool).run();
    }

    private void run() {
        int worked = 0;
        for (int side = -1; side <= 1 && !tool.isEmpty(); side++) {
            Vec3 blade = plow.toWorld(new Vec3(side, 0.0, BLADE_OFFSET));
            for (int height : kind == PlowTool.SHEARS ? PLANT_HEIGHTS : GROUND_HEIGHTS) {
                BlockPos pos = BlockPos.containing(blade.x, plow.getY() + 0.2 + height, blade.z);
                if (driver != null && (!driver.mayBuild() || !level.mayInteract(driver, pos))) continue;
                boolean changed = switch (kind) {
                    case HOE -> till(pos);
                    case SHOVEL -> flatten(pos);
                    case SHEARS -> cut(pos);
                };
                if (changed) {
                    worked++;
                    tool.hurtAndBreak(1, level, driver, item -> plow.playSound(SoundEvents.ITEM_BREAK, 0.8F, 0.8F + level.random.nextFloat() * 0.4F));
                }
                if (kind == PlowTool.HOE && plant(pos) || changed) break;
            }
        }
        if (worked > 0) {
            plow.playSound(kind.sound, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
            if (tool.isDamageableItem() || tool.isEmpty()) plow.setTool(tool);
        } else if (planted) {
            plow.playSound(SoundEvents.CROP_PLANTED, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
        }
    }

    private boolean till(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModTags.Blocks.PLOWABLE) || !clearCover(pos)) return false;
        BlockState result = state;
        for (int pass = 0; pass < 2; pass++) {
            BlockState next = modified(result, pos, ItemAbilities.HOE_TILL);
            if (next == null || next == result) break;
            level.setBlock(pos, next, Block.UPDATE_ALL_IMMEDIATE);
            result = next;
        }
        return result != state && changed(pos, result);
    }

    private boolean flatten(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(ModTags.Blocks.PLOWABLE) && !level.isEmptyBlock(pos.above())) return false;
        BlockState result = modified(state, pos, ItemAbilities.SHOVEL_FLATTEN);
        if (result == null || result == state || !clearCover(pos)) return false;
        level.setBlock(pos, result, Block.UPDATE_ALL_IMMEDIATE);
        return changed(pos, result);
    }

    private boolean cut(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(ModTags.Blocks.CLEARED_BY_PLOW)) {
            clear(pos, state);
            return true;
        }
        IntegerProperty age = ripeAge(state);
        if (age == null) return false;
        List<ItemStack> drops = drops(pos, state);
        Item seed = state.getBlock().getCloneItemStack(level, pos, state).getItem();
        ItemStack replanted = drops.stream().filter(drop -> drop.is(seed)).findFirst().orElse(ItemStack.EMPTY);
        if (replanted.isEmpty()) {
            level.destroyBlock(pos, false, worker());
        } else {
            replanted.shrink(1);
            level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
            level.setBlock(pos, state.setValue(age, Collections.min(age.getPossibleValues())), Block.UPDATE_ALL);
            changed(pos, state);
        }
        drops.forEach(drop -> plow.stow(drop, pos));
        return true;
    }

    private boolean plant(BlockPos ground) {
        BlockPos pos = ground.above();
        if (!(level.getBlockState(ground).getBlock() instanceof FarmBlock) || !level.isEmptyBlock(pos)) return false;
        ItemStack seed = plow.findCargo(stack -> stack.getItem() instanceof BlockItem item && isCrop(item.getBlock().defaultBlockState())
                && item.getBlock().defaultBlockState().canSurvive(level, pos));
        if (seed.isEmpty()) return false;
        BlockState crop = ((BlockItem) seed.getItem()).getBlock().defaultBlockState();
        level.setBlock(pos, crop, Block.UPDATE_ALL);
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(worker(), crop));
        seed.shrink(1);
        planted = true;
        return true;
    }

    private static boolean isCrop(BlockState state) {
        return state.is(BlockTags.CROPS) || state.getBlock() instanceof CropBlock || state.getBlock() instanceof StemBlock;
    }

    @Nullable
    private static IntegerProperty ripeAge(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof StemBlock || !isCrop(state) && !(block instanceof NetherWartBlock)) return null;
        for (Property<?> property : state.getProperties()) {
            if (!(property instanceof IntegerProperty age) || !age.getName().equals("age")) continue;
            boolean ripe = block instanceof CropBlock crop ? crop.isMaxAge(state) : state.getValue(age).equals(Collections.max(age.getPossibleValues()));
            return ripe ? age : null;
        }
        return null;
    }

    private boolean clearCover(BlockPos ground) {
        BlockPos pos = ground.above();
        BlockState cover = level.getBlockState(pos);
        if (cover.isAir()) return true;
        if (!cover.is(ModTags.Blocks.CLEARED_BY_PLOW)) return false;
        clear(pos, cover);
        return true;
    }

    private void clear(BlockPos pos, BlockState state) {
        List<ItemStack> drops = drops(pos, state);
        level.destroyBlock(pos, false, worker());
        drops.forEach(drop -> plow.stow(drop, pos));
    }

    private List<ItemStack> drops(BlockPos pos, BlockState state) {
        return Block.getDrops(state, level, pos, level.getBlockEntity(pos), worker(), tool);
    }

    @Nullable
    private BlockState modified(BlockState state, BlockPos pos, ItemAbility ability) {
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        return state.getToolModifiedState(new UseOnContext(level, driver, InteractionHand.MAIN_HAND, tool, hit), ability, false);
    }

    private boolean changed(BlockPos pos, BlockState state) {
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(worker(), state));
        return true;
    }

    private Entity worker() {
        return driver != null ? driver : plow;
    }
}
