#version 150

uniform sampler2D FogSampler;
uniform sampler2D DepthSampler;
uniform sampler2D LodDepthSampler;
uniform mat4 InvViewProjMat;
uniform mat4 LodInvViewProjMat;
uniform vec2 LodDepthMode;
uniform float Reach;

in vec2 texCoord;

out vec4 fragColor;

float sceneDistance(vec2 uv) {
    float depth = texture(DepthSampler, uv).r;
    if (LodDepthMode.x > 0.5 && depth > 0.999999) {
        float lodDepth = texture(LodDepthSampler, uv).r;
        if (lodDepth > 0.0 && lodDepth < 1.0) {
            vec4 lod = LodInvViewProjMat * vec4(uv * 2.0 - 1.0, LodDepthMode.y > 0.5 ? lodDepth : lodDepth * 2.0 - 1.0, 1.0);
            return min(length(lod.xyz / lod.w), Reach);
        }
    }
    if (depth >= 1.0) return Reach;
    vec4 scene = InvViewProjMat * vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    return min(length(scene.xyz / scene.w), Reach);
}

void main() {
    ivec2 size = textureSize(FogSampler, 0);
    vec2 position = texCoord * vec2(size) - 0.5;
    ivec2 corner = ivec2(floor(position));
    vec2 blend = position - vec2(corner);
    float here = sceneDistance(texCoord);
    vec4 fog = vec4(0.0);
    float total = 0.0;
    for (int i = 0; i < 4; i++) {
        ivec2 offset = ivec2(i & 1, i >> 1);
        ivec2 texel = clamp(corner + offset, ivec2(0), size - 1);
        vec2 side = mix(1.0 - blend, blend, vec2(offset));
        float there = sceneDistance((vec2(texel) + 0.5) / vec2(size));
        float weight = (side.x * side.y + 0.001) / (0.01 + abs(there - here) / max(min(there, here), 1.0));
        fog += texelFetch(FogSampler, texel, 0) * weight;
        total += weight;
    }
    fragColor = fog / total;
}
