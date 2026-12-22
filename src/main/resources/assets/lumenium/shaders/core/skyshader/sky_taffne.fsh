#version 150

// "Super Taffne" sky: dark indigo zenith -> periwinkle -> glowing pale-lavender horizon, with soft vertical
// flame/curtain streaks flowing upward.  The violet is taken from the client Theme (uColor);
// the white highlights are constant and never depend on the Theme.

uniform float uTime;
uniform vec2 uResolution;
uniform vec3 uColor;
uniform float uAlpha;
uniform float uSpeed;
uniform float uScale;
uniform float uIntensity;
uniform vec2 uCameraDir;
uniform float uFov;

in vec3 skyPosition;
out vec4 fragColor;

mat3 rotX(float a) {
    float c = cos(a), s = sin(a);
    return mat3(1.0, 0.0, 0.0,
                0.0,   c,   s,
                0.0,  -s,   c);
}

mat3 rotY(float a) {
    float c = cos(a), s = sin(a);
    return mat3(  c, 0.0,   s,
                0.0, 1.0, 0.0,
                 -s, 0.0,   c);
}

// sine-free hash (Hoskins): a few mul/fract instead of a sin() per lattice corner
float hash3(vec3 p) {
    p = fract(p * 0.1031);
    p += dot(p, p.zyx + 31.32);
    return fract((p.x + p.y) * p.z);
}

float noise3(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    vec3 u = f * f * (3.0 - 2.0 * f);
    float n000 = hash3(i + vec3(0.0, 0.0, 0.0));
    float n100 = hash3(i + vec3(1.0, 0.0, 0.0));
    float n010 = hash3(i + vec3(0.0, 1.0, 0.0));
    float n110 = hash3(i + vec3(1.0, 1.0, 0.0));
    float n001 = hash3(i + vec3(0.0, 0.0, 1.0));
    float n101 = hash3(i + vec3(1.0, 0.0, 1.0));
    float n011 = hash3(i + vec3(0.0, 1.0, 1.0));
    float n111 = hash3(i + vec3(1.0, 1.0, 1.0));
    float nx00 = mix(n000, n100, u.x);
    float nx10 = mix(n010, n110, u.x);
    float nx01 = mix(n001, n101, u.x);
    float nx11 = mix(n011, n111, u.x);
    float nxy0 = mix(nx00, nx10, u.y);
    float nxy1 = mix(nx01, nx11, u.y);
    return mix(nxy0, nxy1, u.z);
}

float fbm3(vec3 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 3; i++) {
        value += noise3(p) * amplitude;
        p = p * 1.93 + vec3(3.1, 7.7, 5.3);
        amplitude *= 0.52;
    }
    return value * 1.078;   // 0.965 / 0.895: same average level as the old 4-octave sum
}

void main() {
    // screen-locked view direction: built only from the pixel position + FOV, so the sky stays
    // in place and does NOT move when the camera is rotated (uCameraDir is intentionally unused)
    vec2 res = max(uResolution, vec2(1.0));
    vec2 ndc = (gl_FragCoord.xy / res) * 2.0 - 1.0;
    float th = tan(radians(clamp(uFov, 30.0, 140.0)) * 0.5);
    float yaw = atan(ndc.x * th * (res.x / res.y));
    float pitch = atan(ndc.y * th);
    vec3 d = vec3(sin(yaw) * cos(pitch), sin(pitch), -cos(yaw) * cos(pitch));
    float t = uTime * 0.28;
    float sc = max(uScale, 0.05) / 4.5;   // == the "Sky Scale" slider
    float h = clamp(d.y, -1.0, 1.0);

    // gentle sideways sway so the curtains breathe
    float sway = noise3(vec3(h * 2.2 * sc, t * 0.35, 1.7)) - 0.5;

    // high frequency across the horizon, low frequency vertically => long vertical streaks
    vec3 q1 = vec3(d.x * 8.0 * sc + sway * 1.3, h * 1.4 * sc - t, d.z * 8.0 * sc);
    vec3 q2 = vec3(d.x * 15.0 * sc - sway * 0.9, h * 2.6 * sc - t * 1.45, d.z * 15.0 * sc);
    float s = fbm3(q1) * 0.65 + fbm3(q2) * 0.35;
    float streak = smoothstep(0.30, 0.82, s);

    // 0 at the bottom / horizon glow, 1 at the zenith
    float hh = smoothstep(-0.30, 0.95, h);

    vec3 theme = clamp(uColor, 0.0, 1.0);
    vec3 deep = mix(vec3(0.015, 0.02, 0.06), theme * 0.22, 0.85);   // night navy tinted by the Theme
    vec3 mid  = mix(deep, theme * 0.85, 0.75);                        // periwinkle body
    vec3 pale = mix(theme, vec3(1.0), 0.52);                          // lavender glow

    vec3 col = mix(pale, mid, smoothstep(0.0, 0.55, hh));
    col = mix(col, deep, smoothstep(0.40, 1.0, hh));
    col *= 0.55 + 0.80 * streak;
    col = mix(col, pale, streak * (1.0 - hh) * 0.45);

    // white is ALWAYS white (independent of the Theme)
    float core = pow(streak, 2.2) * pow(1.0 - hh, 1.6);
    float fine = 0.0;
    if (hh < 0.97) {   // above this the sparkle contributes <2%: skip the noise
        fine = pow(noise3(vec3(d.x * 34.0 * sc, h * 1.1 - t * 1.6, d.z * 34.0 * sc)), 5.0) * (1.0 - hh);
    }
    col = mix(col, vec3(1.0), clamp(core * 0.85 + fine * 0.6, 0.0, 1.0));
    col += vec3(1.0) * pow(1.0 - hh, 5.0) * 0.18;

    fragColor = vec4(clamp(col, 0.0, 1.0), uAlpha);
}
