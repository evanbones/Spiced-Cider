#version 150

uniform sampler2D DepthSampler;
uniform sampler2D FieldA;
uniform sampler2D FieldB;
uniform sampler2D FarFieldA;
uniform sampler2D FarFieldB;
uniform sampler2D LodDepthSampler;
uniform mat4 InvViewProjMat;
uniform vec3 NoiseOrigin;
uniform vec2 FieldOrigin;
uniform float FieldInvSize;
uniform float CameraY;
uniform vec3 SunDir;
uniform vec3 SunColor;
uniform float SunGlow;
uniform float SunHaze;
uniform vec2 Wind;
uniform float Steps;
uniform float MaxDist;
uniform float Extinction;
uniform float Flash;
uniform vec3 AmbientColor;
uniform float LayerMin;
uniform float LayerMax;
uniform vec2 FieldHeight;
uniform float Time;
uniform vec2 FarFieldOrigin;
uniform float FarFieldInvSize;
uniform float FarDist;
uniform float FarSteps;
uniform vec2 FarLayer;
uniform mat4 LodInvViewProjMat;
uniform vec2 LodDepthMode;
uniform vec2 TerrainFog;
uniform vec3 HorizonColor;

in vec2 texCoord;

out vec4 fragColor;

float hash(vec3 p) {
    p = fract(p * 0.3183099 + 0.1);
    p *= 17.0;
    return fract(p.x * p.y * p.z * (p.x + p.y + p.z));
}

float noise(vec3 x) {
    vec3 i = floor(x);
    vec3 f = fract(x);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(hash(i), hash(i + vec3(1, 0, 0)), f.x),
                   mix(hash(i + vec3(0, 1, 0)), hash(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(hash(i + vec3(0, 0, 1)), hash(i + vec3(1, 0, 1)), f.x),
                   mix(hash(i + vec3(0, 1, 1)), hash(i + vec3(1, 1, 1)), f.x), f.y), f.z);
}

float patches(vec3 world, float detail) {
    if (detail <= 0.0) return 0.5;
    vec3 drift = vec3(Wind.x, 0.0, Wind.y) * Time;
    float large = noise((world - drift) * vec3(0.018, 0.05, 0.018));
    float small = noise((world - drift * 1.6) * vec3(0.07, 0.12, 0.07) + 11.3);
    return mix(0.5, clamp(large * 0.7 + small * 0.45 - 0.08, 0.0, 1.0), detail);
}

vec4 cellA;
float cellLift;

float edgeFade(vec2 uv) {
    return smoothstep(0.0, 0.08, min(min(uv.x, uv.y), min(1.0 - uv.x, 1.0 - uv.y)));
}

float density(vec3 rel, float t) {
    vec2 uv = (rel.xz - FieldOrigin) * FieldInvSize;
    float edge = edgeFade(uv);
    float coverage = edge;
    vec4 a = vec4(0.0);
    vec4 b = vec4(0.0);
    if (edge > 0.0) {
        a = texture(FieldA, uv);
        b = texture(FieldB, uv);
    }
    if (edge < 1.0 && FarDist > 0.0) {
        vec2 farUv = (rel.xz - FarFieldOrigin) * FarFieldInvSize;
        float farEdge = edgeFade(farUv);
        if (farEdge > 0.0) {
            a = mix(texture(FarFieldA, farUv), a, edge);
            b = mix(texture(FarFieldB, farUv), b, edge);
            coverage = mix(farEdge, 1.0, edge);
        }
    }
    if (coverage <= 0.0) return 0.0;
    float y = rel.y + CameraY;
    float top = FieldHeight.x + b.r * FieldHeight.y;
    float floorY = FieldHeight.x + b.g * FieldHeight.y;
    float fade = max(b.b * 32.0, 1.0);
    float layer = smoothstep(top, top - fade, y) * smoothstep(floorY - 6.0, floorY, y);
    if (layer <= 0.0) return 0.0;
    cellLift = clamp((y - floorY) / max(top - floorY, 1.0), 0.0, 1.0);
    cellA = a;
    float amount = a.a * 2.0 * layer * coverage;
    if (amount <= 0.0) return 0.0;
    float detail = FarDist > 0.0 ? 1.0 - smoothstep(MaxDist, MaxDist * 2.0, t) : 1.0;
    return amount * mix(0.35, 1.0, patches(rel + NoiseOrigin, detail));
}

float phase(float cosTheta, float g) {
    float g2 = g * g;
    return (1.0 - g2) / pow(1.0 + g2 - 2.0 * g * cosTheta, 1.5) * 0.0795775;
}

float transmittance = 1.0;
float covered = 0.0;
vec3 light = vec3(0.0);

void march(vec3 dir, float from, float to, vec2 heights, float steps, float jitter, vec3 glow) {
    float lo = heights.x - CameraY;
    float hi = heights.y - CameraY;
    if (hi <= lo) return;
    float t0 = from;
    float t1 = to;
    if (abs(dir.y) > 1.0e-4) {
        float a = lo / dir.y;
        float b = hi / dir.y;
        t0 = max(t0, min(a, b));
        t1 = min(t1, max(a, b));
    } else if (lo > 0.0 || hi < 0.0) {
        return;
    }
    if (t1 <= t0) return;
    float stepLen = (t1 - t0) / steps;
    for (int i = 0; i < 64; i++) {
        if (float(i) >= steps || transmittance < 0.01) break;
        float t = t0 + (float(i) + jitter) * stepLen;
        cellA = vec4(1.0);
        float d = density(dir * t, t);
        if (d <= 0.0) continue;
        float absorbed = 1.0 - exp(-d * Extinction * stepLen);
        vec3 tint = cellA.rgb;
        vec3 color = AmbientColor * tint * mix(0.82, 1.08, cellLift) + glow * max(tint.r, max(tint.g, tint.b)) + vec3(Flash);
        float horizon = TerrainFog.y > TerrainFog.x ? clamp((t - TerrainFog.x) / (TerrainFog.y - TerrainFog.x), 0.0, 1.0) : 0.0;
        color = mix(color, HorizonColor, horizon);
        float visible = 1.0 - smoothstep(0.65, 1.0, horizon);
        light += transmittance * absorbed * visible * color;
        covered += transmittance * absorbed * visible;
        transmittance *= 1.0 - absorbed;
    }
}

void main() {
    float reach = max(MaxDist, FarDist);
    float depth = texture(DepthSampler, texCoord).r;
    vec4 far = InvViewProjMat * vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec3 end = far.xyz / far.w;
    vec3 dir = normalize(end);
    float sceneDist = depth >= 1.0 ? reach : length(end);
    if (LodDepthMode.x > 0.5 && depth > 0.999999) {
        float lodDepth = texture(LodDepthSampler, texCoord).r;
        if (lodDepth > 0.0 && lodDepth < 1.0) {
            vec4 lod = LodInvViewProjMat * vec4(texCoord * 2.0 - 1.0, LodDepthMode.y > 0.5 ? lodDepth : lodDepth * 2.0 - 1.0, 1.0);
            sceneDist = length(lod.xyz / lod.w);
        }
    }

    float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    float cosSun = dot(dir, SunDir);
    vec3 glow = SunColor * (SunGlow * phase(cosSun, 0.72) * 6.0 + SunHaze * phase(cosSun, 0.35) * 3.0);
    march(dir, 0.0, min(sceneDist, MaxDist), vec2(LayerMin, LayerMax), Steps, jitter, glow);
    if (FarDist > MaxDist) march(dir, MaxDist, min(sceneDist, FarDist), FarLayer, FarSteps, jitter, glow);
    fragColor = vec4(light, covered);
}
