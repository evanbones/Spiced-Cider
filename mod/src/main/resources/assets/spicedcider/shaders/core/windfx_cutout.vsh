#version 150

#moj_import <light.glsl>
#moj_import <fog.glsl>
#moj_import <spicedcider:windfx_uniforms.glsl>
#moj_import <spicedcider:windfx.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform int FogShape;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;
out float wfxGlint;

void main() {
    vec3 pos = Position + ChunkOffset;
    vec3 wfxWorld = (pos + u_WindFxCameraFrac.xyz) + u_WindFxCameraInt.xyz;
    vec2 wfxCell = windfx_blockCell(Position, ChunkOffset);
    WindfxOut wfxVertex = windfx_vertex(pos, wfxWorld, Position, Color.a, true);
    pos = wfxVertex.position;
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);

    vertexDistance = fog_distance(pos, FogShape);
    vec4 light = minecraft_sample_lightmap(Sampler2, UV2);
    vertexColor = windfx_markColour(vec4(Color.rgb, 1.0) * light, wfxVertex.mark, wfxCell);
    vertexColor.a = 1.0;
    wfxGlint = wfxVertex.glint * clamp(max(light.r, max(light.g, light.b)), 0.0, 1.0);
    texCoord0 = UV0;
}
