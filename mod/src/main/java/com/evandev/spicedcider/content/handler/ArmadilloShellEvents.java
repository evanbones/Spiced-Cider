package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class ArmadilloShellEvents {

    private static final ResourceLocation SHELL_HEALTH = ResourceLocation.fromNamespaceAndPath("bigbrain", "shell_health");
    private static final int FULL_SHELL = 13;

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void onBabySpawn(BabyEntitySpawnEvent event) {
        if (!(event.getChild() instanceof Armadillo baby) || !ModList.get().isLoaded("bigbrain")) return;
        AttachmentType<?> type = NeoForgeRegistries.ATTACHMENT_TYPES.get(SHELL_HEALTH);
        if (type != null) baby.setData((AttachmentType<Integer>) type, FULL_SHELL);
    }
}
