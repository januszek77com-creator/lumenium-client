#version 150

uniform sampler2D Sampler0;
uniform vec2 HalfPixel;
uniform float Offset;

in vec2 TexCoord;
out vec4 OutColor;

void main() {
    vec2 hp = HalfPixel * Offset;

    vec4 sum = texture(Sampler0, TexCoord) * 4.0;
    sum += texture(Sampler0, TexCoord - hp);
    sum += texture(Sampler0, TexCoord + hp);
    sum += texture(Sampler0, TexCoord + vec2(hp.x, -hp.y));
    sum += texture(Sampler0, TexCoord - vec2(hp.x, -hp.y));

    OutColor = sum * 0.125;
}
