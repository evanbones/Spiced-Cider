package com.evandev.spicedcider.client.hands;

import com.evandev.manual_labour.content.block.entity.MortarBlockEntity;
import com.evandev.spicedcider.SpicedCider;
import com.simibubi.create.AllDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID, value = Dist.CLIENT)
public class WorkingHands {
    private static final TagKey<Item> PESTLES = ItemTags.create(ResourceLocation.fromNamespaceAndPath("manual_labour", "pestles"));
    private static final boolean CREATE = ModList.get().isLoaded("create");
    private static final boolean MANUAL_LABOUR = ModList.get().isLoaded("manual_labour");

    public static boolean polishing(LivingEntity entity) {
        return CREATE && entity.isUsingItem() && Sandpaper.holdsItem(entity.getUseItem());
    }

    public static HumanoidArm usedArm(LivingEntity entity) {
        return entity.getUsedItemHand() == InteractionHand.MAIN_HAND ? entity.getMainArm() : entity.getMainArm().getOpposite();
    }

    public static boolean hidesHeldItem(LivingEntity entity, ItemStack stack, HumanoidArm arm) {
        if (polishing(entity)) return arm != usedArm(entity);
        return MANUAL_LABOUR && stack.is(PESTLES) && entity instanceof Player player && grinding(player);
    }

    private static boolean grinding(Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (player == mc.player && !mc.options.keyUse.isDown()) return false;
        HitResult hit = player.pick(player.blockInteractionRange(), mc.getTimer().getGameTimeDeltaPartialTick(true), false);
        return hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK && Mortar.processing(player, block);
    }

    public static <T extends LivingEntity> void pose(PlayerModel<T> model, T entity, float ageInTicks) {
        if (!polishing(entity)) return;
        boolean rightUsed = usedArm(entity) == HumanoidArm.RIGHT;
        float rub = Mth.sin(ageInTicks * 0.9F) * 0.12F;
        set(model.rightArm, -0.9F + (rightUsed ? rub : 0.0F), -0.45F);
        set(model.leftArm, -0.9F + (rightUsed ? 0.0F : rub), 0.45F);
        model.rightSleeve.copyFrom(model.rightArm);
        model.leftSleeve.copyFrom(model.leftArm);
    }

    private static void set(ModelPart arm, float xRot, float yRot) {
        arm.xRot = xRot;
        arm.yRot = yRot;
        arm.zRot = 0.0F;
    }

    @SubscribeEvent
    public static void hideHand(RenderHandEvent event) {
        Player player = Minecraft.getInstance().player;
        if (player != null && polishing(player) && event.getHand() != player.getUsedItemHand()) event.setCanceled(true);
    }

    private static class Sandpaper {
        static boolean holdsItem(ItemStack stack) {
            return stack.has(AllDataComponents.SAND_PAPER_POLISHING);
        }
    }

    private static class Mortar {
        static boolean processing(Player player, BlockHitResult hit) {
            return player.level().getBlockEntity(hit.getBlockPos()) instanceof MortarBlockEntity mortar && mortar.isProcessing();
        }
    }
}
