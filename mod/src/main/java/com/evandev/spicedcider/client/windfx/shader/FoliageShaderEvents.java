package com.evandev.spicedcider.client.windfx.shader;

import com.evandev.spicedcider.client.windfx.WindFx;
import com.evandev.spicedcider.client.windfx.interact.FoliageForces;
import com.evandev.spicedcider.client.windfx.interact.FoliageImpulses;
import com.evandev.spicedcider.client.windfx.interact.InteractClock;
import com.evandev.spicedcider.client.windfx.interact.Interactors;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class FoliageShaderEvents {

    public static void register(IEventBus modBus) {
        modBus.addListener(FoliageShaderEvents::onRegisterShaders);
        NeoForge.EVENT_BUS.addListener(FoliageShaderEvents::onClientTick);
        NeoForge.EVENT_BUS.addListener(FoliageShaderEvents::onFrameStart);
        NeoForge.EVENT_BUS.addListener(FoliageShaderEvents::onRenderStage);
        WindFx.onReset(FoliageShaderEvents::reset);
    }

    private static void onRegisterShaders(RegisterShadersEvent event) {
        VanillaFoliageShader.register(event);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        FoliageShader.tick();
        InteractClock.poll();
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null) FoliageForces.tick(minecraft.level, minecraft.player);
        FoliageImpulses.tick();
    }

    private static void onFrameStart(RenderFrameEvent.Pre event) {
        Interactors.onFrameStart();
    }

    private static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) Interactors.requestUpdate();
    }

    private static void reset() {
        Interactors.clear();
        FoliageForces.clear();
        FoliageImpulses.release();
        VanillaFoliageShader.resetLocations();
    }
}
