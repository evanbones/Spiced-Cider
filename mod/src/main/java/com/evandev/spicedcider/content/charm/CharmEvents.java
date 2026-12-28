package com.evandev.spicedcider.content.charm;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.registry.ModItems;
import com.evandev.spicedcider.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = SpicedCider.MOD_ID)
public class CharmEvents {
    private static final ResourceLocation LIFE = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "life_charm");
    private static final ResourceLocation SWIFTNESS = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "swiftfoot_anklet");
    private static final ResourceLocation LUCK = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "lucky_horseshoe");
    private static final ResourceLocation BLOCK_REACH = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "sticky_hand_block_reach");
    private static final ResourceLocation STAMINA = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "stamina_vessel");
    private static final ResourceLocation STAMINA_CAPACITY = ResourceLocation.fromNamespaceAndPath("modest_meals", "stamina_capacity");
    public static final float THORNS_FRACTION = 0.3F;
    public static final float EXTRA_OFFSPRING_CHANCE = 0.8F;
    private static final Map<Player, Map<ResourceLocation, Holder<Attribute>>> WORN_ARMOR_MODIFIERS = new WeakHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        for (ItemStack stack : Charms.worn(player)) {
            if (stack.is(ModTags.Items.TICKS_IN_CHARM_SLOTS)) stack.inventoryTick(player.level(), player, -1, false);
        }
        if (player.tickCount % 5 != 0) return;
        modifier(player, Attributes.MAX_HEALTH, LIFE, ModItems.LIFE_CHARM.get(), 5.0, AttributeModifier.Operation.ADD_VALUE);
        modifier(player, Attributes.MOVEMENT_SPEED, SWIFTNESS, ModItems.SWIFTFOOT_ANKLET.get(), 0.2, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        modifier(player, Attributes.LUCK, LUCK, ModItems.LUCKY_HORSESHOE.get(), 1.0, AttributeModifier.Operation.ADD_VALUE);
        modifier(player, Attributes.BLOCK_INTERACTION_RANGE, BLOCK_REACH, ModItems.STICKY_HAND.get(), 2.0, AttributeModifier.Operation.ADD_VALUE);
        if (ModItems.STAMINA_VESSEL != null) {
            BuiltInRegistries.ATTRIBUTE.getHolder(STAMINA_CAPACITY).ifPresent(capacity ->
                    modifier(player, capacity, STAMINA, ModItems.STAMINA_VESSEL.get(), 20.0, AttributeModifier.Operation.ADD_VALUE));
        }
        wornArmorModifiers(player);
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBred(BabyEntitySpawnEvent event) {
        Player player = event.getCausedByPlayer();
        if (player == null || event.getChild() == null || !(event.getParentA() instanceof AgeableMob first) || !(event.getParentB() instanceof AgeableMob second)) return;
        if (!(first.level() instanceof ServerLevel level) || !Charms.isWearing(player, ModItems.DESTINY_KNOT.get())) return;
        if (player.getRandom().nextFloat() >= EXTRA_OFFSPRING_CHANCE) return;
        AgeableMob twin = first.getBreedOffspring(level, second);
        if (twin == null) return;
        twin.setBaby(true);
        twin.moveTo(first.getX(), first.getY(), first.getZ(), 0.0F, 0.0F);
        level.addFreshEntityWithPassengers(twin);
    }

    private static void wornArmorModifiers(Player player) {
        Map<ResourceLocation, AttributeModifier> wanted = new HashMap<>();
        Map<ResourceLocation, Holder<Attribute>> attributes = new HashMap<>();
        for (ItemStack stack : Charms.worn(player)) {
            if (!(stack.getItem() instanceof ArmorItem armor)) continue;
            stack.getAttributeModifiers().forEach(EquipmentSlotGroup.bySlot(armor.getEquipmentSlot()), (attribute, original) -> {
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "worn_curio/" + original.id().getNamespace() + "/" + original.id().getPath());
                wanted.put(id, new AttributeModifier(id, original.amount(), original.operation()));
                attributes.put(id, attribute);
            });
        }
        Map<ResourceLocation, Holder<Attribute>> applied = WORN_ARMOR_MODIFIERS.computeIfAbsent(player, p -> new HashMap<>());
        applied.entrySet().removeIf(entry -> {
            if (wanted.containsKey(entry.getKey())) return false;
            AttributeInstance instance = player.getAttribute(entry.getValue());
            if (instance != null) instance.removeModifier(entry.getKey());
            return true;
        });
        wanted.forEach((id, modifier) -> {
            AttributeInstance instance = player.getAttribute(attributes.get(id));
            if (instance == null || instance.hasModifier(id)) return;
            instance.addTransientModifier(modifier);
            applied.put(id, attributes.get(id));
        });
    }

    private static void modifier(Player player, Holder<Attribute> attribute, ResourceLocation id, Item charm, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        boolean wearing = Charms.isWearing(player, charm);
        AttributeModifier wanted = new AttributeModifier(id, amount, operation);
        if (wearing && !wanted.equals(instance.getModifier(id))) instance.addOrReplacePermanentModifier(wanted);
        else if (!wearing && instance.hasModifier(id)) instance.removeModifier(id);
    }

    @SubscribeEvent
    public static void onDamaged(LivingDamageEvent.Post event) {
        LivingEntity victim = event.getEntity();
        DamageSource source = event.getSource();
        if (victim.level().isClientSide() || source.is(DamageTypes.THORNS) || event.getNewDamage() <= 0) return;
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || source.getEntity() != attacker || attacker == victim) return;
        if (!Charms.isWearing(victim, ModItems.THORN_RING.get())) return;
        attacker.hurt(victim.damageSources().thorns(victim), Math.max(1.0F, event.getNewDamage() * THORNS_FRACTION));
    }
}
