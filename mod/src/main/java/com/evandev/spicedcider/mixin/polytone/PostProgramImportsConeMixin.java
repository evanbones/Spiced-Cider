package com.evandev.spicedcider.mixin.polytone;

import com.evandev.spicedcider.client.handlantern.HandLanternCone;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.moulberry.mixinconstraints.annotations.IfModLoaded;
import net.mehvahdjukaar.polytone.content.shaders.post.PostProgramImports;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@IfModLoaded("polytone")
@Mixin(PostProgramImports.class)
public class PostProgramImportsConeMixin {

    @ModifyReturnValue(method = "applyImport", at = @At("RETURN"))
    private String spicedcider$addLanternCones(String source, boolean relative, String name) {
        return HandLanternCone.patchInclude(name, source);
    }
}
