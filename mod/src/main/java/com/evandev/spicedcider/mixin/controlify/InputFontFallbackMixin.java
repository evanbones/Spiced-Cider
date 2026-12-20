package com.evandev.spicedcider.mixin.controlify;

import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import dev.isxander.controlify.font.InputFontMapper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@IfModLoaded("controlify")
@Mixin(value = InputFontMapper.class, remap = false)
public abstract class InputFontFallbackMixin {

    @Shadow
    private InputFontMapper.FontMap defaultFontMap;

    @Shadow
    public abstract InputFontMapper.FontMap getMappings(ResourceLocation namespace);

    @Inject(method = "getComponentFromInputs", at = @At("HEAD"), cancellable = true)
    private void spicedcider$fallbackFont(ResourceLocation namespace, List<ResourceLocation> inputs, CallbackInfoReturnable<Component> cir) {
        if (inputs.isEmpty() || defaultFontMap == null) return;
        InputFontMapper.FontMap fontMap = getMappings(namespace);
        MutableComponent component = Component.empty();
        for (int i = 0; i < inputs.size(); i++) {
            InputFontMapper.FontMap source = fontMap;
            Character ch = fontMap.inputToChar().get(inputs.get(i));
            if (ch == null) {
                ch = defaultFontMap.inputToChar().get(inputs.get(i));
                if (ch != null) source = defaultFontMap;
                else ch = fontMap.unknown();
            }
            component.append(spicedcider$glyph((i > 0 ? "+" : "") + ch, source));
        }
        cir.setReturnValue(component);
    }

    @Unique
    private static Component spicedcider$glyph(String text, InputFontMapper.FontMap fontMap) {
        ResourceLocation font = fontMap.namespace().withPrefix("controller/");
        return Component.literal(text).withStyle(style -> style.withFont(font).withColor(0xFFFFFF));
    }
}
