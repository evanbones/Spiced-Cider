package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.compat.boatload.VehicleCushions;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.entities.vehicle.VehicleWoods;
import com.evandev.spicedcider.registry.ModEntityTypes;
import com.evandev.spicedcider.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class VehicleItem extends Item {
    public final VehicleKind kind;
    public final ResourceLocation planks;
    public final ResourceLocation texture;

    public VehicleItem(VehicleKind kind, ResourceLocation planks, ResourceLocation texture) {
        super(new Properties().stacksTo(1));
        this.kind = kind;
        this.planks = planks;
        this.texture = texture;
    }

    @Override
    public @NotNull Component getName(@NotNull ItemStack stack) {
        return VehicleWoods.name(this);
    }

    public static ItemStack tool(ItemStack plow) {
        ItemContainerContents fitted = plow.get(ModDataComponents.PLOW_TOOL);
        return fitted == null ? new ItemStack(Items.IRON_HOE) : fitted.copyOne();
    }

    public static ItemStack fitTool(ItemStack plow, ItemStack tool) {
        plow.set(ModDataComponents.PLOW_TOOL, tool.isEmpty() ? ItemContainerContents.EMPTY : ItemContainerContents.fromItems(List.of(tool)));
        return plow;
    }

    @Override
    public @NotNull ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        return kind == VehicleKind.PLOW ? fitTool(stack, ItemStack.EMPTY) : stack;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        if (kind != VehicleKind.PLOW) return;
        ItemStack tool = tool(stack);
        if (!tool.isEmpty()) tooltip.add(tool.getHoverName().copy().withStyle(ChatFormatting.GRAY));
    }

    @Override
    public @NotNull InteractionResult interactLivingEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull LivingEntity target, @NotNull InteractionHand hand) {
        if (!(target instanceof AbstractHorse horse) || !HitchedVehicle.canPull(horse)) return InteractionResult.PASS;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        HitchedVehicle vehicle = create(player.level(), stack);
        if (vehicle == null) return InteractionResult.FAIL;
        vehicle.placeBehind(horse);
        player.level().addFreshEntity(vehicle);
        vehicle.hitch(horse);
        stack.consume(1, player);
        return InteractionResult.CONSUME;
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != Direction.UP) return InteractionResult.PASS;
        Level level = context.getLevel();
        Vec3 spot = context.getClickLocation();
        HitchedVehicle vehicle = create(level, context.getItemInHand());
        if (vehicle == null) return InteractionResult.FAIL;
        vehicle.moveTo(spot.x, spot.y, spot.z, context.getRotation(), 0.0F);
        if (!level.noCollision(vehicle, vehicle.getBoundingBox().deflate(0.05))) return InteractionResult.FAIL;
        if (!level.isClientSide) {
            level.addFreshEntity(vehicle);
            level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 0.8F);
            level.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, spot);
            context.getItemInHand().consume(1, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    private HitchedVehicle create(Level level, ItemStack stack) {
        HitchedVehicle vehicle = ModEntityTypes.vehicle(kind).create(level);
        if (vehicle == null) return null;
        vehicle.setVehicleItem(this);
        VehicleCushions.fromItem(stack, vehicle);
        if (kind == VehicleKind.PLOW) vehicle.setTool(tool(stack));
        vehicle.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
        return vehicle;
    }
}
