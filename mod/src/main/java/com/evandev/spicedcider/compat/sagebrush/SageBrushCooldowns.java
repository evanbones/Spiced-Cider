package com.evandev.spicedcider.compat.sagebrush;

import com.teamabnormals.blueprint.common.world.storage.tracking.TrackedData;
import com.teamabnormals.blueprint.common.world.storage.tracking.TrackedDataManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

public final class SageBrushCooldowns {
    private static final ResourceLocation TIMER_ID = ResourceLocation.fromNamespaceAndPath("sage_brush", "resource_timer");
    private static TrackedData<Integer> timer;

    public static void register() {
        NeoForge.EVENT_BUS.addListener(SageBrushCooldowns::tick);
    }

    @SuppressWarnings("unchecked")
    private static void tick(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || entity.level().isClientSide()) return;
        if (timer == null) {
            timer = (TrackedData<Integer>) TrackedDataManager.INSTANCE.getTrackedData(TIMER_ID);
            if (timer == null) return;
        }
        int ticks = TrackedDataManager.INSTANCE.getValue(entity, timer);
        if (ticks > 0) TrackedDataManager.INSTANCE.setValue(entity, timer, ticks - 1);
    }
}
