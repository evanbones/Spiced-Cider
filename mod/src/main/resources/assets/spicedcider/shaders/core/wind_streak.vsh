#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform float LineWidth;
uniform vec2 ScreenSize;
uniform int FogShape;

out float vertexDistance;
out vec4 vertexColor;

vec4 toClip(vec3 point) {
    vec4 eye = ModelViewMat * vec4(point, 1.0);
    eye.xyz *= 255.0 / 256.0;
    return ProjMat * eye;
}

void main() {
    float taper = length(Normal);
    vec3 heading = taper > 1.0e-4 ? Normal / taper : vec3(1.0, 0.0, 0.0);
    float pixels = LineWidth * clamp(taper, 0.42, 1.0);

    vec4 here = toClip(Position);
    vec4 along = toClip(Position + heading);
    vec2 screenHere = here.xy / here.w;
    vec2 screenAlong = along.xy / along.w;

    vec2 tangent = normalize((screenAlong - screenHere) * ScreenSize);
    vec2 spread = vec2(-tangent.y, tangent.x) * pixels / ScreenSize;
    spread = spread.x < 0.0 ? -spread : spread;
    float side = (gl_VertexID & 1) == 0 ? 1.0 : -1.0;

    gl_Position = vec4((screenHere + spread * side) * here.w, here.z, here.w);
    vertexDistance = fog_distance(Position, FogShape);
    vertexColor = Color;
}
