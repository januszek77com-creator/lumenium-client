#version 150

uniform sampler2D Sampler0;
uniform float time;
uniform float scale;
uniform float mode;
uniform float alpha;
uniform float night;
uniform int keepShading;
uniform vec4 primaryColor;
uniform vec4 secondaryColor;
uniform vec4 accentColor;

in vec2 TexCoord;
out vec4 OutColor;

float hash3(vec3 p) {
    return fract(sin(dot(p, vec3(127.1, 311.7, 251.9))) * 43758.5453123);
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
    mat3 rot = mat3(
        0.00, 0.80, 0.60,
       -0.80, 0.36, -0.48,
       -0.60, -0.48, 0.64
    );
    for (int i = 0; i < 5; i++) {
        value += noise3(p) * amplitude;
        p = rot * p * 1.92 + vec3(8.7, 4.9, 6.3);
        amplitude *= 0.55;
    }
    return value;
}

vec3 renderPlasma(vec3 direction, float t) {
    vec3 samplePos = direction * (2.8 / max(scale, 0.001));
    vec3 flow = vec3(
        fbm3(samplePos * 0.92 + vec3(t * 0.40, -t * 0.24, t * 0.12)),
        fbm3(samplePos * 0.97 + vec3(-t * 0.21, t * 0.30, -t * 0.09)),
        fbm3(samplePos * 0.88 + vec3(t * 0.14, t * 0.08, -t * 0.26))
    );
    vec3 warp = samplePos + (flow - 0.5) * 1.25;

    float waves = sin(warp.x * 2.2 + t * 1.7);
    waves += sin(warp.y * 2.7 - t * 1.4);
    waves += sin(warp.z * 2.0 + t * 0.95);
    waves += sin(length(warp.xy * vec2(1.05, 1.35)) * 3.8 - t * 1.9);
    float plasma = waves * 0.125 + 0.5;

    float filament = pow(clamp((plasma - 0.62) / 0.38, 0.0, 1.0), 3.2);
    float haze = fbm3(warp * 1.35 + vec3(t * 0.18, -t * 0.12, t * 0.07));

    vec3 base = mix(primaryColor.rgb, secondaryColor.rgb, clamp(plasma * 0.72 + haze * 0.28, 0.0, 1.0));
    vec3 color = base * (0.52 + plasma * 0.38);
    color += accentColor.rgb * filament * 0.72;
    color += vec3(1.0) * filament * 0.04;
    return color;
}

vec3 renderMist(vec3 direction, float t) {
    vec3 samplePos = direction * (2.5 / max(scale, 0.001));
    float t2 = t * 0.15;

    float f = fbm3(samplePos + vec3(t2 * 0.5));

    vec3 baseColor = mix(primaryColor.rgb, secondaryColor.rgb, clamp(f * 1.5, 0.0, 1.0));
    vec3 color = baseColor * (0.5 + f * 0.6);

    color += accentColor.rgb * pow(f, 3.0) * 0.3;

    return color;
}

vec3 renderFractal(vec3 direction, float t) {
    float fixedScale = 2.5;
    vec2 sp = direction.xy / max(-direction.z, 0.1) * (10.0 / fixedScale) - vec2(10.0);
    vec2 i = sp;
    float c = 1.0;
    float inten = 0.1 / fixedScale;

    for (int n = 0; n < 6; n++) {
        float timeT = t * (1.0 - (3.0 / float(n + 1)));
        i = sp + vec2(cos(timeT - i.x) + sin(timeT + i.y), sin(timeT - i.y) + cos(timeT + i.x));
        c += 1.0 / length(vec2(sp.x / (sin(i.x + timeT) / inten), sp.y / (cos(i.y + timeT) / inten)));
    }

    c /= 6.0;
    c = 1.5 - sqrt(c);
    c = clamp(c, 0.0, 0.8);

    vec3 baseColor = vec3(c * c / 2.0 * c * c);
    vec3 themeColor = mix(primaryColor.rgb, secondaryColor.rgb, 0.5) + accentColor.rgb * 0.5;
    vec3 color = mix(baseColor, themeColor, 0.4);
    color += vec3(1.0) * c * 0.2;

    return color * 1.2;
}

vec3 renderNebula(vec3 direction, float t) {
    float fixedScale = 2.5;
    float t2 = t * 0.12;
    vec2 p = direction.xy / max(-direction.z, 0.1) / fixedScale;
    p = mod(p * 6.28318530718, 6.28318530718) - 254.0;
    vec2 i = p;
    float c = 1.2;
    float inten = 0.0064 / fixedScale;

    for (int n = 0; n < 4; n++) {
        float timeT = t2 * (1.0 - (7.2 / float(n + 1)));
        i = p + vec2(cos(timeT - i.x) + sin(timeT - i.y), sin(timeT - i.y) + cos(timeT + i.x));
        c += 1.0 / length(vec2(p.x / (sin(i.x + timeT) / inten), p.y / (cos(i.y + timeT) / inten)));
    }

    c /= 4.0;
    c = 1.23 - pow(c, 1.22);

    vec3 baseColor = vec3(0.1 + pow(abs(c), 19.2), 0.15 + pow(abs(c), 35.0), 0.12 + pow(abs(c), 5.0));
    vec3 themeColor = mix(primaryColor.rgb, secondaryColor.rgb, 0.3) + accentColor.rgb * 0.6;
    vec3 color = mix(baseColor, themeColor, 0.35);
    color += vec3(1.0) * abs(c) * 0.3;

    return color * 1.1;
}

void main() {
    vec4 source = texture(Sampler0, TexCoord);
    if (source.a < 0.01) discard;

    float t = time;
    vec2 uv = TexCoord * 2.0 - 1.0;
    vec3 direction = normalize(vec3(uv.x, -uv.y, -0.85));

    vec3 color;
    if (mode < 0.5) {
        color = renderPlasma(direction, t);
    } else if (mode < 1.5) {
        color = renderMist(direction, t);
    } else if (mode < 2.5) {
        color = renderFractal(direction, t);
    } else {
        color = renderNebula(direction, t);
    }

    color = mix(color, color * vec3(0.45, 0.55, 0.95), night);

    if (keepShading == 1) {
        float shade = dot(source.rgb, vec3(0.299, 0.587, 0.114));
        color *= mix(1.0, clamp(shade * 1.35, 0.0, 1.15), 0.45);
    }

    color += source.rgb * 0.18;
    color = clamp(color, 0.0, 1.0);

    OutColor = vec4(color, source.a * alpha);
}
