package com.evandev.spicedcider.client.windfx.shader;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL20C;

public final class VanillaFoliageShader {
    public static final ResourceLocation CUTOUT = ResourceLocation.fromNamespaceAndPath("spicedcider", "windfx_cutout");
    public static final ResourceLocation CUTOUT_MIPPED = ResourceLocation.fromNamespaceAndPath("spicedcider", "windfx_cutout_mipped");
    private static ShaderInstance cutout;
    private static ShaderInstance mipped;
    private static final Int2ObjectOpenHashMap<int[]> LOCATIONS = new Int2ObjectOpenHashMap<>();

    public static void register(RegisterShadersEvent event) {
        if (FoliageShader.SODIUM) return;
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), CUTOUT, DefaultVertexFormat.BLOCK), loaded -> {
                cutout = loaded;
                LOCATIONS.clear();
            });
            event.registerShader(new ShaderInstance(event.getResourceProvider(), CUTOUT_MIPPED, DefaultVertexFormat.BLOCK), loaded -> {
                mipped = loaded;
                LOCATIONS.clear();
            });
        } catch (Exception e) {
            cutout = null;
            mipped = null;
            FoliageShader.disableVanilla("the shader failed to load", e);
        }
    }

    @Nullable
    public static ShaderInstance replace(@Nullable ShaderInstance original, boolean mips) {
        ShaderInstance shader = mips ? mipped : cutout;
        if (shader == null || !FoliageShader.vanillaActive()) return original;
        FoliageUniforms.update();
        return shader;
    }

    public static void resetLocations() {
        LOCATIONS.clear();
    }

    public static void afterApply(ShaderInstance applied) {
        if (applied == null || (applied != cutout && applied != mipped)) return;
        int id = applied.getId();
        int[] locations = LOCATIONS.get(id);
        if (locations == null) {
            String[] names = {FoliageUniforms.TIME, FoliageUniforms.WIND, FoliageUniforms.WEATHER, FoliageUniforms.SWAY,
                    FoliageUniforms.CAMERA_INT, FoliageUniforms.CAMERA_FRAC, FoliageUniforms.INTERACTORS};
            locations = new int[names.length];
            for (int i = 0; i < names.length; i++) {
                locations[i] = GL20C.glGetUniformLocation(id, names[i]);
                if (locations[i] < 0) {
                    cutout = null;
                    mipped = null;
                    FoliageShader.disableVanilla("the shader has no wind uniforms", null);
                    return;
                }
            }
            LOCATIONS.put(id, locations);
        }
        GL20C.glUniform4fv(locations[0], FoliageUniforms.time);
        GL20C.glUniform4fv(locations[1], FoliageUniforms.wind);
        GL20C.glUniform4fv(locations[2], FoliageUniforms.weather);
        GL20C.glUniform4fv(locations[3], FoliageUniforms.sway);
        GL20C.glUniform4fv(locations[4], FoliageUniforms.cameraInt);
        GL20C.glUniform4fv(locations[5], FoliageUniforms.cameraFrac);
        GL20C.glUniform4fv(locations[6], FoliageUniforms.interactors);
    }
}
