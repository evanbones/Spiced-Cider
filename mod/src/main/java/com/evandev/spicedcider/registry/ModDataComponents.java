package com.evandev.spicedcider.registry;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.content.drawer.DrawerContents;
import com.evandev.spicedcider.content.item.PocketJukeboxContents;
import com.evandev.spicedcider.content.item.RuinedPageItem;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SpicedCider.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MAP_HEIGHT = DATA_COMPONENTS.registerComponentType(
            "map_height",
            builder -> builder.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> MAP_STRUCTURE = DATA_COMPONENTS.registerComponentType(
            "map_structure",
            builder -> builder.persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> FLUID_CONTENTS = DATA_COMPONENTS.registerComponentType(
            "fluid_contents",
            builder -> builder.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Item>> MUSKET_AMMO = DATA_COMPONENTS.registerComponentType(
            "musket_ammo",
            builder -> builder.persistent(BuiltInRegistries.ITEM.byNameCodec()).networkSynchronized(ByteBufCodecs.registry(Registries.ITEM))
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Byte>> MUSKET_LOADING_STAGE = DATA_COMPONENTS.registerComponentType(
            "musket_loading_stage",
            builder -> builder.persistent(Codec.BYTE).networkSynchronized(ByteBufCodecs.BYTE)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> FORK_NOTE = DATA_COMPONENTS.registerComponentType(
            "fork_note",
            builder -> builder.persistent(Codec.intRange(0, 24)).networkSynchronized(ByteBufCodecs.VAR_INT)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PocketJukeboxContents>> POCKET_JUKEBOX = DATA_COMPONENTS.registerComponentType(
            "pocket_jukebox",
            builder -> builder.persistent(PocketJukeboxContents.CODEC).networkSynchronized(PocketJukeboxContents.STREAM_CODEC).cacheEncoding()
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RUINED_PAGE = DATA_COMPONENTS.registerComponentType(
            "ruined_page",
            builder -> builder.persistent(Codec.intRange(1, RuinedPageItem.PAGES)).networkSynchronized(ByteBufCodecs.VAR_INT)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<DrawerContents>> DRAWER_CONTENTS = DATA_COMPONENTS.registerComponentType(
            "drawer_contents",
            builder -> builder.persistent(DrawerContents.CODEC).networkSynchronized(DrawerContents.STREAM_CODEC).cacheEncoding()
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> SHARPENED = DATA_COMPONENTS.registerComponentType(
            "sharpened",
            builder -> builder.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Unit>> FORK_CONDUCTING = DATA_COMPONENTS.registerComponentType(
            "fork_conducting",
            builder -> builder.persistent(Unit.CODEC).networkSynchronized(StreamCodec.unit(Unit.INSTANCE))
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> RUNE_COLOR = DATA_COMPONENTS.registerComponentType(
            "rune_color",
            builder -> builder.persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> LIT = DATA_COMPONENTS.registerComponentType(
            "lit",
            builder -> builder.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL)
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> PLOW_TOOL = DATA_COMPONENTS.registerComponentType(
            "plow_tool",
            builder -> builder.persistent(ItemContainerContents.CODEC).networkSynchronized(ItemContainerContents.STREAM_CODEC).cacheEncoding()
    );

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> COOKIE_SHAPE = DATA_COMPONENTS.registerComponentType(
            "cookie_shape",
            builder -> builder.persistent(Codec.intRange(0, 3)).networkSynchronized(ByteBufCodecs.VAR_INT)
    );
}
