#version 150

// Task 67: animated "Shader Hands" - soft billowing cloud/smoke pattern in the
// THEME color (dark theme-colored base, brighter theme-colored billows),
// constantly drifting and evolving. Reference: user-provided screenshot.
// Sampler0 = hands capture (RGB = hand pixels with vanilla shading,
// A = hand mask).

uniform sampler2D Sampler0;
uniform float time;
uniform float scale;
uniform float alpha;
uniform int keepShading;
uniform vec4 primaryColor;

in vec2 TexCoord;
out vec4 OutColor;

float hash21(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise2(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);

    float a = hash21(i);
    float b = hash21(i + vec2(1.0, 0.0));
    float c = hash21(i + vec2(0.0, 1.0));
    float d = hash21(i + vec2(1.0, 1.0));

    return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    mat2 rot = mat2(0.80, 0.60, -0.60, 0.80);

    for (int i = 0; i < 5; i++) {
        value += noise2(p) * amplitude;
        p = rot * p * 2.03 + vec2(11.3, 7.1);
        amplitude *= 0.5;
    }

    return value;
}

void main() {
    vec4 source = texture(Sampler0, TexCoord);
    if (source.a < 0.01) discard;

    float t = time * 0.22;
    // Rough widescreen aspect correction so the puffs stay round on the hands.
    float aspect = 1.7;
    vec2 uv = TexCoord * vec2(aspect, 1.0) * (3.2 / max(scale, 0.05));

    // Domain warp: two fbm fields bend the main field into soft billowing puffs.
    vec2 warp = vec2(
        fbm(uv + vec2(0.0, t * 0.55)),
        fbm(uv + vec2(5.2, 1.3) - t * 0.42)
    );
    float f = fbm(uv + 1.8 * warp + vec2(t * 0.28, -t * 0.18));

    // Billow shaping: soft dark base, distinct brighter puffs (reference look).
    float puff = smoothstep(0.18, 0.88, f);
    vec3 dark = primaryColor.rgb * 0.40;
    vec3 light = clamp(primaryColor.rgb * 1.30 + vec3(0.05), 0.0, 1.0);
    vec3 color = mix(dark, light, puff);

    // Subtle inner glow on the brightest billows.
    color += primaryColor.rgb * pow(clamp(f - 0.55, 0.0, 1.0) * 2.2, 2.0) * 0.35;

    if (keepShading == 1) {
        float shade = dot(source.rgb, vec3(0.299, 0.587, 0.114));
        color *= mix(1.0, clamp(shade * 1.35, 0.0, 1.15), 0.45);
    }

    color += source.rgb * 0.12;
    color = clamp(color, 0.0, 1.0);

    OutColor = vec4(color, source.a * alpha);
}
