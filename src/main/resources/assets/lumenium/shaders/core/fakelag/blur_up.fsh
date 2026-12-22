#version 150

uniform sampler2D Sampler0;
uniform vec2 HalfPixel;
uniform float Offset;

in vec2 TexCoord;
out vec4 OutColor;

void main() {
    vec2 hp = HalfPixel * Offset;

    vec4 sum = texture(Sampler0, TexCoord + vec2(-hp.x * 2.0, 0.0));
    sum += texture(Sampler0, TexCoord + vec2(-hp.x, hp.y)) * 2.0;
    sum += texture(Sampler0, TexCoord + vec2(0.0, hp.y * 2.0));
    sum += texture(Sampler0, TexCoord + vec2(hp.x, hp.y)) * 2.0;
    sum += texture(Sampler0, TexCoord + vec2(hp.x * 2.0, 0.0));
    sum += texture(Sampler0, TexCoord + vec2(hp.x, -hp.y)) * 2.0;
    sum += texture(Sampler0, TexCoord + vec2(0.0, -hp.y * 2.0));
    sum += texture(Sampler0, TexCoord + vec2(-hp.x, -hp.y)) * 2.0;

    OutColor = sum / 12.0;
}
