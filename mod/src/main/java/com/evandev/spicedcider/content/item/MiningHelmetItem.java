package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModDataComponents;
import com.evandev.spicedcider.registry.ModSounds;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class MiningHelmetItem extends Item implements Equipable {
    public static final int DURABILITY = 330;
    private static final int ENCHANTABILITY = 10;
    private static final TagKey<Item> STEEL_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/steel"));

    public MiningHelmetItem(Properties properties) {
        super(properties.stacksTo(1).durability(DURABILITY).attributes(attributes()));
    }

    private static ItemAttributeModifiers attributes() {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "mining_helmet");
        return ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(id, 3.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, 1.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
                .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, 0.1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HEAD)
                .build();
    }

    public static boolean isLit(ItemStack stack) {
        return stack.getItem() instanceof MiningHelmetItem && stack.getOrDefault(ModDataComponents.LIT.get(), false);
    }

    @Override
    public @NotNull EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public @NotNull Holder<SoundEvent> getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_CHAIN;
    }

    @Override
    public int getEnchantmentValue() {
        return ENCHANTABILITY;
    }

    @Override
    public boolean isValidRepairItem(@NotNull ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(STEEL_INGOTS);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        toggle(level, player, stack, player);
        return InteractionResultHolder.consume(stack);
    }

    public static void toggleWorn(Player player) {
        ItemStack stack = player.getItemBySlot(EquipmentSlot.HEAD);
        if (stack.getItem() instanceof MiningHelmetItem) {
            toggle(player.level(), player, stack, null);
            return;
        }
        ItemStack lantern = HandLanternItem.beltLantern(player);
        if (!lantern.isEmpty()) HandLanternItem.toggle(player.level(), player, lantern, null);
    }

    private static void toggle(Level level, Player player, ItemStack stack, Player except) {
        stack.set(ModDataComponents.LIT.get(), !stack.getOrDefault(ModDataComponents.LIT.get(), false));
        level.playSound(except, player.getX(), player.getY(), player.getZ(), ModSounds.HAND_LANTERN_TOGGLE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
