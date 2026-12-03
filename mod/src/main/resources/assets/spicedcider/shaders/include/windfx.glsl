const float WINDFX_TAU = 6.2831853;
const float WINDFX_SCRAMBLE = 43758.5453;

const int WINDFX_KIND_NONE = 0;
const int WINDFX_KIND_PLANT = 1;
const int WINDFX_KIND_LEAF = 2;
const int WINDFX_KIND_LAMP = 3;
const int WINDFX_KIND_CHAIN = 4;
const int WINDFX_KIND_COLUMN = 5;

const vec2 WINDFX_SALT_FIELD = vec2(127.1, 311.7);
const vec2 WINDFX_SALT_TUFT = vec2(269.5, 183.3);
const vec2 WINDFX_SALT_TICK = vec2(41.7, 289.3);
const vec2 WINDFX_ROW = vec2(0.82110925, 0.57077106);

const vec2 WINDFX_HUSH = vec2(0.35, 0.37);
const vec3 WINDFX_JITTER = vec3(0.35, 0.16, -0.255);
const vec3 WINDFX_SCALE = vec3(0.30, 0.08, 0.82);
const mat2x3 WINDFX_DRIFT_PHASES = mat2x3(0.13, -0.09, 0.11, -0.07, 0.17, -0.09);
const vec3 WINDFX_DRIFT_MIX = vec3(0.48, 0.26, 0.38);
const vec4 WINDFX_WOBBLE = vec4(0.052, 0.041, 0.09, 0.08);
const vec4 WINDFX_SWELL = vec4(0.35, 1.35, 0.075, 0.18);
const vec2 WINDFX_PACE = vec2(1.28, 0.42);
const vec4 WINDFX_PULSE = vec4(0.10, 0.04, 0.35, 0.5);

const vec2 WINDFX_WET_MIX = vec2(1.0, 0.45);
const vec2 WINDFX_STORM_MIX = vec2(1.0, 0.25);
const vec2 WINDFX_WEATHER_CAP = vec2(1.0, 1.5);
const float WINDFX_AMBIENT_GAIN = 0.55;
const vec2 WINDFX_STIFF_SLOPE = vec2(0.18, -0.12);
const vec2 WINDFX_STIFF_DROP = vec2(0.32, 0.0);
const vec4 WINDFX_BREATHE = vec4(0.21, 0.14, -0.16, 1.0);
const vec2 WINDFX_BREATHE_RANGE = vec2(0.84, 0.22);
const vec4 WINDFX_RIFFLE = vec4(1.08, 0.18, -3.6, 1.4);
const float WINDFX_RIFFLE_MEANDER = -0.5;
const vec2 WINDFX_GLITTER = vec2(2.17, 1.63);
const vec3 WINDFX_GLITTER_TERMS = vec3(2.1, 1.0, 2.8);
const float WINDFX_SWING_FLOOR = 0.014;
const vec3 WINDFX_SWING_LEAF = vec3(0.145, 0.055, 0.012);
const vec3 WINDFX_SWING_PLANT = vec3(0.225, 0.020, 0.003);
const vec4 WINDFX_SHAKE_A = vec4(9.7, 11.0, 0.31, 0.0);
const vec4 WINDFX_SHAKE_B = vec4(6.3, 7.0, 0.0, -0.17);
const vec2 WINDFX_RAIN_LEAN = vec2(0.010, 0.014);
const vec3 WINDFX_LEAF_STIR = vec3(0.006, 0.026, 0.012);
const vec2 WINDFX_LEAN_SPAN = vec2(0.17, 0.25);
const vec4 WINDFX_VEER = vec4(0.22, 0.55, 0.35, 1.0);
const vec2 WINDFX_VEER_SPAN = vec2(0.18, -0.08);
const vec2 WINDFX_GLINT_BAND = vec2(0.82, 0.18);
const float WINDFX_GLINT_BASE = 0.22;

const vec3 WINDFX_GLINT_GAIN = vec3(0.42, 0.54, 0.30);
const vec3 WINDFX_GLINT_LIFT = vec3(0.025, 0.060, 0.012);
const float WINDFX_GLINT_MAX = 0.32;
const vec3 WINDFX_LUMA = vec3(0.2126, 0.7152, 0.0722);

const vec2 WINDFX_SALT_LAMP = vec2(91.7, 53.3);
const mat4x3 WINDFX_LAMP_PHASES = mat4x3(1.17, 0.11, 1.71, 0.31, 0.12, 1.0, 0.73, 0.09, 1.37, 0.49, 0.05, 2.3);
const vec4 WINDFX_LAMP_SWAY_BASE = vec4(0.0, 0.025, 0.025, 0.002);
const vec4 WINDFX_LAMP_SWAY_GUST = vec4(0.12, 0.15, 0.12, 0.012);
const vec3 WINDFX_LAMP_PUSH = vec3(0.48, 0.34, 1.0);
const vec2 WINDFX_LAMP_TILT = vec2(0.008, 0.052);
const float WINDFX_LAMP_TILT_CAP = 0.25;
const vec3 WINDFX_LAMP_ROCK = vec3(2.4, 0.0, 3.1);
const float WINDFX_LAMP_LIFT = 0.03125;
const float WINDFX_LAMP_EDGE = 0.4995;

struct WindfxMark {
    int kind;
    float sway;
    float touch;
};

struct WindfxWave {
    float row;
    float col;
    float field;
    float tuft;
    float jitter;
    float scale;
    float meander;
    float wobble;
    float crest;
    float pulse;
};

struct WindfxOut {
    vec3 position;
    float glint;
    WindfxMark mark;
};

float windfx_ease(float x) {
    float k = clamp(x, 0.0, 1.0);
    return k * k * (3.0 - 2.0 * k);
}

float windfx_cellRandom(vec2 cell, vec2 salt) {
    return fract(sin(dot(cell, salt)) * WINDFX_SCRAMBLE);
}

float windfx_lattice(vec2 p, vec2 salt) {
    vec2 base = floor(p);
    vec2 t = fract(p);
    vec2 s = t * t * (3.0 - 2.0 * t);
    float lower = mix(windfx_cellRandom(base, salt), windfx_cellRandom(base + vec2(1.0, 0.0), salt), s.x);
    float upper = mix(windfx_cellRandom(base + vec2(0.0, 1.0), salt), windfx_cellRandom(base + vec2(1.0, 1.0), salt), s.x);
    return mix(lower, upper, s.y);
}

vec2 windfx_unit(vec2 v) {
    float size = length(v);
    return size > 1.0e-6 ? v / size : vec2(1.0, 0.0);
}

bool windfx_isPlant(WindfxMark mark) {
    return mark.kind == WINDFX_KIND_PLANT || mark.kind == WINDFX_KIND_COLUMN;
}

WindfxMark windfx_split(float code, int kind) {
    float c = clamp(code, 0.0, 27.0);
    float upper = floor(c / 7.0);
    return WindfxMark(kind, (c - upper * 7.0) / 6.0, upper / 3.0);
}

WindfxMark windfx_readMark(float alpha) {
    float b = alpha * 255.0;
    float r = floor(b + 0.5);
    if (b >= 16.5 && b <= 44.5) return windfx_split(r - 17.0, WINDFX_KIND_PLANT);
    if (b >= 104.5 && b <= 132.5) return windfx_split(r - 105.0, WINDFX_KIND_COLUMN);
    if (b > 44.5 && b <= 72.5) return WindfxMark(WINDFX_KIND_LEAF, clamp((b - 45.0) / 27.0, 0.0, 1.0), 0.0);
    if (b > 72.5 && b <= 88.5) return WindfxMark(WINDFX_KIND_LAMP, clamp((r - 73.0) / 15.0, 0.0, 1.0), 0.0);
    if (b > 88.5 && b <= 104.5) return WindfxMark(WINDFX_KIND_CHAIN, 0.0, 0.0);
    return WindfxMark(WINDFX_KIND_NONE, 0.0, 0.0);
}

float windfx_frameTime(vec2 m, float t0, float rate) {
    if (rate <= 0.0) return t0;
    float r = max(rate, 1.0);
    float offset = windfx_cellRandom(floor(m * 2.0), WINDFX_SALT_TICK) / r;
    return floor((t0 + offset) * r) / r - offset;
}

float windfx_paced(float rate, float t, float wobble) {
    return rate * (t + 11.1 * wobble);
}

float windfx_hush(float lull, float plantness) {
    return 1.0 - windfx_ease(lull) * dot(vec2(1.0, plantness), WINDFX_HUSH);
}

WindfxWave windfx_wave(vec2 m, float t, float plantness) {
    WindfxWave w;
    w.row = dot(m, WINDFX_ROW);
    w.col = dot(m, vec2(-WINDFX_ROW.y, WINDFX_ROW.x));
    w.field = windfx_lattice(m * 0.58, WINDFX_SALT_FIELD);
    w.tuft = windfx_cellRandom(floor(m * 2.7), WINDFX_SALT_TUFT);
    vec3 seeds = vec3(w.field, w.tuft, 1.0);
    w.jitter = plantness * dot(seeds, WINDFX_JITTER);
    w.scale = mix(1.0, dot(seeds, WINDFX_SCALE), plantness);
    vec3 grid = vec3(w.row, w.col, t);
    vec2 drifts = sin(grid * WINDFX_DRIFT_PHASES);
    w.meander = dot(vec3(drifts, w.jitter), WINDFX_DRIFT_MIX);
    w.wobble = WINDFX_WOBBLE.w * sin(dot(vec4(grid, w.jitter), vec4(WINDFX_WOBBLE.xyz, 0.2)));
    float carrier = WINDFX_SWELL.y * sin(dot(grid.yz, WINDFX_SWELL.zw));
    float swell = sin(WINDFX_SWELL.x * w.row + carrier + w.meander + w.jitter - windfx_paced(WINDFX_PACE.x, t, w.wobble));
    w.crest = swell > 0.0 ? pow(swell, 1.7) : 0.0;
    vec4 pulseTerms = vec4(w.row, w.col, w.meander, w.jitter);
    w.pulse = windfx_ease(0.5 + 0.5 * sin(dot(pulseTerms, WINDFX_PULSE) - windfx_paced(WINDFX_PACE.y, t, w.wobble)));
    return w;
}

float windfx_leanAmount(WindfxWave w, vec2 m, float t, float plantness, float bend, float gain, float ambient, float gusty, vec3 sky) {
    vec2 weather = clamp(vec2(dot(sky.xy, WINDFX_WET_MIX), dot(vec2(sky.y, gusty), WINDFX_STORM_MIX)), vec2(0.0), WINDFX_WEATHER_CAP);
    float wet = weather.x;
    float storm = weather.y;
    float drive = windfx_hush(sky.z, plantness) * (1.0 + WINDFX_AMBIENT_GAIN * clamp(ambient, 0.0, 1.5));
    vec2 stiffEnds = vec2(1.0) + vec2(storm, wet) * WINDFX_STIFF_SLOPE - WINDFX_STIFF_DROP;
    float stiffness = mix(stiffEnds.x, stiffEnds.y, plantness);
    vec4 basis = vec4(w.row, w.col, t, w.jitter);
    vec2 slow = 0.5 + 0.5 * sin(vec2(dot(basis, WINDFX_BREATHE), dot(basis, WINDFX_RIFFLE) + WINDFX_RIFFLE_MEANDER * w.meander));
    float breathe = (WINDFX_BREATHE_RANGE.x + WINDFX_BREATHE_RANGE.y * windfx_ease(slow.x)) * w.scale;
    float glitter = sin(dot(m, WINDFX_GLITTER.xy) + dot(vec3(t, w.meander, w.tuft), WINDFX_GLITTER_TERMS));
    vec3 swingParts = vec3(w.crest * breathe, slow.y * w.pulse, glitter);
    float swing = WINDFX_SWING_FLOOR + dot(swingParts, mix(WINDFX_SWING_LEAF, WINDFX_SWING_PLANT, plantness));
    vec2 shakeWave = sin(vec2(dot(vec4(t, w.tuft, w.col, w.row), WINDFX_SHAKE_A), dot(vec4(t, w.field, w.col, w.row), WINDFX_SHAKE_B)));
    vec3 stirs = vec3(wet, gusty, storm);
    float rainLean = plantness * wet * dot(vec2(1.0, storm), WINDFX_RAIN_LEAN);
    float leafShake = (1.0 - plantness) * shakeWave.x * shakeWave.y * dot(stirs, WINDFX_LEAF_STIR);
    float raw = (swing * drive * stiffness + rainLean + leafShake) * bend * gain;
    return WINDFX_LEAN_SPAN.x + clamp(raw - WINDFX_LEAN_SPAN.x, -WINDFX_LEAN_SPAN.y, WINDFX_LEAN_SPAN.y);
}

vec2 windfx_leanDirection(WindfxWave w, float t, float plantness, vec2 wind) {
    vec4 terms = vec4(w.col, t + 11.1 * w.wobble, w.meander, w.jitter);
    float veer = sin(dot(terms, WINDFX_VEER)) * dot(vec2(1.0, plantness), WINDFX_VEER_SPAN);
    vec2 ahead = windfx_unit(wind);
    return normalize(ahead + vec2(-ahead.y, ahead.x) * veer);
}

float windfx_glint(WindfxWave w, float bend, float strength, float plantness, float lull) {
    float band = windfx_ease(w.crest) * dot(vec2(1.0, w.pulse), WINDFX_GLINT_BAND);
    float raw = WINDFX_GLINT_BASE * band * windfx_ease(bend) * strength * windfx_hush(lull, plantness);
    return min(max(raw, 0.0), WINDFX_GLINT_MAX);
}

float windfx_hold(float lean, float edge) {
    if (abs(edge - 0.05) < 0.02) return max(lean, 0.01 - edge);
    if (abs(edge - 0.95) < 0.02) return min(lean, 0.99 - edge);
    return lean;
}

vec2 windfx_keepInCell(vec2 lean, vec2 edge) {
    vec2 kept = lean;
    if (abs(edge.y - 0.5) > 0.488) kept.x = windfx_hold(lean.x, edge.x);
    if (abs(edge.x - 0.5) > 0.488) kept.y = windfx_hold(lean.y, edge.y);
    return kept;
}

vec3 windfx_shove(vec3 p, float give, int count) {
    vec2 here = p.xz;
    vec2 total = vec2(0.0);
    for (int i = 0; i < 16; i++) {
        if (i >= count) break;
        vec4 head = u_WindFxInteractors[i * 2];
        vec4 tail = u_WindFxInteractors[i * 2 + 1];
        float reach = max(head.w, 0.001);
        float above = max(max(head.y - p.y, p.y - tail.x), 0.0);
        float vertical = windfx_ease(1.0 - above / (0.30 + 0.55 * reach));
        if (vertical <= 0.0) continue;
        vec2 wake = tail.yz;
        float wakeSq = dot(wake, wake);
        vec2 nearest = head.xz;
        if (wakeSq > 1.0e-6) nearest += wake * clamp(dot(here - head.xz, wake) / wakeSq, 0.0, 1.0);
        vec2 away = here - nearest;
        float gap = length(away);
        float side = windfx_ease(1.0 - gap / reach);
        if (side <= 0.0) continue;
        vec2 dir = gap > 0.001 ? away / gap : (wakeSq > 1.0e-6 ? -normalize(wake) : vec2(1.0, 0.0));
        total += dir * (side * vertical * tail.w);
    }
    float size = length(total);
    if (size > 1.0) {
        total /= size;
        size = 1.0;
    }
    return vec3(total * (0.34 * give), windfx_ease(clamp(1.35 * size * give, 0.0, 1.0)));
}

vec3 windfx_swingLamp(vec3 w, float blockY, float m, float t, vec2 wind, float power, float gusty, float gain) {
    vec2 ahead = windfx_unit(wind);
    vec2 side = vec2(-ahead.y, ahead.x);
    vec2 cell = floor(w.xz);
    vec2 hook = cell + 0.5;
    vec3 clock = vec3(t, dot(hook, side), windfx_cellRandom(cell, WINDFX_SALT_LAMP) * WINDFX_TAU);
    vec4 sway = sin(clock * WINDFX_LAMP_PHASES) * (WINDFX_LAMP_SWAY_BASE + gusty * WINDFX_LAMP_SWAY_GUST);
    float push = dot(vec3(1.0, clamp(power, 0.0, 3.0), sway.x), WINDFX_LAMP_PUSH);
    vec2 heading = normalize(ahead + side * sway.y);
    heading = normalize(heading + side * sway.z);
    vec3 pivot = normalize(vec3(-heading.y, 0.0, heading.x));
    float reachAngle = dot(vec2(1.0, power), WINDFX_LAMP_TILT) * gain * push;
    float tilt = clamp(reachAngle, 0.0, WINDFX_LAMP_TILT_CAP) * m * sin(dot(clock, WINDFX_LAMP_ROCK));
    float drop = fract(blockY);
    vec3 arm = vec3(w.x - hook.x, abs(drop - 0.5) > WINDFX_LAMP_EDGE ? 0.0 : drop - 1.0, w.z - hook.y);
    float ct = cos(tilt);
    vec3 swung = arm * ct + cross(pivot, arm) * sin(tilt) + pivot * (dot(pivot, arm) * (1.0 - ct));
    float twist = sway.w * gain * m;
    swung.xz = mat2(cos(twist), sin(twist), -sin(twist), cos(twist)) * swung.xz;
    return swung - arm + vec3(0.0, WINDFX_LAMP_LIFT * m, 0.0);
}

WindfxOut windfx_vertex(vec3 position, vec3 world, vec3 local, float alpha, bool cutout) {
    WindfxOut o;
    o.position = position;
    o.glint = 0.0;
    o.mark = windfx_readMark(alpha);
    int kind = o.mark.kind;
    bool plant = windfx_isPlant(o.mark);
    if (cutout && (plant || kind == WINDFX_KIND_LEAF)) {
        float plantness = plant ? 1.0 : 0.0;
        vec2 m = kind == WINDFX_KIND_COLUMN ? floor(world.xz) + 0.5 : world.xz;
        float t = plant ? windfx_frameTime(m, u_WindFxTime.x, u_WindFxTime.y) : u_WindFxTime.x;
        WindfxWave w = windfx_wave(m, t, plantness);
        float bend = windfx_ease(o.mark.sway);
        float amount = windfx_leanAmount(w, m, t, plantness, bend, plant ? u_WindFxSway.x : u_WindFxSway.y, u_WindFxWind.z, u_WindFxWind.w, u_WindFxWeather.xyz);
        vec2 lean = windfx_keepInCell(windfx_leanDirection(w, t, plantness, u_WindFxWind.xy) * amount, fract(local.xz));
        o.glint = windfx_glint(w, bend, plant ? u_WindFxSway.z : u_WindFxSway.w, plantness, u_WindFxWeather.z);
        if (plant && o.mark.touch > 0.0) {
            vec3 shove = windfx_shove(position, windfx_ease(o.mark.touch), int(u_WindFxWeather.w + 0.5));
            lean = shove.xy + lean * mix(1.0, 0.18, shove.z);
        }
        o.position.xz += lean;
    }
    if (kind == WINDFX_KIND_LAMP && u_WindFxTime.w > 0.0) {
        o.position += windfx_swingLamp(world, local.y, o.mark.sway, u_WindFxTime.x, u_WindFxWind.xy, u_WindFxWind.z, u_WindFxWind.w, u_WindFxTime.w);
    }
    return o;
}

vec3 windfx_tint(vec3 c, vec2 cell, float strength) {
    vec2 centre = cell + 0.5;
    float wide = windfx_lattice(centre * 0.045, WINDFX_SALT_FIELD);
    float near = windfx_lattice(centre * 0.18, WINDFX_SALT_TUFT);
    float accent = windfx_ease((wide - 0.68) / 0.22);
    float shift = clamp((0.38 * (wide - 0.5) + 0.08 * (near - 0.5) + 0.08 * accent) * strength, -0.26, 0.32);
    float grey = dot(c, WINDFX_LUMA);
    vec3 saturated = grey + (c - grey) * clamp(1.0 + 1.35 * shift, 0.70, 1.34);
    return saturated * (1.0 + 0.82 * shift);
}

vec4 windfx_markColour(vec4 c, WindfxMark mark, vec2 cell) {
    vec4 result = c;
    if (windfx_isPlant(mark) && u_WindFxTime.z > 0.0) result.rgb = windfx_tint(result.rgb, cell, u_WindFxTime.z);
    if (mark.kind != WINDFX_KIND_NONE) result.a = 1.0;
    return result;
}

vec3 windfx_gleam(vec3 c, float glint) {
    float peak = clamp(max(max(c.r, c.g), c.b), 0.0, 1.0);
    return c + min(max(glint, 0.0), WINDFX_GLINT_MAX) * (c * WINDFX_GLINT_GAIN + WINDFX_GLINT_LIFT * peak);
}

vec2 windfx_blockCell(vec3 local, vec3 sectionOffset) {
    return floor(local.xz) + floor(sectionOffset.xz + u_WindFxCameraFrac.xz + 0.5) + u_WindFxCameraInt.xz;
}
