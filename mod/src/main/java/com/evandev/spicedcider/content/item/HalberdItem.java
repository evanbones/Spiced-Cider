package com.evandev.spicedcider.content.item;

import com.evandev.spicedcider.SpicedCider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public class HalberdItem extends SwordItem {
    private static final ResourceLocation REACH = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "halberd_reach");
    private static final float DAMAGE = 4.5F;
    private static final float SPEED = -3.0F;
    private static final double EXTRA_REACH = 1.5;

    public HalberdItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    public static ItemAttributeModifiers createAttributes(Tier tier) {
        return SwordItem.createAttributes(tier, DAMAGE, SPEED)
                .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(REACH, EXTRA_REACH, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
    }

    @Override
    public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
        return true;
    }
}
