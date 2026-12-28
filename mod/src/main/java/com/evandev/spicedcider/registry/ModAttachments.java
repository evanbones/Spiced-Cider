package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.camp.CampSpawn;
import com.evandev.spicedcider.content.casting.BasinCastState;
import com.evandev.spicedcider.content.food.hunger.HungerData;
import com.evandev.spicedcider.content.roe.FishBreeding;
import com.evandev.spicedcider.content.stuckarrows.StuckArrowSlots;
import com.evandev.spicedcider.content.worm.WormHunt;
import com.evandev.spicedcider.entities.balloon.BalloonTethers;
import com.evandev.spicedcider.entities.vehicle.VehicleHitch;
import com.mojang.serialization.Codec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public class ModAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, SpicedCider.MOD_ID);

    public static final Supplier<AttachmentType<CampSpawn>> CAMP_SPAWN = ATTACHMENT_TYPES.register(
            "camp_spawn",
            () -> AttachmentType.builder(() -> CampSpawn.NONE)
                    .serialize(CampSpawn.CODEC)
                    .copyOnDeath()
                    .build()
    );

    public static final Supplier<AttachmentType<VehicleHitch>> VEHICLE_HITCH = ATTACHMENT_TYPES.register(
            "vehicle_hitch",
            () -> AttachmentType.builder(VehicleHitch::new).build()
    );

    public static final Supplier<AttachmentType<Integer>> GOOSE_EGG_TIME = ATTACHMENT_TYPES.register(
            "goose_egg_time",
            () -> AttachmentType.builder(() -> -1)
                    .serialize(Codec.INT)
                    .build()
    );

    public static final Supplier<AttachmentType<Boolean>> WEB_SHOOTING = ATTACHMENT_TYPES.register(
            "web_shooting",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .build()
    );

    public static final Supplier<AttachmentType<String>> KEY_LOCK = ATTACHMENT_TYPES.register(
            "key_lock",
            () -> AttachmentType.builder(() -> "")
                    .serialize(Codec.STRING, password -> !password.isEmpty())
                    .build()
    );

    public static final Supplier<AttachmentType<BasinCastState>> BASIN_CAST = ATTACHMENT_TYPES.register(
            "basin_cast",
            () -> AttachmentType.builder(() -> BasinCastState.EMPTY)
                    .serialize(BasinCastState.CODEC, state -> !state.isEmpty())
                    .build()
    );

    public static final Supplier<AttachmentType<FishBreeding>> FISH_BREEDING = ATTACHMENT_TYPES.register(
            "fish_breeding",
            () -> AttachmentType.builder(FishBreeding::new)
                    .serialize(FishBreeding.CODEC, data -> !data.isDefault())
                    .build()
    );

    public static final Supplier<AttachmentType<WormHunt>> WORM_HUNT = ATTACHMENT_TYPES.register(
            "worm_hunt",
            () -> AttachmentType.builder(WormHunt::new)
                    .serialize(WormHunt.CODEC, hunt -> !hunt.isIdle())
                    .build()
    );

    public static final Supplier<AttachmentType<FluidStack>> JAR_PARTIAL = ATTACHMENT_TYPES.register(
            "jar_partial",
            () -> AttachmentType.builder(() -> FluidStack.EMPTY)
                    .serialize(FluidStack.OPTIONAL_CODEC, stack -> !stack.isEmpty())
                    .build()
    );

    public static final Supplier<AttachmentType<HungerData>> HUNGER = ATTACHMENT_TYPES.register(
            "hunger",
            () -> AttachmentType.builder(HungerData::new)
                    .serialize(HungerData.CODEC)
                    .build()
    );

    public static final Supplier<AttachmentType<Boolean>> NO_KNOCKBACK = ATTACHMENT_TYPES.register(
            "no_knockback",
            () -> AttachmentType.builder(() -> false).build()
    );

    public static final Supplier<AttachmentType<BalloonTethers>> BALLOONS = ATTACHMENT_TYPES.register(
            "balloons",
            () -> AttachmentType.builder(BalloonTethers::new)
                    .serialize(BalloonTethers.SERIALIZER)
                    .build()
    );

    public static final Supplier<AttachmentType<StuckArrowSlots>> STUCK_ARROWS = ATTACHMENT_TYPES.register(
            "stuck_arrows",
            () -> AttachmentType.builder(() -> new StuckArrowSlots())
                    .serialize(StuckArrowSlots.CODEC, slots -> !slots.isEmpty())
                    .build()
    );

    public static final Supplier<AttachmentType<Boolean>> CRUDE_ARROW = ATTACHMENT_TYPES.register(
            "crude_arrow",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL)
                    .build()
    );

    public static final Supplier<AttachmentType<Boolean>> PLAYER_PLACED_POT = ATTACHMENT_TYPES.register(
            "player_placed_pot",
            () -> AttachmentType.builder(() -> false)
                    .serialize(Codec.BOOL, placed -> placed)
                    .build()
    );

    public static final Supplier<AttachmentType<Integer>> SLIME_SPLAT_COLOR = ATTACHMENT_TYPES.register(
            "slime_splat_color",
            () -> AttachmentType.builder(() -> 0)
                    .serialize(Codec.INT, color -> color != 0)
                    .sync(ByteBufCodecs.INT)
                    .build()
    );

    public static final Supplier<AttachmentType<ItemStack>> SHEATHED_BOW = ATTACHMENT_TYPES.register(
            "sheathed_bow",
            () -> AttachmentType.builder(() -> ItemStack.EMPTY)
                    .serialize(ItemStack.OPTIONAL_CODEC, stack -> !stack.isEmpty())
                    .build()
    );
}
