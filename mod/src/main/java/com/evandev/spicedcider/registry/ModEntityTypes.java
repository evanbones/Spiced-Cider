package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.nomansland.Geese;
import com.evandev.spicedcider.content.entity.MeteorEntity;
import com.evandev.spicedcider.content.item.musket.MusketBallEntity;
import com.evandev.spicedcider.entities.pathfinder.PathfinderEntity;
import com.evandev.spicedcider.entities.projectiles.CobwebProjectileEntity;
import com.evandev.spicedcider.compat.tide.TideCompat;
import com.evandev.spicedcider.entities.balloon.BalloonEntity;
import com.evandev.spicedcider.entities.dungeonsmobs.Wildfire;
import com.evandev.spicedcider.entities.dungeonsmobs.Wraith;
import com.evandev.spicedcider.entities.dungeonsmobs.WraithFireball;
import com.evandev.spicedcider.entities.leadweight.LeadWeightEntity;
import com.evandev.spicedcider.entities.panning.PanningSpot;
import com.evandev.spicedcider.entities.lumberjackdwarf.LumberjackDwarf;
import com.evandev.spicedcider.entities.projectiles.GrapplingHookEntity;
import com.evandev.spicedcider.entities.projectiles.ThrownGooseEgg;
import com.evandev.spicedcider.entities.sputter.SputterEntity;
import com.evandev.spicedcider.entities.strawgolem.StrawGolem;
import com.evandev.spicedcider.entities.vehicle.HitchedVehicle;
import com.evandev.spicedcider.entities.vehicle.VehicleKind;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class ModEntityTypes {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, SpicedCider.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SpicedCider.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<CobwebProjectileEntity>> COBWEB_PROJECTILE = registerEntityWithoutEgg("cobweb_projectile", () ->
            EntityType.Builder.<CobwebProjectileEntity>of(CobwebProjectileEntity::new, MobCategory.MISC)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "cobweb_projectile").toString())
    );

    public static final DeferredHolder<EntityType<?>, EntityType<ThrownGooseEgg>> GOOSE_EGG = Geese.EGGS
            ? registerEntityWithoutEgg("goose_egg", () ->
            EntityType.Builder.<ThrownGooseEgg>of(ThrownGooseEgg::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "goose_egg").toString())) : null;

    public static final DeferredHolder<EntityType<?>, EntityType<BalloonEntity>> BALLOON = registerEntityWithoutEgg("balloon", () ->
            EntityType.Builder.<BalloonEntity>of(BalloonEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.625F)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .updateInterval(3)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "balloon").toString())
    );

    public static final DeferredHolder<EntityType<?>, EntityType<SputterEntity>> SPUTTER = registerEntity("sputter", () ->
            EntityType.Builder.<SputterEntity>of(SputterEntity::new, MobCategory.MISC)
                    .sized(0.75F, 0.9375F)
                    .eyeHeight(0.609375F)
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "sputter").toString()),
            0x8C6239, 0xE38A1D
    );

    public static final DeferredHolder<EntityType<?>, EntityType<PathfinderEntity>> PATHFINDER = registerEntity("pathfinder", () ->
            EntityType.Builder.<PathfinderEntity>of(PathfinderEntity::new, MobCategory.MISC)
                    .sized(0.6F, 2.1F)
                    .eyeHeight(1.75F)
                    .clientTrackingRange(10)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "pathfinder").toString()),
            0x2E3A4F, 0xE8C26A
    );

    public static final DeferredHolder<EntityType<?>, EntityType<StrawGolem>> STRAW_GOLEM = registerEntity("straw_golem", () ->
            EntityType.Builder.<StrawGolem>of(StrawGolem::new, MobCategory.MISC)
                    .sized(0.6F, 0.9F)
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "straw_golem").toString()),
            0xC9A93A, 0xA4512B
    );

    public static final DeferredHolder<EntityType<?>, EntityType<LumberjackDwarf>> LUMBERJACK_DWARF = registerEntity("lumberjack_dwarf", () ->
            EntityType.Builder.<LumberjackDwarf>of(LumberjackDwarf::new, MobCategory.MISC)
                    .sized(0.9F, 2.0F)
                    .eyeHeight(1.55F)
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "lumberjack_dwarf").toString()),
            0x3E2C1F, 0xA6D83A
    );

    public static final DeferredHolder<EntityType<?>, EntityType<MusketBallEntity>> MUSKET_BALL = registerEntityWithoutEgg("musket_ball", () ->
            EntityType.Builder.<MusketBallEntity>of(MusketBallEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(64)
                    .updateInterval(20)
                    .setShouldReceiveVelocityUpdates(false)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "musket_ball").toString())
    );

    public static final DeferredHolder<EntityType<?>, EntityType<MeteorEntity>> METEOR = registerEntityWithoutEgg("meteor", () ->
            EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F)
                    .fireImmune()
                    .clientTrackingRange(16)
                    .updateInterval(1)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "meteor").toString())
    );

    public static final DeferredHolder<EntityType<?>, EntityType<LeadWeightEntity>> LEAD_WEIGHT = registerEntityWithoutEgg("lead_weight", () ->
            EntityType.Builder.<LeadWeightEntity>of(LeadWeightEntity::new, MobCategory.MISC)
                    .sized(0.98F, 0.98F)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "lead_weight").toString())
    );

    public static final DeferredHolder<EntityType<?>, EntityType<Wraith>> WRAITH = registerEntity("wraith", () ->
            EntityType.Builder.<Wraith>of(Wraith::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.99F)
                    .clientTrackingRange(8)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wraith").toString()),
            0x0A2C40, 0x82D8F8
    );

    public static final DeferredHolder<EntityType<?>, EntityType<WraithFireball>> WRAITH_FIREBALL = registerEntityWithoutEgg("wraith_fireball", () ->
            EntityType.Builder.<WraithFireball>of(WraithFireball::new, MobCategory.MISC)
                    .sized(0.3125F, 0.3125F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wraith_fireball").toString())
    );

    public static final DeferredHolder<EntityType<?>, EntityType<Wildfire>> WILDFIRE = registerEntity("wildfire", () ->
            EntityType.Builder.<Wildfire>of(Wildfire::new, MobCategory.MONSTER)
                    .fireImmune()
                    .sized(0.9F, 2.25F)
                    .clientTrackingRange(10)
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "wildfire").toString()),
            0x8B3401, 0xFFD528
    );

    public static final DeferredHolder<EntityType<?>, EntityType<HitchedVehicle>> CART = registerVehicle(VehicleKind.CART, 1.8F, 1.3F);
    public static final DeferredHolder<EntityType<?>, EntityType<HitchedVehicle>> WAGON = registerVehicle(VehicleKind.WAGON, 1.8F, 2.6F);
    public static final DeferredHolder<EntityType<?>, EntityType<HitchedVehicle>> PLOW = registerVehicle(VehicleKind.PLOW, 1.6F, 1.2F);

    public static EntityType<HitchedVehicle> vehicle(VehicleKind kind) {
        return switch (kind) {
            case CART -> CART.get();
            case WAGON -> WAGON.get();
            case PLOW -> PLOW.get();
        };
    }

    private static DeferredHolder<EntityType<?>, EntityType<HitchedVehicle>> registerVehicle(VehicleKind kind, float width, float height) {
        return registerEntityWithoutEgg(kind.id, () ->
                EntityType.Builder.<HitchedVehicle>of((type, level) -> new HitchedVehicle(type, level, kind), MobCategory.MISC)
                        .sized(width, height)
                        .clientTrackingRange(10)
                        .updateInterval(3)
                        .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, kind.id).toString()));
    }

    @Nullable
    public static final DeferredHolder<EntityType<?>, EntityType<GrapplingHookEntity>> GRAPPLING_HOOK = TideCompat.isLoaded()
            ? registerEntityWithoutEgg("grappling_hook", () ->
            EntityType.Builder.<GrapplingHookEntity>of(GrapplingHookEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(5)
                    .noSave()
                    .noSummon()
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "grappling_hook").toString())
    )
            : null;

    private static <T extends Mob> DeferredHolder<EntityType<?>, EntityType<T>> registerEntity(String key, Supplier<EntityType<T>> sup, int primaryColor, int secondaryColor) {
        DeferredHolder<EntityType<?>, EntityType<T>> entityType = ENTITY_TYPES.register(key, sup);

        ITEMS.register(key + "_spawn_egg", () -> new DeferredSpawnEggItem(entityType, primaryColor, secondaryColor, new Item.Properties()));

        return entityType;
    }

    public static final DeferredHolder<EntityType<?>, EntityType<PanningSpot>> PANNING_SPOT = registerEntityWithoutEgg("panning_spot", () ->
            EntityType.Builder.<PanningSpot>of(PanningSpot::new, MobCategory.MISC)
                    .sized(1.0F, 0.1F)
                    .clientTrackingRange(4)
                    .updateInterval(20)
                    .fireImmune()
                    .build(ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "panning_spot").toString())
    );

    private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> registerEntityWithoutEgg(String key, Supplier<EntityType<T>> sup) {
        return ENTITY_TYPES.register(key, sup);
    }
}