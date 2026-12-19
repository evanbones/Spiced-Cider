package com.evandev.spicedcider.client.handlantern;

import net.minecraft.util.Mth;

import java.util.Locale;

public final class HandLanternCone {
    public static final int MAX_CONES = 8;
    public static final double RANGE = 30.0;
    public static final double SPREAD = 0.42;
    public static final double BASE_RADIUS = 1.3;
    public static final double SPILL_RIM = 0.25;
    public static final double SPILL_LEVEL = 0.75;
    public static final double HOTSPOT_START = 0.2;
    public static final double HOTSPOT_END = 0.65;
    public static final double END_FADE = 1.5;
    public static final double PEAK_LEVEL = 15.0;
    public static final double AURA_LEVEL = 15.0;
    public static final double AURA_RADIUS = 7.75;
    private static final double AURA_TINT_RADIUS = 15.0;

    private static final String BASE_SIGNATURE = "vec3 polyPointLight(vec3 pos)";
    private static final String RENAMED_SIGNATURE = "vec3 _ciderBasePointLight(vec3 pos)";

    private static final String VERTEX_DECLARATION = "out vec2 v_TexCoord;";
    private static final String VERTEX_BODY = "v_TexCoord = (";
    private static final String FRAGMENT_DECLARATION = "in vec2 v_TexCoord;";
    private static final String FRAGMENT_BODY = "color *= v_Color;";

    public static final String VERTEX_COUNT = "CiderVertexConeCount";
    public static final String PIXEL_COUNT = "CiderPixelConeCount";
    public static final String AURA_ONLY = "CiderVertexAuraOnly";

    public static volatile boolean pixelCone;
    public static volatile boolean terrainPatched;

    private static double smooth(double from, double to, double value) {
        double t = Mth.clamp((value - from) / (to - from), 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    public static double aura(double px, double py, double pz, double[] cone) {
        double vx = px - cone[0];
        double vy = py - cone[1];
        double vz = pz - cone[2];
        return Math.max(0.0, AURA_LEVEL * (1.0 - Math.sqrt(vx * vx + vy * vy + vz * vz) / AURA_RADIUS));
    }

    public static double light(double px, double py, double pz, double[] cone) {
        double vx = px - cone[0];
        double vy = py - cone[1];
        double vz = pz - cone[2];
        double length = cone[6];
        double along = vx * cone[3] + vy * cone[4] + vz * cone[5];
        if (along <= 0.0 || along >= length + END_FADE) return 0.0;
        double radius = BASE_RADIUS + along * SPREAD;
        double lateralSqr = vx * vx + vy * vy + vz * vz - along * along;
        if (lateralSqr >= radius * radius) return 0.0;
        double edge = 1.0 - Math.sqrt(Math.max(0.0, lateralSqr)) / radius;
        double shape = smooth(0.0, SPILL_RIM, edge) * (SPILL_LEVEL + (1.0 - SPILL_LEVEL) * smooth(HOTSPOT_START, HOTSPOT_END, edge));
        double t = along / RANGE;
        double fade = Mth.clamp((length + END_FADE - along) / END_FADE, 0.0, 1.0);
        return Math.max(0.0, PEAK_LEVEL * (1.0 - t * t) * shape * fade);
    }

    public static String patchInclude(String name, String source) {
        if (source == null || !name.contains("polytone_point_lights") || !source.contains(BASE_SIGNATURE)) return source;
        return source.replace(BASE_SIGNATURE, RENAMED_SIGNATURE) + coneFunction(VERTEX_COUNT, true) + """

                vec3 polyPointLight(vec3 pos) {
                    return max(_ciderBasePointLight(pos), ciderConeLight(pos));
                }
                """;
    }

    public static String patchTerrainVertex(String source) {
        if (source == null || !source.contains(VERTEX_DECLARATION) || !source.contains(VERTEX_BODY)) return source;
        return source
                .replace(VERTEX_DECLARATION, VERTEX_DECLARATION + "\nout vec3 v_CiderPos;\nout vec3 v_CiderTint;\nout float v_CiderSky;")
                .replace(VERTEX_BODY, "v_CiderPos = position;\n    v_CiderTint = _vert_color.rgb;\n    v_CiderSky = _vert_tex_light_coord.y;\n    " + VERTEX_BODY);
    }

    public static String patchTerrainFragment(String source) {
        if (source == null || !source.contains(FRAGMENT_DECLARATION) || !source.contains(FRAGMENT_BODY)) return source;
        terrainPatched = true;
        String sampler = source.contains("u_LightTex") ? "" : "\nuniform sampler2D u_LightTex;";
        return source
                .replace(FRAGMENT_DECLARATION, FRAGMENT_DECLARATION + "\nin vec3 v_CiderPos;\nin vec3 v_CiderTint;\nin float v_CiderSky;"
                        + sampler + coneFunction(PIXEL_COUNT, false))
                .replace(FRAGMENT_BODY, """
                        vec3 ciderBase = color.rgb * v_CiderTint;
                            color *= v_Color;
                            if (CiderPixelConeCount > 0) {
                                vec3 ciderCone = ciderConeLight(v_CiderPos);
                                float ciderLevel = max(ciderCone.r, max(ciderCone.g, ciderCone.b));
                                if (ciderLevel > 0.0) {
                                    vec3 ciderSky = texture(u_LightTex, vec2(0.5 / 16.0, v_CiderSky)).rgb;
                                    vec3 ciderLit = texture(u_LightTex, vec2((min(ciderLevel, 15.0) + 0.5) / 16.0, v_CiderSky)).rgb;
                                    vec3 ciderLight = ciderSky + max(ciderLit - ciderSky, 0.0) * (ciderCone / ciderLevel);
                                    color.rgb = max(color.rgb, ciderBase * ciderLight);
                                }
                            }""");
    }

    private static String coneFunction(String count, boolean vertex) {
        return String.format(Locale.ROOT, """

                uniform vec4 CiderConePos[%1$d];
                uniform vec4 CiderConeDir[%1$d];
                uniform vec4 CiderConeColor[%1$d];
                uniform int %11$s;%14$s

                vec3 ciderConeLight(vec3 pos) {
                    vec3 total = vec3(0.0);
                    for (int i = 0; i < %11$s; i++) {
                        vec3 v = pos - CiderConePos[i].xyz;
                        vec3 dir = CiderConeDir[i].xyz;
                        float len = CiderConePos[i].w;
                        total = max(total, CiderConeColor[i].rgb * max(%12$f * (1.0 - length(v) / %13$f), 0.0));%15$s
                        float along = dot(v, dir);
                        if (along <= 0.0 || along >= len + %6$f) continue;
                        float radius = %3$f + along * %2$f;
                        float lateral = length(v - dir * along);
                        if (lateral >= radius) continue;
                        float edge = 1.0 - lateral / radius;
                        float shape = smoothstep(0.0, %4$f, edge) * (%8$f + (1.0 - %8$f) * smoothstep(%9$f, %10$f, edge));
                        float t = along / %5$f;
                        float fade = clamp((len + %6$f - along) / %6$f, 0.0, 1.0);
                        float level = max(%7$f * (1.0 - t * t) * shape * fade, 0.0);
                        total = max(total, CiderConeColor[i].rgb * level);
                    }
                    return total;
                }
                """, MAX_CONES, SPREAD, BASE_RADIUS, SPILL_RIM, RANGE, END_FADE, PEAK_LEVEL,
                SPILL_LEVEL, HOTSPOT_START, HOTSPOT_END, count, AURA_LEVEL, AURA_TINT_RADIUS,
                vertex ? "\n                uniform int " + AURA_ONLY + ";" : "",
                vertex ? "\n                        if (" + AURA_ONLY + " != 0) continue;" : "");
    }
}
