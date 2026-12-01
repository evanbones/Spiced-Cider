package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.goat.Goat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Optional;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class BottleMilkingEvents {
    public static final TagKey<EntityType<?>> MILKABLE_WITH_BOTTLE = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "milkable_with_bottle"));
    private static final ResourceLocation MILK_BOTTLE = ResourceLocation.fromNamespaceAndPath("farmersdelight", "milk_bottle");

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        if (!held.is(Items.GLASS_BOTTLE) || !(event.getTarget() instanceof LivingEntity target) || target.isBaby()
                || !target.getType().is(MILKABLE_WITH_BOTTLE)) return;
        Optional<Item> milk = BuiltInRegistries.ITEM.getOptional(MILK_BOTTLE);
        if (milk.isEmpty()) return;
        if (!event.getLevel().isClientSide()) {
            player.playSound(target instanceof Goat ? SoundEvents.GOAT_MILK : SoundEvents.COW_MILK, 1.0F, 1.0F);
            player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(held, player, new ItemStack(milk.get())));
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide()));
    }
}
