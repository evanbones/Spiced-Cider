package com.evandev.spicedcider.compat.voxy;

import org.lwjgl.opengl.GL20C;

public final class EdgeFogShaders {
    public static final String TERRAIN_UNIFORM = "u_SpicedCiderEdgeFog";
    public static final String TERRAIN_GROUND_UNIFORM = "u_SpicedCiderGroundFog";
    private static final int LOD_LOCATION = 21;
    private static final int LOD_GROUND_LOCATION = 24;

    private static String groundFogFunction(String name, String uniform) {
        return """
                float %1$s(vec3 position, float distance) {
                    if (%2$s.z <= 0.0) return distance;
                    float spicedciderFalloff = %2$s.y;
                    float spicedciderFrom = %2$s.x;
                    float spicedciderTo = %2$s.x + position.y;
                    float spicedciderLow = spicedciderFrom < 0.0 ? spicedciderFrom - spicedciderFalloff : -spicedciderFalloff * exp(-spicedciderFrom / spicedciderFalloff);
                    float spicedciderHigh = spicedciderTo < 0.0 ? spicedciderTo - spicedciderFalloff : -spicedciderFalloff * exp(-spicedciderTo / spicedciderFalloff);
                    float spicedciderDensity = abs(position.y) > 0.01 ? (spicedciderHigh - spicedciderLow) / position.y : exp(-max(spicedciderFrom, 0.0) / spicedciderFalloff);
                    return max(distance, min(distance + %2$s.z * length(position) * spicedciderDensity, %2$s.w));
                }""".formatted(name, uniform);
    }

    private static final String TERRAIN_DECLARATION = "uniform int u_FogShape;";
    private static final String TERRAIN_DISTANCE = "v_FragDistance = getFragDistance(u_FogShape, position);";
    private static final String TERRAIN_STRETCH = """
            v_FragDistance = getFragDistance(u_FogShape, position);
                vec2 spicedciderEdgeAxes = position.xz * position.xz / max(dot(position.xz, position.xz), 0.0001);
                v_FragDistance *= 1.0 + (position.x > 0.0 ? u_SpicedCiderEdgeFog.x : u_SpicedCiderEdgeFog.y) * spicedciderEdgeAxes.x
                        + (position.z > 0.0 ? u_SpicedCiderEdgeFog.z : u_SpicedCiderEdgeFog.w) * spicedciderEdgeAxes.y;
                v_FragDistance = spicedciderGroundFog(position, v_FragDistance);""";

    private static final String LOD_DECLARATION = "layout(location = 41) uniform vec4 roxyTerrainFogColour;";
    private static final String LOD_DISTANCE = ": length(roxyFogPoint);";
    private static final String LOD_STRETCH = """
            : length(roxyFogPoint);
                    vec2 spicedciderEdgeAxes = roxyFogPoint.xz * roxyFogPoint.xz / max(dot(roxyFogPoint.xz, roxyFogPoint.xz), 0.0001);
                    roxyFogDistance *= 1.0 + (roxyFogPoint.x > 0.0 ? spicedciderEdgeFog.x : spicedciderEdgeFog.y) * spicedciderEdgeAxes.x
                            + (roxyFogPoint.z > 0.0 ? spicedciderEdgeFog.z : spicedciderEdgeFog.w) * spicedciderEdgeAxes.y;
                    roxyFogDistance = spicedciderGroundFog(roxyFogPoint, roxyFogDistance);""";

    public static final String CLOUD_SHADOW_PROGRAM = "better_cloud_shadows:cloud_shadow";
    public static final String CLOUD_SHADOW_UNIFORM = "SpicedCiderEdgeFog";
    private static final String CLOUD_SHADOW_DECLARATION = "uniform int FogShape;";
    private static final String CLOUD_SHADOW_DISTANCE = "fog_distance(relative, FogShape)";
    private static final String CLOUD_SHADOW_FUNCTION = """
            uniform int FogShape;
            uniform vec4 SpicedCiderEdgeFog;

            float spicedciderEdgeStretch(vec3 position) {
                vec2 axes = position.xz * position.xz / max(dot(position.xz, position.xz), 0.0001);
                return 1.0 + (position.x > 0.0 ? SpicedCiderEdgeFog.x : SpicedCiderEdgeFog.y) * axes.x
                        + (position.z > 0.0 ? SpicedCiderEdgeFog.z : SpicedCiderEdgeFog.w) * axes.y;
            }""";

    public static final String CORE_UNIFORM = "SpicedCiderEdgeFog";
    public static final String CORE_GROUND_UNIFORM = "SpicedCiderGroundFog";
    private static final String CORE_IMPORT = "#moj_import <fog.glsl>";
    private static final String CORE_DISTANCE = "fog_distance(";
    private static final String CORE_FUNCTION = """
            #moj_import <fog.glsl>

            uniform vec4 SpicedCiderEdgeFog;
            uniform vec4 SpicedCiderGroundFog;
            """ + groundFogFunction("spicedcider_ground_fog", "SpicedCiderGroundFog") + """

            float spicedcider_fog_distance(vec3 position, int shape) {
                vec2 axes = position.xz * position.xz / max(dot(position.xz, position.xz), 0.0001);
                return spicedcider_ground_fog(position, fog_distance(position, shape) * (1.0 + (position.x > 0.0 ? SpicedCiderEdgeFog.x : SpicedCiderEdgeFog.y) * axes.x
                        + (position.z > 0.0 ? SpicedCiderEdgeFog.z : SpicedCiderEdgeFog.w) * axes.y));
            }""";

    private static int cloudShadowProgram = -1;
    private static int cloudShadowLocation = -1;
    private static volatile boolean terrainPatched;
    private static volatile boolean lodPatched;

    public static boolean active() {
        return terrainPatched && lodPatched;
    }

    public static String patchTerrain(String source) {
        if (source == null || !source.contains(TERRAIN_DECLARATION) || !source.contains(TERRAIN_DISTANCE)) return source;
        terrainPatched = true;
        return source
                .replace(TERRAIN_DECLARATION, TERRAIN_DECLARATION + "\nuniform vec4 " + TERRAIN_UNIFORM + ";\nuniform vec4 " + TERRAIN_GROUND_UNIFORM + ";\n"
                        + groundFogFunction("spicedciderGroundFog", TERRAIN_GROUND_UNIFORM))
                .replace(TERRAIN_DISTANCE, TERRAIN_STRETCH);
    }

    public static String patchLod(String source) {
        if (source == null || !source.contains(LOD_DECLARATION) || !source.contains(LOD_DISTANCE)) return source;
        lodPatched = true;
        return source
                .replace(LOD_DECLARATION, LOD_DECLARATION + "\nlayout(location = " + LOD_LOCATION + ") uniform vec4 spicedciderEdgeFog;\nlayout(location = "
                        + LOD_GROUND_LOCATION + ") uniform vec4 spicedciderGroundFogParams;\n" + groundFogFunction("spicedciderGroundFog", "spicedciderGroundFogParams"))
                .replace(LOD_DISTANCE, LOD_STRETCH);
    }

    public static String patchCloudShadow(String source) {
        if (source == null || !source.contains(CLOUD_SHADOW_DECLARATION) || !source.contains(CLOUD_SHADOW_DISTANCE)) return source;
        return source
                .replace(CLOUD_SHADOW_DECLARATION, CLOUD_SHADOW_FUNCTION)
                .replace(CLOUD_SHADOW_DISTANCE, "(" + CLOUD_SHADOW_DISTANCE + " * spicedciderEdgeStretch(relative))");
    }

    public static String patchCore(String name, String source) {
        if (source == null || !source.contains(CORE_IMPORT) || !source.contains(CORE_DISTANCE)) return source;
        String path = name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;
        if (path.startsWith("spicedcider:windfx_cutout")) path = "rendertype_cutout";
        if (path.contains(":") || path.equals("rendertype_clouds") || !(path.startsWith("rendertype_") || path.equals("particle"))) {
            return source;
        }
        return source
                .replace(CORE_DISTANCE, "spicedcider_" + CORE_DISTANCE)
                .replace(CORE_IMPORT, CORE_FUNCTION);
    }

    public static void bindCore(int location) {
        float[] stretch = active() ? VoxyFog.edgeStretch() : new float[4];
        GL20C.glUniform4f(location, stretch[0], stretch[1], stretch[2], stretch[3]);
    }

    public static void bindCoreGround(int location) {
        float[] ground = VoxyFog.groundFog();
        GL20C.glUniform4f(location, ground[0], ground[1], ground[2], ground[3]);
    }

    public static void bindCloudShadow(int program) {
        if (program != cloudShadowProgram) {
            cloudShadowProgram = program;
            cloudShadowLocation = GL20C.glGetUniformLocation(program, CLOUD_SHADOW_UNIFORM);
        }
        int location = cloudShadowLocation;
        if (location < 0) return;
        float[] stretch = active() ? VoxyFog.edgeStretch() : new float[4];
        GL20C.glUniform4f(location, stretch[0], stretch[1], stretch[2], stretch[3]);
    }

    public static void bindLod() {
        if (!lodPatched) return;
        float[] stretch = VoxyFog.edgeStretch();
        GL20C.glUniform4f(LOD_LOCATION, stretch[0], stretch[1], stretch[2], stretch[3]);
        float[] ground = VoxyFog.groundFog();
        GL20C.glUniform4f(LOD_GROUND_LOCATION, ground[0], ground[1], ground[2], ground[3]);
    }
}
