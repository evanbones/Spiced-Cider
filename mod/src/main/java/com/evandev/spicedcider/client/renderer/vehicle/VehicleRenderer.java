package com.evandev.spicedcider.client.renderer.vehicle;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import com.evandev.spicedcider.compat.boatload.client.VehicleCushionRenderer;
import com.evandev.spicedcider.entities.horse.HorseTilt;
import com.evandev.spicedcider.entities.horse.HorseGait;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import com.evandev.spicedcider.registry.ModModelLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class VehicleRenderer extends EntityRenderer<HitchedVehicle> {
    private static final float BARREL_SCALE = 0.875F;
    private static final double SHAFT_HEIGHT = 0.875;
    private static final double CROSSBAR_HEIGHT = 0.625;
    private static final double CROSSBAR_BEHIND = 0.9375;
    private static final float TOOL_LEAN = 15.0F;
    private static final float TOOL_DROP = 0.25F;
    private static final float TOOL_SCALE = 0.8F;

    private final VehicleModel model;
    private final Map<BlockState, BlockEntity> chestEntities = new HashMap<>();
    private Level chestLevel;

    public VehicleRenderer(EntityRendererProvider.Context context, VehicleKind kind) {
        super(context);
        this.model = new VehicleModel(kind, context.bakeLayer(ModModelLayers.vehicle(kind)));
        this.shadowRadius = 0.9F;
    }

    @Override
    public void render(@NotNull HitchedVehicle vehicle, float entityYaw, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffers, int light) {
        AbstractHorse horse = vehicle.puller();
        float yaw = Mth.rotLerp(partialTick, vehicle.yRotO, vehicle.getYRot());
        float tilt = Mth.lerp(partialTick, vehicle.tiltO, vehicle.tilt);
        double rest = vehicle.restHeight(partialTick);
        if (horse != null) renderHitch(vehicle, horse, yaw, tilt, rest, partialTick, poseStack, buffers, light);
        poseStack.pushPose();
        poseStack.translate(0.0, rest, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(tilt));
        float hurt = vehicle.getHurtTime() - partialTick;
        if (hurt > 0.0F) {
            float damage = Math.max(0.0F, vehicle.getDamage() - partialTick);
            poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 20.0F * vehicle.getHurtDir()));
        }

        model.roll(Mth.lerp(partialTick, vehicle.wheelAngleO, vehicle.wheelAngle), Mth.lerp(partialTick, vehicle.wheelRestO, vehicle.wheelRest));
        model.show(true, horse != null);
        model.render(poseStack, buffers, vehicle.vehicleItem().texture, light);
        VehicleCushionRenderer.render(vehicle, poseStack, buffers, light);
        for (int slot = 0; slot < vehicle.kind.chests.size(); slot++) {
            ChestType type = !vehicle.hasDoubleChest() ? ChestType.SINGLE : slot == 0 ? ChestType.LEFT : ChestType.RIGHT;
            renderChest(vehicle.level(), vehicle.chestItem(slot), type, vehicle.kind.chests.get(slot), poseStack, buffers, light);
        }
        renderTool(vehicle, poseStack, buffers, light);
        poseStack.popPose();
        super.render(vehicle, entityYaw, partialTick, poseStack, buffers, light);
    }

    private void renderHitch(HitchedVehicle vehicle, AbstractHorse horse, float yaw, float tilt, double rest, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        VehicleKind kind = vehicle.kind;
        float horseYaw = Mth.rotLerp(partialTick, horse.yBodyRotO, horse.yBodyRot);
        Vec3 horsePos = horse.getPosition(partialTick).subtract(vehicle.getPosition(partialTick));
        Vec3 hinge = new Vec3(0.0, SHAFT_HEIGHT, kind.shaftHinge).xRot(tilt * Mth.DEG_TO_RAD).yRot(-yaw * Mth.DEG_TO_RAD).add(0.0, rest, 0.0);
        Vec3 tip = new Vec3(0.0, SHAFT_HEIGHT, vehicle.kind.shaftTip).yRot(-horseYaw * Mth.DEG_TO_RAD).add(horsePos);
        Vec3 shaft = tip.subtract(hinge);
        float length = (float) (shaft.length() / (kind.hitchLength + vehicle.kind.shaftTip - kind.shaftHinge));

        poseStack.pushPose();
        poseStack.translate(hinge.x, hinge.y, hinge.z);
        poseStack.mulPose(Axis.YP.rotation(Mth.PI + (float) Mth.atan2(shaft.x, shaft.z)));
        poseStack.mulPose(Axis.XP.rotation((float) Mth.atan2(shaft.y, shaft.horizontalDistance())));
        poseStack.scale(1.0F, 1.0F, length);
        poseStack.translate(0.0, -SHAFT_HEIGHT, kind.shaftHinge);
        model.renderPart("shafts", poseStack, buffers, vehicle.vehicleItem().texture, light);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(horsePos.x, horsePos.y, horsePos.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - horseYaw));
        if (HorseGait.isEnabled(horse)) {
            HorseTilt.tiltHorse(poseStack, horse, partialTick);
            poseStack.translate(0.0, HorseGait.of(horse).pose(partialTick).bodyLift() / 16.0F, 0.0);
        }
        poseStack.translate(0.0, 0.0, kind.hitchLength);
        model.renderPart("harness", poseStack, buffers, vehicle.vehicleItem().texture, light);
        poseStack.popPose();
    }

    private void renderTool(HitchedVehicle vehicle, PoseStack poseStack, MultiBufferSource buffers, int light) {
        ItemStack tool = vehicle.tool();
        if (tool.isEmpty()) return;
        for (int side = -1; side <= 1; side++) {
            poseStack.pushPose();
            poseStack.translate(side, CROSSBAR_HEIGHT, CROSSBAR_BEHIND);
            poseStack.mulPose(Axis.XP.rotationDegrees(-TOOL_LEAN));
            poseStack.translate(0.0F, -TOOL_DROP, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(-135.0F));
            poseStack.scale(TOOL_SCALE, TOOL_SCALE, TOOL_SCALE);
            Minecraft.getInstance().getItemRenderer().renderStatic(tool, ItemDisplayContext.NONE, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, vehicle.level(), vehicle.getId());
            poseStack.popPose();
        }
    }

    private void renderChest(Level level, ItemStack chest, ChestType type, Vec3 spot, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (chest.isEmpty()) return;
        BlockState state = Block.byItem(chest.getItem()).defaultBlockState();
        boolean barrel = state.hasProperty(BarrelBlock.FACING) && state.getBlock() instanceof BarrelBlock;
        if (barrel) state = state.setValue(BarrelBlock.FACING, Direction.UP);
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) state = state.setValue(HorizontalDirectionalBlock.FACING, Direction.WEST);
        if (state.hasProperty(ChestBlock.TYPE)) state = state.setValue(ChestBlock.TYPE, type);
        poseStack.pushPose();
        poseStack.translate(-spot.x, spot.y, -spot.z);
        if (barrel) poseStack.scale(BARREL_SCALE, BARREL_SCALE, BARREL_SCALE);
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        if (state.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED && renderChestEntity(level, state, poseStack, buffers, light)) {
            poseStack.popPose();
            return;
        }
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    private boolean renderChestEntity(Level level, BlockState state, PoseStack poseStack, MultiBufferSource buffers, int light) {
        if (chestLevel != level) {
            chestEntities.clear();
            chestLevel = level;
        }
        BlockEntity chest = chestEntities.computeIfAbsent(state, key -> {
            BlockEntity created = key.getBlock() instanceof EntityBlock block ? block.newBlockEntity(new BlockPos(0, level.getMinBuildHeight() - 64, 0), key) : null;
            if (created != null) created.setLevel(level);
            return created;
        });
        BlockEntityRenderer<BlockEntity> renderer = chest == null ? null : Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(chest);
        if (renderer == null) return false;
        renderer.render(chest, 0.0F, poseStack, buffers, light, OverlayTexture.NO_OVERLAY);
        return true;
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull HitchedVehicle vehicle) {
        return vehicle.vehicleItem().texture;
    }
}
