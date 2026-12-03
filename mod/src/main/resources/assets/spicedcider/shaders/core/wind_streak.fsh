#version 150

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in float vertexDistance;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec4 tinted = vertexColor * ColorModulator;
    float haze = 0.0;
    if (vertexDistance > FogStart) {
        haze = vertexDistance < FogEnd ? smoothstep(FogStart, FogEnd, vertexDistance) : 1.0;
    }
    fragColor = vec4(mix(tinted.rgb, FogColor.rgb, haze * FogColor.a), tinted.a);
}
