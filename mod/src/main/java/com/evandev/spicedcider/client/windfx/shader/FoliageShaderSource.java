package com.evandev.spicedcider.client.windfx.shader;

import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class FoliageShaderSource {
    public static final String UNIFORMS_PATH = "/assets/spicedcider/shaders/include/windfx_uniforms.glsl";
    public static final String FUNCTIONS_PATH = "/assets/spicedcider/shaders/include/windfx.glsl";
    private static final String MAIN_SHADER = "blocks/block_layer_opaque.vsh";
    private static final String UNIFORM_ANCHOR = "uniform sampler2D u_LightTex;";
    private static final String MAIN_ANCHOR = "void main()";
    private static final String POSITION_ANCHOR = "vec3 position = _vert_position + ";
    private static final String[] COLOR_ANCHORS = {
            "v_Color = shine_apply_colored_light(position, v_Color, shineLightCoord);",
            "v_Color = _vert_color * texture(u_LightTex, shineLightCoord);",
            "v_Color = _vert_color * texture(u_LightTex, _vert_tex_light_coord);"
    };
    private static final String TRANSLATION = "vec3 translation = ";
    private static final String POSITION_BODY = "\n    vec3 wfxWorld = (position + u_WindFxCameraFrac.xyz) + u_WindFxCameraInt.xyz;"
            + "\n    vec2 wfxCell = windfx_blockCell(_vert_position, translation);"
            + "\n    WindfxOut wfxVertex = windfx_vertex(position, wfxWorld, _vert_position, _vert_color.a, ((_material_params >> 1u) & 3u) != 0u);"
            + "\n    position = wfxVertex.position;";
    private static final String COLOR_BODY = "\n    v_Color = windfx_markColour(v_Color, wfxVertex.mark, wfxCell);"
            + "\n    v_Color.rgb = windfx_gleam(v_Color.rgb, wfxVertex.glint);";
    private static String uniforms;
    private static String functions;
    private static volatile boolean lastPatched;

    public static boolean lastPatched() {
        return lastPatched;
    }

    public static String patchSodium(ResourceLocation name, String source) {
        if (source == null || !name.getNamespace().equals("sodium") || !name.getPath().endsWith(".vsh")) return source;
        boolean main = name.getPath().equals(MAIN_SHADER);
        if (!main && !(source.contains("_vert_init") && source.contains("_vert_position") && source.contains("_material_params"))) return source;
        if (main) lastPatched = false;
        if (!FoliageShader.sodiumPatchWanted()) return source;
        String patched;
        try {
            patched = patch(source);
        } catch (UncheckedIOException e) {
            patched = null;
        }
        if (patched == null) {
            if (main) FoliageShader.disableSodium("the terrain shader is missing an expected line");
            return source;
        }
        if (main) lastPatched = true;
        return patched;
    }

    public static String patch(String source) {
        int uniform = lineEnd(source, source.indexOf(UNIFORM_ANCHOR));
        int position = lineEnd(source, source.indexOf(POSITION_ANCHOR));
        int color = -1;
        for (String anchor : COLOR_ANCHORS) {
            int found = source.indexOf(anchor);
            if (found >= 0) {
                color = lineEnd(source, found);
                break;
            }
        }
        int main = source.indexOf(MAIN_ANCHOR);
        int translation = source.indexOf(TRANSLATION);
        if (translation < 0 || translation > position || uniform < 0 || position < 0 || color < 0 || main < 0 || !(uniform < main && main < position && position < color)) return null;
        return source.substring(0, uniform) + "\n" + uniforms() +
                source.substring(uniform, main) + functions() + "\n" +
                source.substring(main, position) + POSITION_BODY +
                source.substring(position, color) + COLOR_BODY +
                source.substring(color);
    }

    private static int lineEnd(String source, int index) {
        if (index < 0) return -1;
        int end = source.indexOf('\n', index);
        return end < 0 ? source.length() : end;
    }

    public static String uniforms() {
        if (uniforms == null) uniforms = read(UNIFORMS_PATH);
        return uniforms;
    }

    public static String functions() {
        if (functions == null) functions = read(FUNCTIONS_PATH);
        return functions;
    }

    private static String read(String path) {
        try (InputStream stream = FoliageShaderSource.class.getResourceAsStream(path)) {
            if (stream == null) throw new IOException("missing " + path);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
