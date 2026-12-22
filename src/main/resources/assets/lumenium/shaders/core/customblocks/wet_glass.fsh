#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 resolution;
uniform float time;
uniform float strength;
uniform float speed;
uniform float scale;
uniform float gloss;
uniform float tint;
uniform float depthCutoff;

in vec2 TexCoord;
out vec4 OutColor;

float hash12(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * 0.1031);
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

vec2 hash22(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.xx + p3.yz) * p3.zy);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash12(i);
    float b = hash12(i + vec2(1.0, 0.0));
    float c = hash12(i + vec2(0.0, 1.0));
    float d = hash12(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

// Falling rain droplet layer over a grid.
// Returns xy = refraction offset, z = droplet intensity (for gloss).
vec3 dropletLayer(vec2 uv, float t, float cells, float dropScale) {
    vec2 g = uv * cells;
    vec2 cell = floor(g);
    vec2 f = fract(g);

    float rnd = hash12(cell);
    float rnd2 = hash12(cell + 17.7);

    // Each cell: one droplet sliding downwards with random speed/phase.
    float fall = fract(t * speed * (0.35 + rnd * 0.9) + rnd2 * 7.0);
    vec2 dropPos = vec2(0.25 + 0.5 * rnd2, fall);

    // Aspect correction so droplets are round-ish; slight vertical squash for trails.
    vec2 delta = (f - dropPos) * vec2(1.0, 0.85);
    float d = length(delta / dropScale);

    float drop = smoothstep(1.0, 0.25, d);
    drop = pow(drop, 1.6);

    // Trail streak left above the droplet.
    float trailMask = step(dropPos.y, f.y) * (1.0 - step(dropPos.y + 0.45, f.y));
    float trailWidth = smoothstep(0.16, 0.0, abs(f.x - dropPos.x));
    float trailFade = smoothstep(dropPos.y, dropPos.y + 0.05, f.y) * (1.0 - smoothstep(dropPos.y + 0.30, dropPos.y + 0.45, f.y));
    float trail = trailMask * trailWidth * trailFade * 0.45;

    float amount = clamp(drop + trail, 0.0, 1.0);

    // Refraction bends outwards from droplet center (lens effect).
    vec2 dir = (f - dropPos) + vec2(0.0001);
    dir *= vec2(1.0, 0.85);
    vec2 offset = normalize(dir + vec2(0.0001)) * amount * 0.016 * dropScale;

    return vec3(offset, amount);
}

void main() {
    vec2 uv = TexCoord;
    float depth = texture(Sampler1, uv).r;
    vec3 scene = texture(Sampler0, uv).rgb;

    // Skip sky and the very-near first-person hand layer.
    if (depth >= 0.99995 || depth <= depthCutoff) {
        OutColor = vec4(scene, 1.0);
        return;
    }

    float t = time * 0.6;

    // Two parallax droplet layers: large drops + fine mist.
    vec3 big = dropletLayer(uv, t, max(scale, 1.0), 1.0);
    vec3 fine = dropletLayer(uv * 2.3 + 19.7, t * 1.35, max(scale, 1.0) * 1.8, 0.55);

    // Constant wet micro-wobble across the whole surface (thin water film).
    vec2 wobble = vec2(
        noise(uv * 7.0 + vec2(t * 0.22, -t * 0.35)),
        noise(uv * 7.0 + vec2(4.2, t * 0.28))
    ) - 0.5;
    wobble *= 0.006;

    vec2 warp = big.xy + fine.xy + wobble;
    vec2 warpedUv = clamp(uv + warp, vec2(0.001), vec2(0.999));
    vec3 refracted = texture(Sampler0, warpedUv).rgb;

    // Specular gloss on droplets.
    float spec = clamp(big.z * 1.0 + fine.z * 0.5, 0.0, 1.0);
    float highlight = pow(spec, 2.2);

    // Cool glass tint + slight contrast lift, like water over glass.
    vec3 tintCool = vec3(0.92, 0.96, 1.05);
    vec3 wet = refracted * mix(vec3(1.0), tintCool, tint * 0.6);
    wet += gloss * highlight * vec3(0.85, 0.92, 1.1) * 0.45;
    wet += gloss * big.z * fine.z * vec3(0.6, 0.7, 0.9) * 0.20;

    // Subtle darkening at droplet rims (meniscus).
    wet *= 1.0 - big.z * 0.06;

    vec3 finalColor = mix(scene, wet, clamp(strength, 0.0, 1.0));
    OutColor = vec4(finalColor, 1.0);
}
