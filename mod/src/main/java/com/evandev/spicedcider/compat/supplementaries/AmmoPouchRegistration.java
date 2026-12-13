package com.evandev.spicedcider.compat.supplementaries;

import com.evandev.spicedcider.SpicedCider;
import io.netty.buffer.ByteBuf;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AmmoPouchRegistration {
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, SpicedCider.MOD_ID);
    private static final DeferredRegister<StreamCodec<ByteBuf, SlotReference>> SLOT_REFERENCES = DeferredRegister.create(SlotReference.TYPE_REGISTRY_KEY, SpicedCider.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AmmoPouchContent>> CONTENT = COMPONENTS.registerComponentType(
            "ammo_pouch_content",
            builder -> builder.persistent(AmmoPouchContent.CODEC).networkSynchronized(AmmoPouchContent.STREAM_CODEC).cacheEncoding());

    static {
        SLOT_REFERENCES.register("curio", AmmoPouchRegistration::curioCodec);
    }

    public static void register(IEventBus modEventBus) {
        COMPONENTS.register(modEventBus);
        SLOT_REFERENCES.register(modEventBus);
    }

    @SuppressWarnings("unchecked")
    private static StreamCodec<ByteBuf, SlotReference> curioCodec() {
        return (StreamCodec<ByteBuf, SlotReference>) (StreamCodec<?, ?>) CurioSlotReference.CODEC;
    }

    public static Item createItem() {
        return new AmmoPouchItem(new Item.Properties().stacksTo(1).component(CONTENT.get(), AmmoPouchContent.empty(AmmoPouchItem.SLOTS)));
    }
}
