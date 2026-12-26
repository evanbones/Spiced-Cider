package com.evandev.spicedcider.compat.create.client;

import com.evandev.spicedcider.compat.create.CreateMultiblocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class CreateMultiblocksClient {
    public static void register(IEventBus modBus) {
        modBus.addListener((RegisterMenuScreensEvent event) -> {
            if (CreateMultiblocks.OVEN_MENU != null) event.register(CreateMultiblocks.OVEN_MENU.get(), BrickOvenScreen::new);
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            if (CreateMultiblocks.OVEN_ENTITY != null) event.registerBlockEntityRenderer(CreateMultiblocks.OVEN_ENTITY.get(), BrickOvenRenderer::new);
        });
    }
}
