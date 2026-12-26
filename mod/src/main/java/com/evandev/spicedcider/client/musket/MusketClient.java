package com.evandev.spicedcider.client.musket;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.item.musket.MusketItem;
import com.evandev.spicedcider.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class MusketClient {
    public static final IClientItemExtensions EXTENSIONS = new IClientItemExtensions() {
        @Override
        public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
            return isAiming(entity, stack) ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
        }
    };

    public static boolean isAiming(LivingEntity entity, ItemStack stack) {
        return !entity.isUsingItem() && MusketItem.isLoaded(stack) && entity.getMainHandItem() == stack;
    }

    private static boolean isLoading(LivingEntity entity, ItemStack stack) {
        return entity.isUsingItem() && (entity.getUseItem() == stack || entity.getItemInHand(entity.getUsedItemHand()) == stack);
    }

    public static void registerItemProperties() {
        registerItemProperties(ModItems.MUSKET.get());
        if (ModItems.HANDCANNON != null) registerItemProperties(ModItems.HANDCANNON.get());
    }

    private static void registerItemProperties(Item gun) {
        ItemProperties.register(gun, id("loaded"), (stack, level, entity, seed) -> MusketItem.isLoaded(stack) ? 1.0F : 0.0F);
        ItemProperties.register(gun, id("loading"), (stack, level, entity, seed) -> entity != null && isLoading(entity, stack) ? 1.0F : 0.0F);
        ItemProperties.register(gun, id("aiming"), (stack, level, entity, seed) -> entity != null && isAiming(entity, stack) ? 1.0F : 0.0F);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, path);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRenderHand(RenderHandEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof MusketItem)) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.isScoping()) return;
        ItemInHandRenderer renderer = mc.getEntityRenderDispatcher().getItemInHandRenderer();
        InteractionHand hand = event.getHand();
        boolean right = (hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite()) == HumanoidArm.RIGHT;
        float sign = right ? 1.0F : -1.0F;
        float equip = event.getEquipProgress();
        float swing = event.getSwingProgress();
        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        if (hand == InteractionHand.OFF_HAND) {
            poseStack.translate(sign * 0.56, -0.52 - 0.6 * equip, -0.72);
        } else {
            poseStack.translate(sign * 0.56, -0.52, -0.72);
            if (swing > 0.0F) {
                float sharp = Mth.sin(Mth.sqrt(swing) * Mth.PI);
                float normal = Mth.sin(swing * Mth.PI);
                poseStack.translate(sign * 0.05 * (1.0F - normal), 0.05 * (1.0F - normal), 0.05 - 0.4 * sharp);
                poseStack.mulPose(Axis.XP.rotationDegrees(180.0F + sign * 20.0F * (1.0F - sharp)));
            } else if (player.isUsingItem() && player.getUsedItemHand() == hand) {
                float usingTicks = player.getTicksUsingItem() + event.getPartialTick() - 1.0F;
                int stage = MusketItem.getLoadingStage(stack) + (int) (usingTicks / MusketItem.TICKS_PER_STAGE);
                int reload = MusketItem.reloadDuration(stack);
                if (reload > 0 && usingTicks < reload + 5) {
                    poseStack.translate(0.0, -0.3, 0.05);
                    poseStack.mulPose(Axis.XP.rotationDegrees(60.0F));
                    poseStack.mulPose(Axis.ZP.rotationDegrees(sign * 10.0F));
                    float t = 0.0F;
                    if (usingTicks >= MusketItem.TICKS_PER_STAGE && stage <= MusketItem.LOADING_STAGES) {
                        usingTicks %= MusketItem.TICKS_PER_STAGE;
                        if (usingTicks < 4.0F) t = (4.0F - usingTicks) / 4.0F;
                    }
                    if (usingTicks >= MusketItem.TICKS_PER_STAGE - 2 && stage < MusketItem.LOADING_STAGES) {
                        t = Mth.sin(Mth.HALF_PI * Mth.sqrt((usingTicks - MusketItem.TICKS_PER_STAGE + 2.0F) / 2.0F));
                    }
                    poseStack.translate(0.0, 0.0, 0.025 * t);
                }
            } else {
                poseStack.translate(0.0, -0.6 * equip, 0.0);
            }
        }
        renderer.renderItem(player, stack, right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, !right,
                poseStack, event.getMultiBufferSource(), event.getPackedLight());
        poseStack.popPose();
        event.setCanceled(true);
    }
}
