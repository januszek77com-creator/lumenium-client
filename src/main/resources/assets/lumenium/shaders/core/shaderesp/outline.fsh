#version 150

uniform sampler2D Sampler0;
uniform vec3 color;
uniform float alpha;

in vec2 TexCoord;
out vec4 OutColor;

void main() {
    vec4 mask = texture(Sampler0, TexCoord);
    if (mask.a < 0.01) discard;
    OutColor = vec4(color, alpha * mask.a);
}
