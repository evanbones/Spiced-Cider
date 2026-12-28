package com.evandev.spicedcider.mixin.vanillabackport;

import com.blackgear.vanillabackport.client.level.model.entity.CopperGolemModel;
import com.evandev.spicedcider.config.SpicedCiderConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@IfModLoaded("vanillabackport")
@Mixin(CopperGolemModel.class)
public class CopperGolemDropSpinMixin {

    @Unique
    private static final float spicedcider$SPIN_START = 2.5F;
    @Unique
    private static final float spicedcider$SPIN_END = 2.9F;
    @Unique
    private static AnimationDefinition spicedcider$dropWithoutSpin;

    @WrapOperation(method = "setupAnim(Lcom/blackgear/vanillabackport/common/level/entities/mob/animal/golem/copper_golem/CopperGolem;FFFFF)V", at = @At(value = "FIELD", target = "Lcom/blackgear/vanillabackport/client/level/animation/CopperGolemAnimation;COPPER_GOLEM_CHEST_INTERACTION_ITEM_DROP:Lnet/minecraft/client/animation/AnimationDefinition;", opcode = Opcodes.GETSTATIC))
    private AnimationDefinition spicedcider$lowerArmWithoutSpin(Operation<AnimationDefinition> original) {
        if (!SpicedCiderConfig.clientOr(SpicedCiderConfig.CLIENT.copperGolemNoSpin, false)) return original.call();
        if (spicedcider$dropWithoutSpin == null) spicedcider$dropWithoutSpin = spicedcider$removeSpin(original.call());
        return spicedcider$dropWithoutSpin;
    }

    @Unique
    private static AnimationDefinition spicedcider$removeSpin(AnimationDefinition animation) {
        Map<String, List<AnimationChannel>> bones = new HashMap<>(animation.boneAnimations());
        bones.computeIfPresent("right_arm", (bone, channels) -> channels.stream().map(channel -> {
            if (channel.target() != AnimationChannel.Targets.ROTATION) return channel;
            List<Keyframe> keyframes = new ArrayList<>(Arrays.asList(channel.keyframes()));
            keyframes.removeIf(keyframe -> keyframe.timestamp() > spicedcider$SPIN_START && keyframe.timestamp() < spicedcider$SPIN_END);
            int next = 0;
            while (next < keyframes.size() && keyframes.get(next).timestamp() < spicedcider$SPIN_START) next++;
            keyframes.add(next, new Keyframe(2.7F, KeyframeAnimations.degreeVec(-50.0F, 8.0F, 7.0F), AnimationChannel.Interpolations.LINEAR));
            return new AnimationChannel(channel.target(), keyframes.toArray(Keyframe[]::new));
        }).toList());
        return new AnimationDefinition(animation.lengthInSeconds(), animation.looping(), bones);
    }
}
