package com.evandev.spicedcider.mixin.create;

import com.evandev.spicedcider.compat.create.BellSwing;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import com.simibubi.create.content.equipment.bell.AbstractBellBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

@IfModLoaded("create")
@Mixin(value = AbstractBellBlockEntity.class, remap = false)
public class BellSmoothRingMixin implements BellSwing {
    @Unique
    private static final String spicedcider$AGES_KEY = "SpicedCiderRingAges";
    @Unique
    private static final String spicedcider$SIGNS_KEY = "SpicedCiderRingSigns";
    @Unique
    private static final int spicedcider$MAX_RINGS = 8;
    @Unique
    private static final int spicedcider$RING_TICKS = 74;
    @Unique
    private static final float spicedcider$MAX_ANGLE = 0.9F;

    @Unique
    private int[] spicedcider$ages = new int[0];
    @Unique
    private byte[] spicedcider$signs = new byte[0];

    @Override
    public float spicedcider$swingAngle(float partialTicks, float fallback) {
        if (spicedcider$ages.length < 2) return fallback;
        float sum = 0.0F;
        for (int i = 0; i < spicedcider$ages.length; i++) {
            sum += spicedcider$signs[i] * spicedcider$angle(spicedcider$ages[i] + partialTicks);
        }
        return spicedcider$MAX_ANGLE * (float) Math.tanh(sum / spicedcider$MAX_ANGLE);
    }

    @WrapOperation(method = "ring", at = @At(value = "FIELD", target = "Lcom/simibubi/create/content/equipment/bell/AbstractBellBlockEntity;ringingTicks:I", opcode = Opcodes.PUTFIELD))
    private void spicedcider$addRing(AbstractBellBlockEntity bell, int ticks, Operation<Void> original, @Local(argsOnly = true) Direction direction) {
        Direction previous = bell.ringDirection;
        boolean swinging = bell.ringingTicks > 0 && spicedcider$ages.length > 0 && previous != null;
        if (!swinging || direction.getAxis() != previous.getAxis()) {
            spicedcider$ages = new int[0];
            spicedcider$signs = new byte[0];
        } else if (direction != previous) {
            for (int i = 0; i < spicedcider$signs.length; i++) spicedcider$signs[i] = (byte) -spicedcider$signs[i];
        }
        int keep = Math.min(spicedcider$ages.length, spicedcider$MAX_RINGS - 1);
        int from = spicedcider$ages.length - keep;
        int[] ages = Arrays.copyOf(Arrays.copyOfRange(spicedcider$ages, from, spicedcider$ages.length), keep + 1);
        byte[] signs = Arrays.copyOf(Arrays.copyOfRange(spicedcider$signs, from, spicedcider$signs.length), keep + 1);
        ages[keep] = 0;
        signs[keep] = 1;
        spicedcider$ages = ages;
        spicedcider$signs = signs;
        original.call(bell, ticks);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void spicedcider$ageRings(CallbackInfo ci) {
        if (spicedcider$ages.length == 0) return;
        if (!((AbstractBellBlockEntity) (Object) this).isRinging) {
            spicedcider$ages = new int[0];
            spicedcider$signs = new byte[0];
            return;
        }
        int live = 0;
        for (int i = 0; i < spicedcider$ages.length; i++) {
            if (++spicedcider$ages[i] < spicedcider$RING_TICKS) {
                spicedcider$ages[live] = spicedcider$ages[i];
                spicedcider$signs[live] = spicedcider$signs[i];
                live++;
            }
        }
        if (live < spicedcider$ages.length) {
            spicedcider$ages = Arrays.copyOf(spicedcider$ages, live);
            spicedcider$signs = Arrays.copyOf(spicedcider$signs, live);
        }
    }

    @Inject(method = "write", at = @At("TAIL"))
    private void spicedcider$writeRings(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (!clientPacket) return;
        tag.putIntArray(spicedcider$AGES_KEY, spicedcider$ages);
        tag.putByteArray(spicedcider$SIGNS_KEY, spicedcider$signs);
    }

    @Inject(method = "read", at = @At("HEAD"))
    private void spicedcider$readRings(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket, CallbackInfo ci) {
        if (!clientPacket) return;
        int[] ages = tag.getIntArray(spicedcider$AGES_KEY);
        byte[] signs = tag.getByteArray(spicedcider$SIGNS_KEY);
        if (ages.length != signs.length) ages = new int[0];
        spicedcider$ages = ages;
        spicedcider$signs = ages.length == 0 ? new byte[0] : signs;
    }

    @Unique
    private static float spicedcider$angle(float ticks) {
        float x = ticks / 1.5F;
        return 1.2F * Mth.sin(x / Mth.PI) / (2.5F + x / 3.0F);
    }
}
