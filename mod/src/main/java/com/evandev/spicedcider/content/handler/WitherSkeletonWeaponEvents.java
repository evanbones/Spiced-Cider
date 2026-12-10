package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class WitherSkeletonWeaponEvents {
    private static final ResourceLocation HATCHET = ResourceLocation.fromNamespaceAndPath("modestmining", "flint_hatchet");

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk() || !(event.getEntity() instanceof WitherSkeleton skeleton)) return;
        if (!SpicedCiderConfig.commonOr(SpicedCiderConfig.COMMON.witherSkeletonHatchets, false)) return;
        ItemStack held = skeleton.getMainHandItem();
        if (!held.is(Items.STONE_SWORD) && !held.is(Items.STONE_AXE)) return;
        BuiltInRegistries.ITEM.getOptional(HATCHET).ifPresent(hatchet -> skeleton.setItemSlot(EquipmentSlot.MAINHAND, held.transmuteCopy(hatchet)));
    }
}
