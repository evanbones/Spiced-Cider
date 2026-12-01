package com.evandev.spicedcider.mixin.horseman;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Field;

@IfModLoaded("horseman")
@Mixin(AbstractHorse.class)
public class HorseHitchedSaveMixin {
    @Unique
    private static final String SPICEDCIDER$HITCHED_KEY = "HorsemanHitched";
    @Unique
    private static Field spicedcider$hitched;
    @Unique
    private static boolean spicedcider$missing;

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void spicedcider$keepHitchedWhileLeashPending(CompoundTag tag, CallbackInfo ci) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (tag.getBoolean(SPICEDCIDER$HITCHED_KEY) || horse.getLeashData() == null) return;
        Field field = spicedcider$field();
        if (field == null) return;
        try {
            if (field.getBoolean(horse)) tag.putBoolean(SPICEDCIDER$HITCHED_KEY, true);
        } catch (IllegalAccessException ignored) {
        }
    }

    @Unique
    private static Field spicedcider$field() {
        if (spicedcider$hitched != null || spicedcider$missing) return spicedcider$hitched;
        try {
            Field field = AbstractHorse.class.getDeclaredField("horseman$isHitched");
            field.setAccessible(true);
            spicedcider$hitched = field;
        } catch (NoSuchFieldException | RuntimeException e) {
            spicedcider$missing = true;
        }
        return spicedcider$hitched;
    }
}
