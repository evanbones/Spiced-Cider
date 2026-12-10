package com.evandev.spicedcider.compat.create;

import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.evandev.spicedcider.content.dyeing.DyeMixing;
import com.evandev.spicedcider.content.dyeing.DyedWater;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

public class BasinDyeing {
    public static final int BOTTLE = 250;
    public static final ResourceLocation DYE_BOTTLE = ResourceLocation.fromNamespaceAndPath("amendments", "dye_bottle");
    private static final boolean MOONLIGHT = ModList.get().isLoaded("moonlight");

    public static boolean enabled() {
        return MOONLIGHT && SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.basinDyeing, false);
    }

    @Nullable
    public static Item dyeBottle() {
        return BuiltInRegistries.ITEM.getOptional(DYE_BOTTLE).orElse(null);
    }

    public static boolean isDyeBottle(ItemStack stack) {
        Item bottle = dyeBottle();
        return bottle != null && stack.is(bottle);
    }

    public static int bottleColor(ItemStack stack) {
        DyedItemColor color = stack.get(DataComponents.DYED_COLOR);
        return color == null ? DyeColor.WHITE.getTextureDiffuseColor() : color.rgb() | 0xFF000000;
    }

    public static ItemStack fillBottle(Item bottle, int color) {
        ItemStack stack = new ItemStack(bottle);
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, false));
        return stack;
    }

    public static boolean tryUse(Level level, BasinBlockEntity basin, Player player, InteractionHand hand, ItemStack held, Direction face) {
        if (held.isEmpty() || player.isSecondaryUseActive() || !enabled()) return false;
        IFluidHandler tank = basin.inputTank.getCapability();
        int dyed = find(tank, true);
        int plain = find(tank, false);
        Item bottle = dyeBottle();
        if (held.is(Items.GLASS_BOTTLE)) {
            if (bottle == null || dyed < 0 || tank.getFluidInTank(dyed).getAmount() < BOTTLE) return false;
            if (!level.isClientSide()) scoop(level, basin, tank, tank.getFluidInTank(dyed).copy(), player, hand, held, bottle);
            return true;
        }
        if (bottle != null && held.is(bottle)) {
            return pour(level, basin, tank, dyed >= 0 ? dyed : plain, dyed >= 0, player, hand, held);
        }
        if (held.is(Items.WATER_BUCKET) && dyed >= 0) {
            FluidStack water = tank.getFluidInTank(dyed).copy();
            if (water.getAmount() + FluidType.BUCKET_VOLUME > tank.getTankCapacity(dyed)) return true;
            if (!level.isClientSide()) {
                replace(tank, water, DyedWater.of(DyedWater.color(water), water.getAmount() + FluidType.BUCKET_VOLUME));
                if (!player.getAbilities().instabuild) player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.BUCKET)));
                sound(level, basin, SoundEvents.BUCKET_EMPTY, 1.0F);
                changed(basin);
            }
            return true;
        }
        if (face != Direction.UP) return false;
        if (held.is(Tags.Items.DYES)) {
            DyeColor dye = DyeColor.getColor(held);
            if (dye == null || (dyed < 0 && plain < 0)) return false;
            if (!level.isClientSide()) addDye(level, basin, tank, tank.getFluidInTank(dyed >= 0 ? dyed : plain).copy(), dyed >= 0, dye, player, held);
            return true;
        }
        if (dyed < 0) return false;
        return dip(level, basin, tank, tank.getFluidInTank(dyed).copy(), player, hand, held);
    }

    private static int find(IFluidHandler tank, boolean dyed) {
        for (int i = 0; i < tank.getTanks(); i++) {
            FluidStack stack = tank.getFluidInTank(i);
            if (dyed ? DyedWater.isDyed(stack) : DyedWater.isPlainWater(stack)) return i;
        }
        return -1;
    }

    private static void replace(IFluidHandler tank, FluidStack before, FluidStack after) {
        tank.drain(before, IFluidHandler.FluidAction.EXECUTE);
        tank.fill(after, IFluidHandler.FluidAction.EXECUTE);
    }

    private static void addDye(Level level, BasinBlockEntity basin, IFluidHandler tank, FluidStack water, boolean dyed, DyeColor dye, Player player, ItemStack held) {
        int added = dye.getTextureDiffuseColor();
        int color = dyed ? DyeMixing.mix(DyedWater.color(water), added, Math.min(2, Math.max(1, water.getAmount() / BOTTLE)), 1) : added;
        if (dyed && color == DyedWater.color(water)) return;
        replace(tank, water, DyedWater.of(color, water.getAmount()));
        used(level, basin, player, held);
        sound(level, basin, SoundEvents.DYE_USE, 1.0F);
        sound(level, basin, SoundEvents.BUCKET_EMPTY, 1.3F);
        held.consume(1, player);
        changed(basin);
    }

    private static boolean pour(Level level, BasinBlockEntity basin, IFluidHandler tank, int index, boolean dyed, Player player, InteractionHand hand, ItemStack held) {
        int color = bottleColor(held);
        FluidStack after;
        FluidStack before = FluidStack.EMPTY;
        if (index < 0) {
            after = DyedWater.of(color, BOTTLE);
            if (tank.fill(after, IFluidHandler.FluidAction.SIMULATE) < BOTTLE) return false;
        } else {
            before = tank.getFluidInTank(index).copy();
            if (before.getAmount() + BOTTLE > tank.getTankCapacity(index)) return false;
            int mixed = dyed ? DyeMixing.mix(DyedWater.color(before), color, before.getAmount(), BOTTLE) : color;
            after = DyedWater.of(mixed, before.getAmount() + BOTTLE);
        }
        if (level.isClientSide()) return true;
        if (before.isEmpty()) tank.fill(after, IFluidHandler.FluidAction.EXECUTE);
        else replace(tank, before, after);
        used(level, basin, player, held);
        sound(level, basin, SoundEvents.BOTTLE_EMPTY, 1.0F);
        level.gameEvent(player, GameEvent.FLUID_PLACE, basin.getBlockPos());
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.GLASS_BOTTLE)));
        changed(basin);
        return true;
    }

    private static void scoop(Level level, BasinBlockEntity basin, IFluidHandler tank, FluidStack water, Player player, InteractionHand hand, ItemStack held, Item bottle) {
        tank.drain(water.copyWithAmount(BOTTLE), IFluidHandler.FluidAction.EXECUTE);
        used(level, basin, player, held);
        sound(level, basin, SoundEvents.BOTTLE_FILL, 1.0F);
        level.gameEvent(player, GameEvent.FLUID_PICKUP, basin.getBlockPos());
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, fillBottle(bottle, DyedWater.color(water))));
        changed(basin);
    }

    private static boolean dip(Level level, BasinBlockEntity basin, IFluidHandler tank, FluidStack water, Player player, InteractionHand hand, ItemStack held) {
        ItemStack result = dyed(held.copyWithCount(1), DyedWater.color(water));
        if (result == null) return false;
        int dips = Math.min(held.getCount(), water.getAmount() / BOTTLE);
        if (dips <= 0) return false;
        if (level.isClientSide()) return true;
        tank.drain(water.copyWithAmount(dips * BOTTLE), IFluidHandler.FluidAction.EXECUTE);
        used(level, basin, player, held);
        held.shrink(dips);
        result.setCount(dips);
        if (held.isEmpty()) player.setItemInHand(hand, result);
        else ItemHandlerHelper.giveItemToPlayer(player, result);
        sound(level, basin, SoundEvents.BUCKET_EMPTY, 1.3F);
        if (level instanceof ServerLevel server) {
            BlockPos pos = basin.getBlockPos();
            server.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 8, 0.2, 0.02, 0.2, 0.0);
        }
        changed(basin);
        return true;
    }

    @Nullable
    public static ItemStack dyed(ItemStack stack, int color) {
        if (stack.isEmpty()) return null;
        if (stack.is(ItemTags.DYEABLE)) {
            DyedItemColor current = stack.get(DataComponents.DYED_COLOR);
            int rgb = (current == null ? color : DyeMixing.mix(color, current.rgb(), 1, 1)) & 0xFFFFFF;
            if (current != null && (current.rgb() & 0xFFFFFF) == rgb) return null;
            ItemStack result = stack.copy();
            result.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb, current == null || current.showInTooltip()));
            return result;
        }
        if (isDyeBottle(stack)) return null;
        Item recolored = DyeMixing.recolored(stack.getItem(), DyeMixing.closest(color));
        if (recolored == null || recolored == stack.getItem() || recolored == Items.AIR) return null;
        return stack.transmuteCopy(recolored, stack.getCount());
    }

    private static void used(Level level, BasinBlockEntity basin, Player player, ItemStack held) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, basin.getBlockPos());
        serverPlayer.awardStat(Stats.ITEM_USED.get(held.getItem()));
        CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, basin.getBlockPos(), held);
    }

    private static void sound(Level level, BasinBlockEntity basin, SoundEvent sound, float pitch) {
        level.playSound(null, basin.getBlockPos(), sound, SoundSource.BLOCKS, 1.0F, pitch);
    }

    private static void changed(BasinBlockEntity basin) {
        basin.notifyChangeOfContents();
        basin.notifyUpdate();
    }
}
