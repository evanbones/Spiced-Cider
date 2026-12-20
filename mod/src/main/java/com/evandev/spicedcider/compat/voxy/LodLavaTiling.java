package com.evandev.spicedcider.compat.voxy;

public final class LodLavaTiling {
    public static final int MODEL_FLAG = 0x40;
    public static final float BLOCKS_PER_TILE = 4.0F;

    private static final String VERTEX_DECLARATION = "layout(location = 0) out flat uvec4 interData;";
    private static final String VERTEX_ATTRIBUTES = "interData = quad.attributeData;";
    private static final String VERTEX_LAVA = """
            interData = quad.attributeData;
                {
                    uint spicedciderModel = extractStateId(quadData[uint(gl_VertexID)>>2]);
                    spicedciderLava = quad.axis == 0u ? (modelData[spicedciderModel].flagsA & %1$du) : 0u;
                    spicedciderLavaUv = (quad.basePoint.xz + quad.quadSizeAddin*vec2((cornerId>>1)&1u, cornerId&1u)*quad.lodScale) * %2$s;
                }""".formatted(MODEL_FLAG, Float.toString(1.0F / BLOCKS_PER_TILE));

    private static final String FRAGMENT_DECLARATION = "layout(location = 0) in flat uvec4 interData;";
    private static final String FRAGMENT_TEXTURE = "vec2 texPos = uv2 + getBaseUV();";
    private static final String FRAGMENT_LAVA = """
            vec2 texPos = uv2 + getBaseUV();
                vec2 spicedciderGradientUv = spicedciderLava != 0u ? spicedciderLavaUv : uv;
                if (spicedciderLava != 0u) texPos = fract(spicedciderLavaUv)*(1.0/(vec2(3.0,2.0)*256.0)) + getBaseUV();""";
    private static final String FRAGMENT_GRADIENT = "vec2 uvSmol = uv*(1.0/(vec2(3.0,2.0)*256.0));\n        vec2 dx";
    private static final String FRAGMENT_LAVA_GRADIENT = "vec2 uvSmol = spicedciderGradientUv*(1.0/(vec2(3.0,2.0)*256.0));\n        vec2 dx";

    private static final String VARYINGS = """

            layout(location = 8) %1$s vec2 spicedciderLavaUv;
            layout(location = 9) %1$s flat uint spicedciderLava;""";

    public static String patch(String source) {
        if (source == null) return null;
        if (once(source, VERTEX_DECLARATION) && once(source, VERTEX_ATTRIBUTES)) {
            return source.replace(VERTEX_DECLARATION, VERTEX_DECLARATION + VARYINGS.formatted("out"))
                    .replace(VERTEX_ATTRIBUTES, VERTEX_LAVA);
        }
        if (once(source, FRAGMENT_DECLARATION) && once(source, FRAGMENT_TEXTURE) && once(source, FRAGMENT_GRADIENT)) {
            return source.replace(FRAGMENT_DECLARATION, FRAGMENT_DECLARATION + VARYINGS.formatted("in"))
                    .replace(FRAGMENT_TEXTURE, FRAGMENT_LAVA)
                    .replace(FRAGMENT_GRADIENT, FRAGMENT_LAVA_GRADIENT);
        }
        return source;
    }

    private static boolean once(String source, String marker) {
        int index = source.indexOf(marker);
        return index >= 0 && source.indexOf(marker, index + 1) < 0;
    }
}
