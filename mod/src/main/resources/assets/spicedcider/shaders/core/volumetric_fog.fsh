#version 150

uniform sampler2D DepthSampler;
uniform sampler2D FieldA;
uniform sampler2D FieldB;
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

float patches(vec3 world) {
    vec3 drift = vec3(Wind.x, 0.0, Wind.y) * Time;
    float large = noise((world - drift) * vec3(0.018, 0.05, 0.018));
    float small = noise((world - drift * 1.6) * vec3(0.07, 0.12, 0.07) + 11.3);
    return clamp(large * 0.7 + small * 0.45 - 0.08, 0.0, 1.0);
}

vec4 cellA;
float cellLift;

float density(vec3 rel) {
    vec2 uv = (rel.xz - FieldOrigin) * FieldInvSize;
    if (uv.x <= 0.0 || uv.y <= 0.0 || uv.x >= 1.0 || uv.y >= 1.0) return 0.0;
    vec4 b = texture(FieldB, uv);
    float y = rel.y + CameraY;
    float top = FieldHeight.x + b.r * FieldHeight.y;
    float floorY = FieldHeight.x + b.g * FieldHeight.y;
    float fade = max(b.b * 32.0, 1.0);
    float layer = smoothstep(top, top - fade, y) * smoothstep(floorY - 6.0, floorY, y);
    if (layer <= 0.0) return 0.0;
    cellLift = clamp((y - floorY) / max(top - floorY, 1.0), 0.0, 1.0);
    cellA = texture(FieldA, uv);
    float edge = smoothstep(0.0, 0.08, min(min(uv.x, uv.y), min(1.0 - uv.x, 1.0 - uv.y)));
    float amount = cellA.a * 2.0 * layer * edge;
    if (amount <= 0.0) return 0.0;
    return amount * mix(0.35, 1.0, patches(rel + NoiseOrigin));
}

float phase(float cosTheta, float g) {
    float g2 = g * g;
    return (1.0 - g2) / pow(1.0 + g2 - 2.0 * g * cosTheta, 1.5) * 0.0795775;
}

void main() {
    float depth = texture(DepthSampler, texCoord).r;
    vec4 far = InvViewProjMat * vec4(texCoord * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
    vec3 end = far.xyz / far.w;
    float sceneDist = depth >= 1.0 ? MaxDist : length(end);
    vec3 dir = normalize(end);
    float dist = min(sceneDist, MaxDist);

    float lo = LayerMin - CameraY;
    float hi = LayerMax - CameraY;
    float t0 = 0.0;
    float t1 = dist;
    if (abs(dir.y) > 1.0e-4) {
        float a = lo / dir.y;
        float b = hi / dir.y;
        t0 = max(t0, min(a, b));
        t1 = min(t1, max(a, b));
    } else if (lo > 0.0 || hi < 0.0) {
        t1 = -1.0;
    }
    if (t1 <= t0) {
        fragColor = vec4(0.0);
        return;
    }

    float steps = Steps;
    float stepLen = (t1 - t0) / steps;
    float jitter = fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
    float cosSun = dot(dir, SunDir);
    vec3 glow = SunColor * (SunGlow * phase(cosSun, 0.72) * 6.0 + SunHaze * phase(cosSun, 0.35) * 3.0);
    vec3 ambient = AmbientColor;
    float transmittance = 1.0;
    vec3 light = vec3(0.0);
    for (int i = 0; i < 64; i++) {
        if (float(i) >= steps) break;
        float t = t0 + (float(i) + jitter) * stepLen;
        vec3 rel = dir * t;
        cellA = vec4(1.0);
        float d = density(rel);
        if (d <= 0.0) continue;
        float sigma = d * Extinction;
        float absorbed = 1.0 - exp(-sigma * stepLen);
        vec3 tint = cellA.rgb;
        vec3 color = ambient * tint * mix(0.82, 1.08, cellLift) + glow * max(tint.r, max(tint.g, tint.b)) + vec3(Flash);
        light += transmittance * absorbed * color;
        transmittance *= 1.0 - absorbed;
        if (transmittance < 0.01) break;
    }
    fragColor = vec4(light, 1.0 - transmittance);
}
