package com.evandev.spicedcider.content.handler;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModAttributes;
import com.evandev.spicedcider.util.ToolStats;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class ToolStatsEvents {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void applyToolStats(ModifyDefaultComponentsEvent event) {
        ToolStats table = ToolStats.get();
        if (table.isEmpty()) return;
        table.reportMissingIds();

        int modified = 0;
        for (Item item : event.getAllItems().toList()) {
            Optional<Float> damage = table.attackDamage(item);
            ItemAttributeModifiers retunedDamage = damage.map(value -> retunedDamage(item, value)).orElse(null);
            if (retunedDamage != null) {
                event.modify(item, builder -> builder.set(DataComponents.ATTRIBUTE_MODIFIERS, retunedDamage));
                modified++;
            }

            Optional<ToolStats.Stats> found = table.lookup(item);
            Optional<ToolStats.MiningRule> mining = table.miningRule(item);
            if (found.isEmpty()) {
                Tool fast = mining.map(rule -> withMiningRule(item, item.components().get(DataComponents.TOOL), Optional.empty(), rule)).orElse(null);
                if (fast != null) {
                    event.modify(item, builder -> builder.set(DataComponents.TOOL, fast));
                    modified++;
                }
                continue;
            }

            ToolStats.Stats stats = found.get();
            int maxDamage = item.components().getOrDefault(DataComponents.MAX_DAMAGE, 0);
            if (maxDamage <= 0 && !(item instanceof TieredItem) && stats.durability().isPresent()) continue;
            boolean unbreakable = maxDamage <= 0 || maxDamage >= Integer.MAX_VALUE || item.components().has(DataComponents.UNBREAKABLE);

            Tool retuned = retunedTool(item, stats);
            Tool tool = mining.map(rule -> withMiningRule(item, retuned != null ? retuned : item.components().get(DataComponents.TOOL), stats.speed(), rule)).orElse(retuned);
            ItemAttributeModifiers armor = retunedArmor(item, stats);
            event.modify(item, builder -> {
                if (!unbreakable) stats.durability().ifPresent(value -> builder.set(DataComponents.MAX_DAMAGE, value));
                if (tool != null) builder.set(DataComponents.TOOL, tool);
                if (armor != null) builder.set(DataComponents.ATTRIBUTE_MODIFIERS, armor);
            });
            modified++;
        }
        SpicedCider.LOGGER.info("Tool stats: modified {} items", modified);
    }

    private static ItemAttributeModifiers retunedDamage(Item item, float damage) {
        ItemAttributeModifiers base = item.components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        if (base.modifiers().isEmpty()) base = item.getDefaultAttributeModifiers();

        boolean changed = false;
        boolean unarmed = damage <= 1.0F;
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : base.modifiers()) {
            AttributeModifier modifier = entry.modifier();
            if (unarmed && (modifier.id().equals(Item.BASE_ATTACK_DAMAGE_ID) || modifier.id().equals(Item.BASE_ATTACK_SPEED_ID))) {
                changed = true;
                continue;
            }
            if (entry.attribute().is(Attributes.ATTACK_DAMAGE) && modifier.id().equals(Item.BASE_ATTACK_DAMAGE_ID)) {
                modifier = new AttributeModifier(modifier.id(), damage - 1.0, modifier.operation());
                changed = true;
            }
            builder.add(entry.attribute(), modifier, entry.slot());
        }
        if (!changed) {
            SpicedCider.LOGGER.warn("Tool stats: {} has no base attack damage to retune", BuiltInRegistries.ITEM.getKey(item));
            return null;
        }
        return builder.build();
    }

    private static ItemAttributeModifiers retunedArmor(Item item, ToolStats.Stats stats) {
        String piece = ToolStats.armorPiece(item);
        if (piece == null || !(item instanceof Equipable equipable)) return null;
        Integer defense = stats.defense().get(piece);
        Float blastReduction = stats.blastReduction().get(piece);
        if (defense == null && stats.toughness().isEmpty() && stats.movementSpeed().isEmpty() && blastReduction == null) return null;

        ItemAttributeModifiers base = item.components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        if (base.modifiers().isEmpty()) base = item.getDefaultAttributeModifiers();

        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : base.modifiers()) {
            AttributeModifier modifier = entry.modifier();
            if (stats.movementSpeed().isPresent() && entry.attribute().is(Attributes.MOVEMENT_SPEED)) {
                continue;
            }
            if (defense != null && entry.attribute().is(Attributes.ARMOR)) {
                modifier = new AttributeModifier(modifier.id(), defense, modifier.operation());
            } else if (stats.toughness().isPresent() && entry.attribute().is(Attributes.ARMOR_TOUGHNESS)) {
                modifier = new AttributeModifier(modifier.id(), stats.toughness().get(), modifier.operation());
            }
            builder.add(entry.attribute(), modifier, entry.slot());
        }
        if (stats.movementSpeed().isPresent() && stats.movementSpeed().get() != 0.0F) {
            EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(equipable.getEquipmentSlot());
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "armor_movement_speed." + slot.getSerializedName());
            builder.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(id, stats.movementSpeed().get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slot);
        }
        if (blastReduction != null) {
            EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(equipable.getEquipmentSlot());
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "armor_blast_reduction." + slot.getSerializedName());
            builder.add(ModAttributes.EXPLOSIVE_DAMAGE_REDUCTION, new AttributeModifier(id, blastReduction, AttributeModifier.Operation.ADD_VALUE), slot);
        }
        return builder.build();
    }

    private static Tool withMiningRule(Item item, Tool tool, Optional<Float> speed, ToolStats.MiningRule rule) {
        if (tool == null || !(item instanceof TieredItem tiered)) return tool;
        float base = speed.orElse(tiered.getTier().getSpeed());
        HolderSet<Block> blocks = BuiltInRegistries.BLOCK.getOrCreateTag(TagKey.create(Registries.BLOCK, rule.blocks()));
        List<Tool.Rule> rules = new ArrayList<>(tool.rules().size() + 1);
        rules.addAll(tool.rules());
        Tool.Rule added = new Tool.Rule(blocks, Optional.of(base * rule.multiplier()), rule.correct() ? Optional.of(true) : Optional.empty());
        rules.add(rule.correct() ? rules.size() : 0, added);
        return new Tool(rules, tool.defaultMiningSpeed(), tool.damagePerBlock());
    }

    private static Tool retunedTool(Item item, ToolStats.Stats stats) {
        if (stats.speed().isEmpty() && stats.incorrect().isEmpty()) return null;
        if (!(item instanceof TieredItem tiered)) return null;
        Tool tool = item.components().get(DataComponents.TOOL);
        if (tool == null) return null;

        float oldSpeed = tiered.getTier().getSpeed();
        Optional<HolderSet<Block>> incorrect = stats.incorrect()
                .map(id -> BuiltInRegistries.BLOCK.getOrCreateTag(TagKey.create(Registries.BLOCK, id)));
        boolean retuneSpeed = stats.speed().isPresent() && !(item instanceof SwordItem);
        boolean changed = false;
        List<Tool.Rule> rules = new ArrayList<>(tool.rules().size());
        for (Tool.Rule rule : tool.rules()) {
            if (incorrect.isPresent() && rule.correctForDrops().isPresent() && !rule.correctForDrops().get()) {
                rules.add(new Tool.Rule(incorrect.get(), rule.speed(), rule.correctForDrops()));
                changed = true;
            } else if (retuneSpeed && rule.speed().isPresent() && Math.abs(rule.speed().get() - oldSpeed) < 1.0E-4F) {
                rules.add(new Tool.Rule(rule.blocks(), Optional.of(stats.speed().get()), rule.correctForDrops()));
                changed = true;
            } else {
                rules.add(rule);
            }
        }
        return changed ? new Tool(rules, tool.defaultMiningSpeed(), tool.damagePerBlock()) : null;
    }
}
