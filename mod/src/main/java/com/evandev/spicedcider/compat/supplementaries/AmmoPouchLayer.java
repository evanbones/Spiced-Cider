package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.networking.AmmoPouchShownPayload;
import com.evandev.spicedcider.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;

public class AmmoPouchLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final IntSet SHOWN = new IntOpenHashSet();
    private ItemStack pouch;

    public AmmoPouchLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerSkin.Model skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new AmmoPouchLayer(renderer));
        }
    }

    public static void registerClient() {
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> SHOWN.clear());
    }

    public static void receive(AmmoPouchShownPayload payload) {
        if (payload.shown()) SHOWN.add(payload.entityId());
        else SHOWN.remove(payload.entityId());
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (player.isInvisible() || !SHOWN.contains(player.getId())) return;
        if (pouch == null) pouch = new ItemStack(ModItems.AMMO_POUCH.get());
        boolean rightHanded = player.getMainArm() == HumanoidArm.RIGHT;
        ModelPart leg = rightHanded ? getParentModel().rightLeg : getParentModel().leftLeg;
        boolean armored = player.getItemBySlot(EquipmentSlot.LEGS).getItem() instanceof ArmorItem;

        poseStack.pushPose();
        if (player.isCrouching()) poseStack.translate(0.0, -0.125, -0.275);
        float swing = leg.xRot;
        leg.xRot = swing * 0.3F;
        leg.translateAndRotate(poseStack);
        leg.xRot = swing;
        double side = armored ? 0.25 : 0.22;
        poseStack.translate(rightHanded ? -side : side, -0.0625, 0.0);
        Minecraft.getInstance().getItemRenderer().renderStatic(player, pouch, ItemDisplayContext.HEAD, false,
                poseStack, buffer, player.level(), packedLight, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }
}
