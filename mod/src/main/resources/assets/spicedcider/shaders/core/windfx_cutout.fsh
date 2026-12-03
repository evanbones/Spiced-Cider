#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;
uniform float WindFxAlphaCutoff;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;
in float wfxGlint;

out vec4 fragColor;

const vec3 WINDFX_GRADE_GAIN = vec3(0.42, 0.54, 0.30);
const vec3 WINDFX_GRADE_LIFT = vec3(0.025, 0.060, 0.012);

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor * ColorModulator;
    if (color.a < WindFxAlphaCutoff) {
        discard;
    }
    color.rgb += wfxGlint * (color.rgb * WINDFX_GRADE_GAIN + WINDFX_GRADE_LIFT);
    fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
}
