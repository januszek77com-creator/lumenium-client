#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1; // blurred scene behind the hands (Glass mode)
uniform vec3 color;
uniform float fillAlpha;
uniform float shadingStrength;
uniform int keepShading;
uniform int rainbow;
uniform int glass;
uniform float rainbowTime;
uniform float rainbowSpeed;
uniform float rainbowScale;
uniform int glassBlur;
uniform float time;
in vec2 TexCoord;
out vec4 OutColor;
vec3 hue2rgb(float h) {
    vec3 p = abs(fract(vec3(h) + vec3(0.0, 2.0/3.0, 1.0/3.0)) * 6.0 - 3.0);
    return clamp(p - 1.0, 0.0, 1.0);
}
void main() {
    vec4 source = texture(Sampler0, TexCoord);
    if (source.a < 0.01) discard;
    vec3 fill = rainbow == 1
        ? hue2rgb(fract((1.0 - TexCoord.y) * rainbowScale + rainbowTime * rainbowSpeed))
        : color;
    if (glass == 1) {
        // "Glass": frosted / liquid glass hands. The world behind the hand is replaced by a blurred copy of
        // itself (Sampler1), slightly refracted by the hand's own shading, tinted by the fill colour, with a
        // fresnel-like rim light taken from the hand mask edge and a specular sheen from the luminance.
        // Texture-independent glass: ONLY the silhouette (alpha) of the hands / held item is used, never its RGB,
        // so a sword / block / item texture can never show through the glass.
        vec2 px = 1.0 / vec2(textureSize(Sampler0, 0));
        float aL = texture(Sampler0, TexCoord - vec2(px.x * 4.0, 0.0)).a;
        float aR = texture(Sampler0, TexCoord + vec2(px.x * 4.0, 0.0)).a;
        float aD = texture(Sampler0, TexCoord - vec2(0.0, px.y * 4.0)).a;
        float aU = texture(Sampler0, TexCoord + vec2(0.0, px.y * 4.0)).a;
        float aL2 = texture(Sampler0, TexCoord - vec2(px.x * 9.0, 0.0)).a;
        float aR2 = texture(Sampler0, TexCoord + vec2(px.x * 9.0, 0.0)).a;
        float aD2 = texture(Sampler0, TexCoord - vec2(0.0, px.y * 9.0)).a;
        float aU2 = texture(Sampler0, TexCoord + vec2(0.0, px.y * 9.0)).a;
        // thickness of the shape around this pixel (1 = deep inside, <1 = near a rim)
        float thick = (aL + aR + aD + aU + aL2 + aR2 + aD2 + aU2) * 0.125;
        vec2 grad = vec2(aR - aL + (aR2 - aL2) * 0.5, aU - aD + (aU2 - aD2) * 0.5);
        float edge = clamp((1.0 - thick) * 1.8, 0.0, 1.0);
        float lum = 0.5 + clamp(dot(normalize(grad + vec2(0.0001)), vec2(-0.55, 0.83)), -1.0, 1.0) * 0.25 * edge;
        float shade = mix(1.0, 0.55 + 0.45 * thick + (lum - 0.5) * 0.6, shadingStrength);
        // fill colour for the glass: Rainbow or a non-white colour tints it, white (Custom) = clear glass
        bool whiteFill = color.r > 0.995 && color.g > 0.995 && color.b > 0.995;
        float tintAmt = (rainbow == 1 || !whiteFill) ? clamp(fillAlpha, 0.0, 1.0) : 0.0;
        vec3 tintCol = clamp(fill, 0.0, 1.0);
        vec3 glassCol;
        float glassAlpha;
        if (glassBlur == 1) {
            vec2 refr = -grad * 0.010 + (edge * 0.006) * vec2(1.0, -1.0);
            vec3 behind = texture(Sampler1, clamp(TexCoord + refr, 0.001, 0.999)).rgb;
            // coloured glass: the whole hand / held item silhouette is tinted evenly by the fill colour
            // (Interface / Rainbow). A white fill (Custom) keeps the original clear white glass.
            glassCol = behind * (0.96 + 0.08 * shade);
            glassCol += vec3(0.06) * pow(shade, 3.0);
            vec3 bodyCol = tintCol * (0.62 + 0.38 * shade) + behind * 0.28;
            glassCol = mix(glassCol, bodyCol, tintAmt * 0.85);
            glassCol = mix(glassCol, mix(vec3(1.0), tintCol, tintAmt * 0.55), edge * 0.35);
            glassAlpha = source.a * clamp(0.90 + 0.10 * edge, 0.0, 1.0);
        } else {
            glassCol = vec3(0.90) * (0.55 + 0.45 * shade) + vec3(0.16) * shade * shade;
            glassCol = mix(glassCol, tintCol * (0.60 + 0.40 * shade), tintAmt * 0.85);
            glassAlpha = source.a * (0.30 + 0.60 * fillAlpha);
        }
        OutColor = vec4(clamp(glassCol, 0.0, 1.0), glassAlpha);
        return;
    }
    if (keepShading == 1) {
        fill *= mix(1.0, dot(source.rgb, vec3(0.299, 0.587, 0.114)), shadingStrength);
    }
    OutColor = vec4(mix(source.rgb, clamp(fill, 0.0, 1.0), fillAlpha), source.a);
}
