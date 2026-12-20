package com.evandev.spicedcider.compat.controlify;

import com.evandev.spicedcider.SpicedCider;
import com.evandev.spicedcider.compat.clutternomore.ShapeWheel;
import dev.isxander.controlify.api.ControlifyApi;
import dev.isxander.controlify.api.bind.ControlifyBindApi;
import dev.isxander.controlify.bindings.BindContext;
import dev.isxander.controlify.api.entrypoint.ControlifyEntrypoint;
import dev.isxander.controlify.api.entrypoint.InitContext;
import dev.isxander.controlify.api.entrypoint.PreInitContext;
import dev.isxander.controlify.api.guide.Fact;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

public class ControlifyGuides implements ControlifyEntrypoint {
    private static final ResourceLocation GLOBE_ICON = ResourceLocation.fromNamespaceAndPath("supplementaries", "item/globe");
    private static final ResourceLocation BOOK_ICON = ResourceLocation.withDefaultNamespace("item/writable_book");

    @Override
    public void onControlifyPreInit(PreInitContext context) {
        ControlifyBindApi.get().registerBinding(builder -> builder
                .id(SpicedCider.MOD_ID, "open_advancements")
                .name(Component.translatable("key.advancements"))
                .category(Component.translatable("key.categories.misc"))
                .allowedContexts(BindContext.IN_GAME)
                .radialCandidate(ModList.get().isLoaded("supplementaries") ? GLOBE_ICON : BOOK_ICON)
                .keyEmulation(Minecraft.getInstance().options.keyAdvancements));
        boolean shapes = ModList.get().isLoaded("clutternomore");
        context.guideRegistries().inGame().registerFact(Fact.of(
                ResourceLocation.fromNamespaceAndPath(SpicedCider.MOD_ID, "can_change_shape"),
                ctx -> shapes && ShapeWheel.canChangeShape()));
    }

    @Override
    public void onControlifyInit(InitContext context) {
    }

    @Override
    public void onControllersDiscovered(ControlifyApi controlify) {
    }
}
