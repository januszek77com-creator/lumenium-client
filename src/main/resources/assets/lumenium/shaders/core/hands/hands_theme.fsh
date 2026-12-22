#version 150

// Task 68: "Shader Hands" - the theme shader now applies to the HELD ITEMS and
// the hand itself (user request: "not clouds - the look of the items you are
// holding, or simply the hand"). The first-person capture stays fully visible
// as the base layer: the theme color modulates the real item/hand colors and a
// soft animated energy shimmer sweeps across them, so the held item (or the
// bare hand) keeps its real appearance while wearing the theme shader.
// Sampler0 = hands capture (RGB = item/hand pixels with vanilla shading,
// A = hand mask).

uniform sampler2D Sampler0;
uniform float time;
uniform float scale;
uniform float alpha;
uniform int keepShading;
uniform vec4 primaryColor;

in vec2 TexCoord;
out vec4 OutColor;

void main() {
    vec4 source = texture(Sampler0, TexCoord);
    if (source.a < 0.01) discard;

    vec3 theme = clamp(primaryColor.rgb, 0.0, 1.0);

    // 1) Theme tint: multiply the real item/hand colors with the theme color.
    //    A multiplicative tint keeps every texture detail readable, so the item
    //    you are holding (or the bare hand) is never replaced by a pattern.
    vec3 tintTarget = clamp(theme * 1.25 + vec3(0.10), 0.0, 1.0);
    vec3 tinted = source.rgb * mix(vec3(1.0), tintTarget, 0.55);

    // 2) Animated shimmer: one soft energy band drifting across the hands
    //    (Speed/Scale driven) - the effect is alive but the item shape stays.
    float t = time * 0.55;
    float aspect = 1.7;
    vec2 uv = TexCoord * vec2(aspect, 1.0) * (2.5 / max(scale, 0.05));
    float wave = sin(uv.y * 3.14159 - t * 1.7 + sin(uv.x * 2.4 + t * 0.9) * 1.2);
    float sweep = pow(clamp(wave * 0.5 + 0.5, 0.0, 1.0), 3.0);
    vec3 color = tinted + theme * sweep * 0.35;

    // 3) Keep Shading: preserve the vanilla light/shadow contrast of the model.
    if (keepShading == 1) {
        float shade = dot(source.rgb, vec3(0.299, 0.587, 0.114));
        color *= mix(1.0, clamp(shade * 1.45, 0.25, 1.2), 0.35);
    }

    color = clamp(color, 0.0, 1.0);

    // Opacity: 0 = vanilla item/hand look, 1 = fully themed (still textured).
    OutColor = vec4(mix(source.rgb, color, clamp(alpha, 0.0, 1.0)), source.a);
}
