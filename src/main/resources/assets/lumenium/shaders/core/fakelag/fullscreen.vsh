#version 150

in vec3 Position;
in vec2 UV0;
in vec4 Color;

out vec2 TexCoord;

void main() {
    // Position is a unit quad (0..1) - independent of any projection/modelview state.
    gl_Position = vec4(Position.xy * 2.0 - 1.0, 0.0, 1.0);
    TexCoord = UV0;
}
