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
uniform int PointCount;
uniform vec4 PointPos[16];
uniform vec4 PointColor[16];
uniform int BeamCount;
uniform vec4 BeamPos[8];
uniform vec4 BeamDir[8];
uniform vec4 BeamColor[8];
uniform vec4 BeamShape;
uniform int ZoneCount;
uniform vec4 ClearZone[8];

const float GLOW_LIMIT = 0.45;
const float LIGHT_GAIN = 2.8;
const float LIGHT_CORE = 0.8;
const float BEAM_GAIN = 1.1;
const float BEAM_SCATTER = 0.7;
const float BEAM_HAZE = 0.25;
const float BEAM_STEPS = 16.0;
const float BEAM_START = 0.16;
const float BEAM_SPREAD = 0.2;
const float BEAM_OWN_SPREAD = 0.05;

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
    for (int i = 0; i < ZoneCount; i++) {
        float size = ClearZone[i].w;
        amount *= smoothstep(size * 0.6, size, length((rel - ClearZone[i].xyz) * vec3(1.0, 0.6, 1.0)));
    }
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

vec3 pointGlow(vec3 dir, float limit) {
    vec3 total = vec3(0.0);
    for (int i = 0; i < PointCount; i++) {
        vec3 pos = PointPos[i].xyz;
        float r2 = PointPos[i].w * PointPos[i].w;
        float along = dot(pos, dir);
        float h2 = max(dot(pos, pos) - along * along, 0.0);
        if (h2 >= r2) continue;
        float chord = sqrt(r2 - h2);
        float s0 = max(-along, -chord);
        float s1 = min(limit - along, chord);
        if (s1 <= s0) continue;
        float t = along + clamp(0.0, s0, s1);
        float d = density(dir * t, t) * Extinction;
        if (d <= 0.0) continue;
        float window = 1.0 - h2 / r2;
        float core = sqrt(h2 + LIGHT_CORE * LIGHT_CORE);
        float amount = window * window * (atan(s1 / core) - atan(s0 / core)) / core;
        amount *= mix(0.65, 1.0, smoothstep(1.5, 6.0, length(pos)));
        for (int j = 0; j < BeamCount; j++) {
            amount *= mix(0.3, 1.0, smoothstep(1.0, 3.0, length(pos - BeamPos[j].xyz)));
        }
        total += PointColor[i].rgb * (min(PointPos[i].w, 15.0) / 15.0) * (1.0 - exp(-d * amount)) * exp(-d * t);
    }
    return total;
}

vec2 beamSpan(vec3 dir, vec3 apex, vec3 axis, float len, float spread, float limit) {
    float slope = dot(dir, axis);
    float base = dot(apex, axis);
    float t0 = 0.0;
    float t1 = limit;
    if (abs(slope) > 1.0e-4) {
        float a = base / slope;
        float b = (base + len) / slope;
        t0 = max(t0, min(a, b));
        t1 = min(t1, max(a, b));
    } else if (base > 0.0 || base < -len) {
        return vec2(0.0);
    }
    vec3 origin = axis * (BEAM_START / spread) - apex;
    float m = 1.0 + spread * spread;
    float height = dot(origin, axis);
    float a = m * slope * slope - 1.0;
    float b = m * slope * height - dot(dir, origin);
    float c = m * height * height - dot(origin, origin);
    if (abs(a) < 1.0e-4) a = a < 0.0 ? -1.0e-4 : 1.0e-4;
    float disc = b * b - a * c;
    if (disc <= 0.0) return a > 0.0 ? vec2(t0, t1) : vec2(0.0);
    float root = sqrt(disc);
    float r0 = min((-b - root) / a, (-b + root) / a);
    float r1 = max((-b - root) / a, (-b + root) / a);
    if (a < 0.0) return vec2(max(t0, r0), min(t1, r1));
    return slope > 0.0 ? vec2(max(t0, r1), t1) : vec2(t0, min(t1, r0));
}

vec3 beamGlow(vec3 dir, float limit, float jitter) {
    vec3 total = vec3(0.0);
    for (int i = 0; i < BeamCount; i++) {
        vec3 apex = BeamPos[i].xyz;
        vec3 axis = BeamDir[i].xyz;
        float len = BeamPos[i].w + BeamShape.w;
        float own = 1.0 - smoothstep(2.0, 7.0, length(apex));
        float spread = mix(BEAM_SPREAD, BEAM_OWN_SPREAD, own);
        vec2 span = beamSpan(dir, apex, axis, len, spread, limit);
        if (span.y <= span.x) continue;
        float reachLen = span.y - span.x;
        float depth = span.x > 0.5 ? density(dir * span.x * 0.5, span.x * 0.5) * Extinction * span.x : 0.0;
        float sum = 0.0;
        for (float s = 0.0; s < BEAM_STEPS; s += 1.0) {
            float u = (s + jitter) / BEAM_STEPS;
            float t = span.x + reachLen * mix(u, u * u, own);
            float stepLen = reachLen / BEAM_STEPS * mix(1.0, 2.0 * u, own);
            vec3 pos = dir * t;
            vec3 v = pos - apex;
            float ahead = max(dot(v, axis), 0.0);
            float edge = 1.0 - length(v - axis * ahead) / (BEAM_START + ahead * spread);
            float fog = density(pos, t);
            float d = fog * Extinction;
            float wisp = noise((pos + NoiseOrigin - vec3(Wind.x, 0.0, Wind.y) * Time * 2.0) * vec3(0.55, 0.8, 0.55));
            float shape = smoothstep(0.0, 0.5, edge) * 0.4 + smoothstep(0.0, 1.0, edge) * 0.6;
            float reach = 1.0 - clamp(ahead / BeamShape.z, 0.0, 1.0);
            float power = reach / (0.6 + ahead * 0.05) * smoothstep(mix(0.5, 0.2, own), mix(5.0, 1.2, own), t) * clamp((len - ahead) / BeamShape.w, 0.0, 1.0);
            sum += fog / (fog + BEAM_HAZE) * stepLen * shape * power * mix(0.45, 1.45, wisp) * exp(-depth);
            depth += d * stepLen;
        }
        float aim = dot(dir, axis);
        float facing = max(-aim, 0.0);
        float behind = mix(1.0, mix(0.14, 0.2, own), smoothstep(mix(0.3, 0.9, own), mix(0.97, 0.998, own), aim));
        total += BeamColor[i].rgb * (1.0 - exp(-sum * BEAM_SCATTER * behind * (1.0 + 1.5 * facing * facing)));
    }
    return total;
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
    glow *= GLOW_LIMIT / (GLOW_LIMIT + max(glow.r, max(glow.g, glow.b)));
    march(dir, 0.0, min(sceneDist, MaxDist), vec2(LayerMin, LayerMax), Steps, jitter, glow);
    if (FarDist > MaxDist) march(dir, MaxDist, min(sceneDist, FarDist), FarLayer, FarSteps, jitter, glow);
    if (PointCount + BeamCount > 0) {
        float dark = 1.0 - 0.7 * clamp(max(AmbientColor.r, AmbientColor.b), 0.0, 1.0);
        vec3 lamps = pointGlow(dir, sceneDist) * LIGHT_GAIN + beamGlow(dir, sceneDist, jitter) * BEAM_GAIN;
        light += lamps * dark;
    }
    fragColor = vec4(light, covered);
}
